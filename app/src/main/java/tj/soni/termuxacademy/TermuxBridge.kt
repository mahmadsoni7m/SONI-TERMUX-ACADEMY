package tj.soni.termuxacademy

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.concurrent.atomic.AtomicInteger

object TermuxBridge {

    const val ACTION_RESULT =
        "tj.soni.termuxacademy.TERMUX_RESULT"

    private val requestCounter = AtomicInteger(2000)

    fun isInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.termux", 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun runTest(context: Context) {
        val command = Intent().apply {
            component = ComponentName(
                "com.termux",
                "com.termux.app.RunCommandService"
            )
            action = "com.termux.RUN_COMMAND"

            putExtra(
                "com.termux.RUN_COMMAND_PATH",
                "/data/data/com.termux/files/usr/bin/bash"
            )

            putExtra(
                "com.termux.RUN_COMMAND_ARGUMENTS",
                arrayOf(
                    "-c",
                    "echo SONI_ACADEMY_CONNECTED; echo HOME=\$HOME; echo PREFIX=\$PREFIX"
                )
            )

            putExtra(
                "com.termux.RUN_COMMAND_WORKDIR",
                "/data/data/com.termux/files/home"
            )

            putExtra("com.termux.RUN_COMMAND_BACKGROUND", true)
            putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "2")
            putExtra(
                "com.termux.RUN_COMMAND_COMMAND_LABEL",
                "SONI ACADEMY CONNECTION TEST"
            )
            putExtra(
                "com.termux.RUN_COMMAND_COMMAND_DESCRIPTION",
                "Санҷиши пайвастшавии SONI TERMUX ACADEMY"
            )
        }

        val callback = Intent(
            context,
            TermuxResultService::class.java
        )

        val flags = PendingIntent.FLAG_ONE_SHOT or
            if (Build.VERSION.SDK_INT >= 31) {
                PendingIntent.FLAG_MUTABLE
            } else {
                0
            }

        val pendingIntent = PendingIntent.getService(
            context,
            requestCounter.incrementAndGet(),
            callback,
            flags
        )

        command.putExtra(
            "com.termux.RUN_COMMAND_PENDING_INTENT",
            pendingIntent
        )

        context.startService(command)
    }
}
