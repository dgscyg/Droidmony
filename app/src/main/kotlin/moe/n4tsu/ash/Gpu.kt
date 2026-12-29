package moe.n4tsu.ash

/** native/gpu.cc: what the driver HarmonyOS draws with has to know about Android's, because both use one GPU. */
object Gpu {
    @JvmStatic private external fun hint(): Int
    /** For the environment HarmonyOS is started with; empty on every GPU but an Adreno 740 whose Android driver differs from what Mesa expects. */
    @JvmStatic fun environment(): Map<String, String> = try { System.loadLibrary("gpu"); val h = hint(); if (h >= 0) android.util.Log.i("msh", "Adreno 740: Android's driver ${if (h == 1) "sets" else "does not set"} the hint for compressed pictures")
        if (h == 1) mapOf("FD_DEV_FEATURES" to "enable_tp_ubwc_flag_hint=1") else emptyMap() } catch (e: Throwable) { android.util.Log.w("msh", "gpu", e); emptyMap() }
}
