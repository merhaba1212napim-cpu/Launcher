//
// Contrast Adaptive Sharpening (CAS, the same family as AMD FSR's RCAS) as a full screen pass.
// The frame is copied from the default framebuffer into a texture, then redrawn sharpened.
// Only GLES 2 calls are used so it works on GLES 2 and GLES 3 contexts.
//
#include <stdbool.h>
#include <stddef.h>
#include <GLES2/gl2.h>
#include <EGL/egl.h>
#include <environ/environ.h>
#include "egl_loader.h"
#include "sharpen.h"
#define TAG __FILE_NAME__
#include <log.h>

static const char *SHARPEN_VS =
    "attribute vec2 aPos;\n"
    "void main() { gl_Position = vec4(aPos, 0.0, 1.0); }\n";

static const char *SHARPEN_FS =
    "#ifdef GL_FRAGMENT_PRECISION_HIGH\n"
    "precision highp float;\n"
    "#else\n"
    "precision mediump float;\n"
    "#endif\n"
    "uniform sampler2D uTex;\n"
    "uniform vec2 uInvSize;\n"
    "uniform float uPeak;\n"
    "void main() {\n"
    "    vec2 uv = gl_FragCoord.xy * uInvSize;\n"
    "    vec3 e = texture2D(uTex, uv).rgb;\n"
    "    vec3 b = texture2D(uTex, uv + vec2(0.0, uInvSize.y)).rgb;\n"
    "    vec3 d = texture2D(uTex, uv + vec2(-uInvSize.x, 0.0)).rgb;\n"
    "    vec3 f = texture2D(uTex, uv + vec2(uInvSize.x, 0.0)).rgb;\n"
    "    vec3 h = texture2D(uTex, uv + vec2(0.0, -uInvSize.y)).rgb;\n"
    "    vec3 mn = min(min(min(b, d), min(f, h)), e);\n"
    "    vec3 mx = max(max(max(b, d), max(f, h)), e);\n"
    "    vec3 amp = sqrt(clamp(min(mn, 1.0 - mx) / max(mx, vec3(1e-4)), 0.0, 1.0));\n"
    "    vec3 w = amp * uPeak;\n"
    "    vec3 outc = (w * (b + d + f + h) + e) / (4.0 * w + 1.0);\n"
    "    gl_FragColor = vec4(clamp(outc, 0.0, 1.0), 1.0);\n"
    "}\n";

// GL entry points, resolved through eglGetProcAddress (the native lib does not link GLES)
static void (*p_glActiveTexture)(GLenum);
static void (*p_glBindTexture)(GLenum, GLuint);
static void (*p_glGenTextures)(GLsizei, GLuint *);
static void (*p_glTexImage2D)(GLenum, GLint, GLint, GLsizei, GLsizei, GLint, GLenum, GLenum, const void *);
static void (*p_glTexParameteri)(GLenum, GLenum, GLint);
static void (*p_glCopyTexSubImage2D)(GLenum, GLint, GLint, GLint, GLint, GLint, GLsizei, GLsizei);
static void (*p_glBindFramebuffer)(GLenum, GLuint);
static void (*p_glViewport)(GLint, GLint, GLsizei, GLsizei);
static void (*p_glScissor)(GLint, GLint, GLsizei, GLsizei);
static void (*p_glGetIntegerv)(GLenum, GLint *);
static void (*p_glGetBooleanv)(GLenum, GLboolean *);
static GLboolean (*p_glIsEnabled)(GLenum);
static void (*p_glEnable)(GLenum);
static void (*p_glDisable)(GLenum);
static void (*p_glColorMask)(GLboolean, GLboolean, GLboolean, GLboolean);
static GLuint (*p_glCreateShader)(GLenum);
static void (*p_glShaderSource)(GLuint, GLsizei, const GLchar *const *, const GLint *);
static void (*p_glCompileShader)(GLuint);
static void (*p_glGetShaderiv)(GLuint, GLenum, GLint *);
static void (*p_glGetShaderInfoLog)(GLuint, GLsizei, GLsizei *, GLchar *);
static void (*p_glDeleteShader)(GLuint);
static GLuint (*p_glCreateProgram)(void);
static void (*p_glAttachShader)(GLuint, GLuint);
static void (*p_glBindAttribLocation)(GLuint, GLuint, const GLchar *);
static void (*p_glLinkProgram)(GLuint);
static void (*p_glGetProgramiv)(GLuint, GLenum, GLint *);
static void (*p_glGetProgramInfoLog)(GLuint, GLsizei, GLsizei *, GLchar *);
static void (*p_glUseProgram)(GLuint);
static GLint (*p_glGetUniformLocation)(GLuint, const GLchar *);
static void (*p_glUniform1i)(GLint, GLint);
static void (*p_glUniform1f)(GLint, GLfloat);
static void (*p_glUniform2f)(GLint, GLfloat, GLfloat);
static void (*p_glGenBuffers)(GLsizei, GLuint *);
static void (*p_glBindBuffer)(GLenum, GLuint);
static void (*p_glBufferData)(GLenum, GLsizeiptr, const void *, GLenum);
static void (*p_glGetVertexAttribiv)(GLuint, GLenum, GLint *);
static void (*p_glGetVertexAttribPointerv)(GLuint, GLenum, void **);
static void (*p_glVertexAttribPointer)(GLuint, GLint, GLenum, GLboolean, GLsizei, const void *);
static void (*p_glEnableVertexAttribArray)(GLuint);
static void (*p_glDisableVertexAttribArray)(GLuint);
static void (*p_glDrawArrays)(GLenum, GLint, GLsizei);

