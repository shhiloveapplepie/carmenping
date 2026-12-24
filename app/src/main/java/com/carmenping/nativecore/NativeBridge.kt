package com.carmenping.nativecore

object NativeBridge {
    init {
        System.loadLibrary("carmenping_core")
    }

    external fun nativeCoreVersion(): String
}
