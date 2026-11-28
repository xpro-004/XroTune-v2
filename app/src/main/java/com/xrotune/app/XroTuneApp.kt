package com.xrotune.app

import android.app.Application
import android.content.Context
import android.os.Build
import java.io.File

/**
 * Records the last uncaught exception to disk so a crash can be reported without adb:
 * the next launch surfaces it in the Downloads diagnostics footer.
 */
class XroTuneApp : Application() {

    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val report = buildString {
                    appendLine("${Build.MANUFACTURER} ${Build.MODEL} / API ${Build.VERSION.SDK_INT}")
                    appendLine("thread=${thread.name}")
                    appendLine(throwable.stackTraceToString())
                }
                File(filesDir, CRASH_FILE).writeText(report)
            }
            previous?.uncaughtException(thread, throwable) ?: Runtime.getRuntime().halt(2)
        }
    }

    companion object {
        private const val CRASH_FILE = "last_crash.txt"

        fun lastCrash(context: Context): String? = runCatching {
            File(context.applicationContext.filesDir, CRASH_FILE)
                .takeIf { it.exists() }
                ?.readText()
                ?.takeIf { it.isNotBlank() }
        }.getOrNull()

        fun clearLastCrash(context: Context) {
            runCatching { File(context.applicationContext.filesDir, CRASH_FILE).delete() }
        }
    }
}