// Resources belong to one EGL context. When the context changes they are recreated.
static EGLContext s_ctx = EGL_NO_CONTEXT;
static bool s_failed = false;
static GLuint s_prog, s_vbo, s_tex;
static GLint s_uTex, s_uInvSize, s_uPeak;
static EGLint s_texW, s_texH;

#define LOAD_GL(name) do { \
        p_##name = (void *) eglGetProcAddress_p(#name); \
        if (p_##name == NULL) { LOGE("sharpen: missing %s", #name); return false; } \
    } while (0)

static bool load_gl_functions(void) {
    LOAD_GL(glActiveTexture); LOAD_GL(glBindTexture); LOAD_GL(glGenTextures);
    LOAD_GL(glTexImage2D); LOAD_GL(glTexParameteri); LOAD_GL(glCopyTexSubImage2D);
    LOAD_GL(glBindFramebuffer); LOAD_GL(glViewport); LOAD_GL(glScissor);
    LOAD_GL(glGetIntegerv); LOAD_GL(glGetBooleanv); LOAD_GL(glIsEnabled);
    LOAD_GL(glEnable); LOAD_GL(glDisable); LOAD_GL(glColorMask);
    LOAD_GL(glCreateShader); LOAD_GL(glShaderSource); LOAD_GL(glCompileShader);
    LOAD_GL(glGetShaderiv); LOAD_GL(glGetShaderInfoLog); LOAD_GL(glDeleteShader);
    LOAD_GL(glCreateProgram); LOAD_GL(glAttachShader); LOAD_GL(glBindAttribLocation);
    LOAD_GL(glLinkProgram); LOAD_GL(glGetProgramiv); LOAD_GL(glGetProgramInfoLog);
    LOAD_GL(glUseProgram); LOAD_GL(glGetUniformLocation); LOAD_GL(glUniform1i);
    LOAD_GL(glUniform1f); LOAD_GL(glUniform2f); LOAD_GL(glGenBuffers);
    LOAD_GL(glBindBuffer); LOAD_GL(glBufferData); LOAD_GL(glGetVertexAttribiv);
    LOAD_GL(glGetVertexAttribPointerv); LOAD_GL(glVertexAttribPointer);
    LOAD_GL(glEnableVertexAttribArray); LOAD_GL(glDisableVertexAttribArray);
    LOAD_GL(glDrawArrays);
    return true;
}
#undef LOAD_GL

static GLuint compile_shader(GLenum type, const char *src) {
    GLuint sh = p_glCreateShader(type);
    p_glShaderSource(sh, 1, &src, NULL);
    p_glCompileShader(sh);
    GLint ok = 0;
    p_glGetShaderiv(sh, GL_COMPILE_STATUS, &ok);
    if (!ok) {
        char log[512];
        p_glGetShaderInfoLog(sh, sizeof(log), NULL, log);
        LOGE("sharpen: shader compile failed: %s", log);
        p_glDeleteShader(sh);
        return 0;
    }
    return sh;
}

