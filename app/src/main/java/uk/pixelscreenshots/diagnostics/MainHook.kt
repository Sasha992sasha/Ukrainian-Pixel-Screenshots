package uk.pixelscreenshots.diagnostics

import android.util.Log
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook : IXposedHookLoadPackage {
    private fun log(message: String) {
        val line = "UkScreenshots $message"
        try { Log.i("UkScreenshots", line) } catch (_: Throwable) {}
        try { XposedBridge.log(line) } catch (_: Throwable) {}
    }
    private fun cause(error: Throwable): String {
        var current = error
        while (current.cause != null && current.cause !== current) current = current.cause!!
        return "${current.javaClass.name}:${current.message ?: ""}"
    }
    override fun handleLoadPackage(param: XC_LoadPackage.LoadPackageParam) {
        if (param.packageName != "com.google.android.apps.pixel.agent") return
        log("active package=${param.packageName}")
        try {
            val cl = param.classLoader
            val jpm = Class.forName("jpm", false, cl)
            val signature = arrayOf(
                Class.forName("android.content.Context", false, cl), Class.forName("jqn", false, cl),
                Class.forName("inp", false, cl), Class.forName("lua", false, cl), Class.forName("qlt", false, cl),
                Long::class.javaPrimitiveType!!, Double::class.javaPrimitiveType!!, Double::class.javaPrimitiveType!!,
                Double::class.javaPrimitiveType!!, Class.forName("ryo", false, cl), Boolean::class.javaPrimitiveType!!
            )
            val constructor = jpm.declaredConstructors.firstOrNull { it.parameterTypes.contentEquals(signature) }
                ?: throw NoSuchMethodException("jpm constructor signature not found")
            constructor.isAccessible = true
            XposedBridge.hookMethod(constructor, object : XC_MethodHook() {
                override fun afterHookedMethod(hook: MethodHookParam) {
                    try {
                        val target = hook.thisObject ?: throw IllegalStateException("constructor thisObject=null")
                        val allowlistField = target.javaClass.getDeclaredField("i").apply { isAccessible = true }
                        val original = allowlistField.get(target) ?: throw IllegalStateException("jpm.i=null")
                        val originalField = original.javaClass.getDeclaredField("b").apply { isAccessible = true }
                        val originalValues = ((originalField.get(original) as? Iterable<*>) ?: emptyList<Any?>()).map { it?.toString() ?: "" }
                        val builder = original.javaClass.getMethod("k").invoke(original)
                        val messageField = builder.javaClass.getDeclaredField("b").apply { isAccessible = true }
                        val message = messageField.get(builder)
                        val listField = message.javaClass.getDeclaredField("b").apply { isAccessible = true }
                        var list = listField.get(message)
                        if (!(list.javaClass.getMethod("c").invoke(list) as Boolean)) {
                            val rwf = Class.forName("rwf", false, cl)
                            val rvo = Class.forName("rvo", false, cl)
                            list = rvo.getMethod("D", rwf).invoke(null, list)
                            listField.set(message, list)
                        }
                        @Suppress("UNCHECKED_CAST") val mutable = list as MutableList<Any?>
                        mutable.addAll(originalValues)
                        if (!originalValues.contains("Cyrl")) mutable.add("Cyrl")
                        val replacement = builder.javaClass.getMethod("p").invoke(builder)
                        allowlistField.set(target, replacement)
                        val finalValues = ((replacement.javaClass.getDeclaredField("b").apply { isAccessible = true }.get(replacement) as? Iterable<*>) ?: emptyList<Any?>()).map { it?.toString() ?: "" }
                        log("allowlist expanded original=${originalValues.size} final=${finalValues.size} cyrl=${finalValues.count { it == "Cyrl" }}")
                    } catch (error: Throwable) { log("allowlist unchanged error=${cause(error)}") }
                }
            })
            log("hook installed jpm constructor")
        } catch (error: Throwable) { log("incompatible; original behavior preserved error=${cause(error)}") }
    }
}
