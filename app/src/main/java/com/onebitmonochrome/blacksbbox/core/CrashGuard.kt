package com.onebitmonochrome.blacksbbox.core

import android.content.Context
import android.os.Build
import android.os.Process
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashGuard {

    private const val FILE_NAME = "crash_last.txt"

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) {
            return
        }
        installed = true
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching { write(appContext, "uncaught", throwable) }
            if (previous != null) {
                previous.uncaughtException(thread, throwable)
            } else {
                Process.killProcess(Process.myPid())
                kotlin.system.exitProcess(10)
            }
        }
    }

    fun record(context: Context, tag: String, throwable: Throwable) {
        runCatching { write(context.applicationContext, tag, throwable) }
    }

    fun lastReport(context: Context): String {
        val file = File(context.applicationContext.filesDir, FILE_NAME)
        if (!file.exists()) {
            return ""
        }
        return runCatching { file.readText() }.getOrDefault("")
    }

    fun clear(context: Context) {
        runCatching { File(context.applicationContext.filesDir, FILE_NAME).delete() }
    }

    private fun write(context: Context, tag: String, throwable: Throwable) {
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(Date())
        val header = buildString {
            append("时间: ").append(time).append('\n')
            append("类型: ").append(tag).append('\n')
            append("应用: ").append(context.packageName).append('\n')
            append("版本: ").append(appVersion(context)).append('\n')
            append("系统: Android ").append(Build.VERSION.RELEASE)
            append(" (API ").append(Build.VERSION.SDK_INT).append(")\n")
            append("机型: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n')
            append("ABI: ").append(Build.SUPPORTED_ABIS.joinToString(",")).append('\n')
            append("---\n")
        }
        val body = throwable.stackTraceToString().take(6000)
        File(context.filesDir, FILE_NAME).writeText(header + body)
    }

    private fun appVersion(context: Context): String {
        return runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.versionName ?: "unknown"
        }.getOrDefault("unknown")
    }
}