static bool create_resources(void) {
    GLuint vs = compile_shader(GL_VERTEX_SHADER, SHARPEN_VS);
    GLuint fs = compile_shader(GL_FRAGMENT_SHADER, SHARPEN_FS);
    if (vs == 0 || fs == 0) return false;

    s_prog = p_glCreateProgram();
    p_glAttachShader(s_prog, vs);
    p_glAttachShader(s_prog, fs);
    p_glBindAttribLocation(s_prog, 0, "aPos");
    p_glLinkProgram(s_prog);
    p_glDeleteShader(vs);
    p_glDeleteShader(fs);

    GLint ok = 0;
    p_glGetProgramiv(s_prog, GL_LINK_STATUS, &ok);
    if (!ok) {
        char log[512];
        p_glGetProgramInfoLog(s_prog, sizeof(log), NULL, log);
        LOGE("sharpen: program link failed: %s", log);
        return false;
    }
    s_uTex = p_glGetUniformLocation(s_prog, "uTex");
    s_uInvSize = p_glGetUniformLocation(s_prog, "uInvSize");
    s_uPeak = p_glGetUniformLocation(s_prog, "uPeak");

    // One triangle that covers the whole screen
    static const GLfloat tri[6] = {-1.0f, -1.0f, 3.0f, -1.0f, -1.0f, 3.0f};
    p_glGenBuffers(1, &s_vbo);
    p_glBindBuffer(GL_ARRAY_BUFFER, s_vbo);
    p_glBufferData(GL_ARRAY_BUFFER, sizeof(tri), tri, GL_STATIC_DRAW);
    p_glBindBuffer(GL_ARRAY_BUFFER, 0);

    p_glGenTextures(1, &s_tex);
    p_glBindTexture(GL_TEXTURE_2D, s_tex);
    p_glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
    p_glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
    p_glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    p_glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    s_texW = 0;
    s_texH = 0;
    return true;
}

// Makes sure resources exist for the current context. Returns false if the pass cannot run.
static bool ensure_ready(void) {
    EGLContext ctx = eglGetCurrentContext_p();
    if (ctx != s_ctx) {
        s_ctx = ctx;
        s_failed = !(load_gl_functions() && create_resources());
        if (s_failed) LOGE("sharpen: disabled for this context");
        else LOGI("sharpen: ready");
    }
    return !s_failed;
}

static void set_cap(GLenum cap, GLboolean on) {
    if (on) p_glEnable(cap);
    else p_glDisable(cap);
}

