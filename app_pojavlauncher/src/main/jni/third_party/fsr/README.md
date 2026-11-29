# AMD FidelityFX Super Resolution 1.0 (FSR 1)

Source: https://github.com/GPUOpen-LibrariesAndSDKs/FidelityFX-FSR (copied from the FidelityFX-FSR-master archive)
Version: v1.20210629
License: MIT, see LICENSE.txt (Copyright (c) 2021 Advanced Micro Devices, Inc.)

Files:
- ffx_a.h      shared helper macros (A_GPU / A_GLSL / A_CPU modes)
- ffx_fsr1.h   EASU (edge adaptive upscaling) and RCAS (contrast adaptive sharpening)

Pojav uses these for the experimental sharpening pass (see PREF_SHARPEN_EXPERIMENTAL).
