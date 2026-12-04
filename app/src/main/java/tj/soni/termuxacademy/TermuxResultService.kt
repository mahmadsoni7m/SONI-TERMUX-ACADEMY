package tj.soni.termuxacademy

import android.app.IntentService
import android.content.Intent

class TermuxResultService :
    IntentService("TermuxResultService") {

    override fun onHandleIntent(intent: Intent?) {
        if (intent == null) return

        val result = intent.getBundleExtra("result")

        if (result == null) {
            sendResponse(
                output = "",
                error = "",
                exitCode = -1,
                termuxError = "Ҷавоби Termux холӣ аст"
            )
            return
        }

        val output = result.getString("stdout").orEmpty()
        val error = result.getString("stderr").orEmpty()
        val exitCode = result.getInt("exitCode", -1)
        val termuxError = result.getString("errmsg")
            ?: result.getString("err")
            ?: ""

        sendResponse(output, error, exitCode, termuxError)
    }

    private fun sendResponse(
        output: String,
        error: String,
        exitCode: Int,
        termuxError: String
    ) {
        val response = Intent(
            TermuxBridge.ACTION_RESULT
        ).apply {
            setPackage(packageName)
            putExtra("output", output)
            putExtra("error", error)
            putExtra("exitCode", exitCode)
            putExtra("termuxError", termuxError)
        }

        sendBroadcast(response)
    }
}