void sharpen_apply(EGLDisplay dpy, EGLSurface surface) {
    int strength = pojav_environ->sharpen_strength;
    if (strength <= 0) return;
    if (strength > 20) strength = 20;

    EGLint w = 0, h = 0;
    if (!eglQuerySurface_p(dpy, surface, EGL_WIDTH, &w) ||
        !eglQuerySurface_p(dpy, surface, EGL_HEIGHT, &h)) return;
    if (w <= 0 || h <= 0) return;
    if (!ensure_ready()) return;

    // Save everything this pass changes, so the game continues with the state it left
    GLint prevProgram, prevArrayBuf, prevActiveTex, prevTex0, prevFbo;
    GLint prevViewport[4], prevScissorBox[4];
    GLboolean prevMask[4];
    p_glGetIntegerv(GL_CURRENT_PROGRAM, &prevProgram);
    p_glGetIntegerv(GL_ARRAY_BUFFER_BINDING, &prevArrayBuf);
    p_glGetIntegerv(GL_ACTIVE_TEXTURE, &prevActiveTex);
    p_glActiveTexture(GL_TEXTURE0);
    p_glGetIntegerv(GL_TEXTURE_BINDING_2D, &prevTex0);
    p_glGetIntegerv(GL_FRAMEBUFFER_BINDING, &prevFbo);
    p_glGetIntegerv(GL_VIEWPORT, prevViewport);
    p_glGetIntegerv(GL_SCISSOR_BOX, prevScissorBox);
    p_glGetBooleanv(GL_COLOR_WRITEMASK, prevMask);
    GLboolean prevBlend = p_glIsEnabled(GL_BLEND);
    GLboolean prevDepth = p_glIsEnabled(GL_DEPTH_TEST);
    GLboolean prevCull = p_glIsEnabled(GL_CULL_FACE);
    GLboolean prevScissorOn = p_glIsEnabled(GL_SCISSOR_TEST);
    GLboolean prevStencil = p_glIsEnabled(GL_STENCIL_TEST);
    GLint attrEnabled, attrBuf, attrSize, attrType, attrNorm, attrStride;
    void *attrPtr = NULL;
    p_glGetVertexAttribiv(0, GL_VERTEX_ATTRIB_ARRAY_ENABLED, &attrEnabled);
    p_glGetVertexAttribiv(0, GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING, &attrBuf);
    p_glGetVertexAttribiv(0, GL_VERTEX_ATTRIB_ARRAY_SIZE, &attrSize);
    p_glGetVertexAttribiv(0, GL_VERTEX_ATTRIB_ARRAY_TYPE, &attrType);
    p_glGetVertexAttribiv(0, GL_VERTEX_ATTRIB_ARRAY_NORMALIZED, &attrNorm);
    p_glGetVertexAttribiv(0, GL_VERTEX_ATTRIB_ARRAY_STRIDE, &attrStride);
    p_glGetVertexAttribPointerv(0, GL_VERTEX_ATTRIB_ARRAY_POINTER, &attrPtr);

    // 1) Copy the finished frame from the window into our texture
    p_glBindFramebuffer(GL_FRAMEBUFFER, 0);
    p_glActiveTexture(GL_TEXTURE0);
    p_glBindTexture(GL_TEXTURE_2D, s_tex);
    if (s_texW != w || s_texH != h) {
        p_glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, w, h, 0, GL_RGBA, GL_UNSIGNED_BYTE, NULL);
        s_texW = w;
        s_texH = h;
    }
    p_glCopyTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, 0, 0, w, h);

    // 2) Draw the sharpened frame back over the window
    p_glViewport(0, 0, w, h);
    p_glDisable(GL_SCISSOR_TEST);
    p_glDisable(GL_BLEND);
    p_glDisable(GL_DEPTH_TEST);
    p_glDisable(GL_CULL_FACE);
    p_glDisable(GL_STENCIL_TEST);
    p_glColorMask(GL_TRUE, GL_TRUE, GL_TRUE, GL_TRUE);

    // Strength 1..20 maps to CAS sharpness 0.05..1.0. Peak = -1 / mix(8, 5, sharpness)
    float sharpness = strength / 20.0f;
    float peak = -1.0f / (8.0f - 3.0f * sharpness);

    p_glUseProgram(s_prog);
    p_glUniform1i(s_uTex, 0);
    p_glUniform2f(s_uInvSize, 1.0f / (float) w, 1.0f / (float) h);
    p_glUniform1f(s_uPeak, peak);
    p_glBindBuffer(GL_ARRAY_BUFFER, s_vbo);
    p_glVertexAttribPointer(0, 2, GL_FLOAT, GL_FALSE, 0, NULL);
    p_glEnableVertexAttribArray(0);
    p_glDrawArrays(GL_TRIANGLES, 0, 3);

    // 3) Put back everything we saved
    p_glUseProgram((GLuint) prevProgram);
    p_glBindBuffer(GL_ARRAY_BUFFER, (GLuint) attrBuf);
    p_glVertexAttribPointer(0, attrSize, (GLenum) attrType, (GLboolean) attrNorm, attrStride, attrPtr);
    p_glBindBuffer(GL_ARRAY_BUFFER, (GLuint) prevArrayBuf);
    if (attrEnabled) p_glEnableVertexAttribArray(0);
    else p_glDisableVertexAttribArray(0);

    p_glActiveTexture(GL_TEXTURE0);
    p_glBindTexture(GL_TEXTURE_2D, (GLuint) prevTex0);
    p_glActiveTexture((GLenum) prevActiveTex);

    p_glBindFramebuffer(GL_FRAMEBUFFER, (GLuint) prevFbo);
    p_glViewport(prevViewport[0], prevViewport[1], prevViewport[2], prevViewport[3]);
    p_glScissor(prevScissorBox[0], prevScissorBox[1], prevScissorBox[2], prevScissorBox[3]);
    p_glColorMask(prevMask[0], prevMask[1], prevMask[2], prevMask[3]);
    set_cap(GL_BLEND, prevBlend);
    set_cap(GL_DEPTH_TEST, prevDepth);
    set_cap(GL_CULL_FACE, prevCull);
    set_cap(GL_SCISSOR_TEST, prevScissorOn);
    set_cap(GL_STENCIL_TEST, prevStencil);
}
