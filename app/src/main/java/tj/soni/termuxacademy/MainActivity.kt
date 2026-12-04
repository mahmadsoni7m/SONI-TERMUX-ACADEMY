package tj.soni.termuxacademy

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private val status = mutableStateOf("Омода барои санҷиш")
    private val resultText = mutableStateOf("")
    private val termuxOutput = mutableStateOf("")

    private val resultReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return

            val output = intent.getStringExtra("output").orEmpty()
            val error = intent.getStringExtra("error").orEmpty()
            val termuxError =
                intent.getStringExtra("termuxError").orEmpty()
            val exitCode = intent.getIntExtra("exitCode", -1)

            termuxOutput.value = output
            resultText.value = buildString {
                append("Exit code: $exitCode")

                if (output.isNotBlank()) {
                    append("\n\nНатиҷа:\n$output")
                }

                if (error.isNotBlank()) {
                    append("\n\nХато:\n$error")
                }

                if (termuxError.isNotBlank()) {
                    append("\n\nTermux:\n$termuxError")
                }
            }

            status.value = if (exitCode == 0) {
                "Пайвастшавӣ муваффақ шуд!"
            } else {
                "Пайвастшавӣ ноком шуд ё иҷозат дода нашуд"
            }
        }
    }

    override fun onStart() {
        super.onStart()

        ContextCompat.registerReceiver(
            this,
            resultReceiver,
            IntentFilter(TermuxBridge.ACTION_RESULT),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        unregisterReceiver(resultReceiver)
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val installed = TermuxBridge.isInstalled(this)
                val permissionGranted =
                    checkSelfPermission(
                        "com.termux.permission.RUN_COMMAND"
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                AcademySetupScreen(
                    installed = installed,
                    permissionGranted = permissionGranted,
                    status = status.value,
                    result = resultText.value,
                    onTest = {
                        resultText.value = ""
                        termuxOutput.value = ""
                        status.value = "Фармон ба Termux фиристода мешавад..."

                        try {
                            TermuxBridge.runTest(this)
                        } catch (e: Exception) {
                            status.value = "Хато: ${e.message}"
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AcademySetupScreen(
    installed: Boolean,
    permissionGranted: Boolean,
    status: String,
    result: String,
    onTest: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SONI TERMUX ACADEMY",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "SYSTEM SETUP",
            style = MaterialTheme.typography.titleLarge
        )

        HorizontalDivider()

        Text("1. Termux")
        Text(
            if (installed) "Насб шудааст" else "Termux ёфт нашуд",
            color = if (installed) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            }
        )

        Text("2. RUN_COMMAND permission")
        Text(
            if (permissionGranted) "Иҷозат дода шудааст" else "Иҷозат дастрас нест",
            color = if (permissionGranted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            }
        )

        Text("3. Пайвастшавӣ")
        Text(status)

        Button(
            onClick = onTest,
            enabled = installed && permissionGranted,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("RUN SYSTEM CHECK")
        }

        if (result.isNotBlank()) {
            HorizontalDivider()

            Text(
                text = "Натиҷаи санҷиш",
                style = MaterialTheme.typography.titleMedium
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = result,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Text(
            text = "Эзоҳ: Барои пайвастшавӣ Termux бояд иҷозати иҷрои фармонҳоро аз барномаҳои беруна дошта бошад.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
