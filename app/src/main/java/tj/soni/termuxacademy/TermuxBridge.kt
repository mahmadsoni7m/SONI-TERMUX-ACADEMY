package tj.soni.termuxacademy

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.concurrent.atomic.AtomicInteger

object TermuxBridge {

    const val ACTION_RESULT = "tj.soni.termuxacademy.TERMUX_RESULT"

    private val requestCounter = AtomicInteger(5000)

    private val allowedCommands = setOf(
        "pwd",
        "whoami",
        "ls",
        "date"
    )

    fun isInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.termux", 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun runTest(context: Context) {
        val script = """
            echo '=== DEVICE ==='
            echo ANDROID_RELEASE=${'$'}(getprop ro.build.version.release)
            echo ARCH=${'$'}(uname -m)
            echo
            echo '=== TERMUX ENVIRONMENT ==='
            echo HOME=${'$'}HOME
            echo PREFIX=${'$'}PREFIX
            echo
            echo '=== REQUIRED COMMANDS ==='
            for item in bash pkg git python python3 curl; do
                if command -v "${'$'}item" >/dev/null 2>&1; then
                    echo "${'$'}item=OK"
                else
                    echo "${'$'}item=MISSING"
                fi
            done
            echo
            echo '=== STORAGE ==='
            if [ -d "${'$'}HOME/storage/shared" ]; then
                echo SHARED_STORAGE=AVAILABLE
            else
                echo SHARED_STORAGE=NOT_SET_UP
            fi
            echo CHECK_FINISHED
        """.trimIndent()

        sendCommand(context, script, "SYSTEM_CHECK")
    }

    fun runLesson(context: Context, command: String) {
        require(command in allowedCommands) {
            "Ин фармон барои дарс иҷозат дода нашудааст"
        }

        sendCommand(context, command, command)
    }

    private fun sendCommand(
        context: Context,
        script: String,
        label: String
    ) {
        val commandIntent = Intent().apply {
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
                arrayOf("-c", script)
            )
            putExtra(
                "com.termux.RUN_COMMAND_WORKDIR",
                "/data/data/com.termux/files/home"
            )

            // FALSE = visible Termux terminal session
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)

            // 0 = switch to new session and open Termux
            putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0")

            putExtra("com.termux.RUN_COMMAND_COMMAND_LABEL", label)
            putExtra(
                "com.termux.RUN_COMMAND_COMMAND_DESCRIPTION",
                "SONI TERMUX ACADEMY"
            )
        }

        val callbackIntent = Intent(
            context,
            TermuxResultService::class.java
        ).apply {
            putExtra("lessonCommand", label)
        }

        val flags = PendingIntent.FLAG_ONE_SHOT or
            if (Build.VERSION.SDK_INT >= 31) {
                PendingIntent.FLAG_MUTABLE
            } else {
                0
            }

        val callback = PendingIntent.getService(
            context,
            requestCounter.incrementAndGet(),
            callbackIntent,
            flags
        )

        commandIntent.putExtra(
            "com.termux.RUN_COMMAND_PENDING_INTENT",
            callback
        )

        context.startService(commandIntent)
    }
}
