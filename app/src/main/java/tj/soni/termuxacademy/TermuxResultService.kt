package tj.soni.termuxacademy

import android.app.IntentService
import android.content.Intent

class TermuxResultService :
    IntentService("TermuxResultService") {

    override fun onHandleIntent(intent: Intent?) {
        if (intent == null) return

        val result = intent.getBundleExtra("result")

        val response = Intent(
            TermuxBridge.ACTION_RESULT
        ).apply {
            setPackage(packageName)

            putExtra(
                "output",
                result?.getString("stdout").orEmpty()
            )
            putExtra(
                "error",
                result?.getString("stderr").orEmpty()
            )
            putExtra(
                "exitCode",
                result?.getInt("exitCode", -1) ?: -1
            )
            putExtra(
                "termuxError",
                result?.getString("errmsg")
                    ?: result?.getString("err")
                    ?: ""
            )
            putExtra(
                "lessonCommand",
                intent.getStringExtra("lessonCommand").orEmpty()
            )
        }

        sendBroadcast(response)
    }
}
