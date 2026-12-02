//
// Experimental sharpening pass, run on the finished frame right before the buffer swap.
//
#ifndef POJAVLAUNCHER_SHARPEN_H
#define POJAVLAUNCHER_SHARPEN_H

#include <EGL/egl.h>

/**
 * Sharpens the current contents of the default framebuffer.
 * Does nothing unless pojav_environ->sharpen_strength (0..20) is above 0.
 */
void sharpen_apply(EGLDisplay dpy, EGLSurface surface);

#endif //POJAVLAUNCHER_SHARPEN_H
