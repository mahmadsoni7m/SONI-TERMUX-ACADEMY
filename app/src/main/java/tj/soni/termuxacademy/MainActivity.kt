package tj.soni.termuxacademy

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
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
import tj.soni.termuxacademy.lessons.Lesson01

class MainActivity : ComponentActivity() {

    private val status = mutableStateOf("Омода барои санҷиш")
    private val resultText = mutableStateOf("")
    private val completedCommands = mutableStateOf(setOf<String>())
    private val xp = mutableIntStateOf(0)

    private val resultReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return

            val output = intent.getStringExtra("output").orEmpty()
            val error = intent.getStringExtra("error").orEmpty()
            val termuxError = intent.getStringExtra("termuxError").orEmpty()
            val exitCode = intent.getIntExtra("exitCode", -1)
            val command = intent.getStringExtra("lessonCommand").orEmpty()

            resultText.value = buildString {
                append("Exit code: $exitCode")
                if (output.isNotBlank()) append("\n\nНатиҷа:\n$output")
                if (error.isNotBlank()) append("\n\nХато:\n$error")
                if (termuxError.isNotBlank()) append("\n\nTermux:\n$termuxError")
            }

            if (command == "SYSTEM_CHECK") {
                status.value = if (exitCode == 0) {
                    "Санҷиши система муваффақ шуд!"
                } else {
                    "Санҷиши система ноком шуд"
                }
                return
            }

            val valid = when (command) {
                "pwd" -> exitCode == 0 && output.trim().startsWith("/")
                "whoami" -> exitCode == 0 && output.trim().isNotEmpty()
                "ls" -> exitCode == 0
                "date" -> exitCode == 0 && output.trim().isNotEmpty()
                else -> false
            }

            if (valid) {
                if (command !in completedCommands.value) {
                    val updated = completedCommands.value + command
                    completedCommands.value = updated

                    getSharedPreferences(
                        "academy_progress",
                        MODE_PRIVATE
                    ).edit()
                        .putStringSet("completed_commands", updated)
                        .putInt("xp", updated.size * 10)
                        .apply()

                    xp.intValue = updated.size * 10
                    status.value = "Офарин! Машқ дуруст иҷро шуд. +10 XP"
                } else {
                    status.value = "Ин машқ аллакай иҷро шудааст!"
                }
            } else {
                status.value = "Ҷавоб дуруст нест. Боз кӯшиш кун."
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

        val prefs = getSharedPreferences(
            "academy_progress",
            MODE_PRIVATE
        )

        completedCommands.value =
            prefs.getStringSet("completed_commands", emptySet())
                ?.toSet() ?: emptySet()

        xp.intValue = prefs.getInt("xp", 0)

        setContent {
            MaterialTheme {
                val installed = TermuxBridge.isInstalled(this)
                val permissionGranted =
                    checkSelfPermission(
                        "com.termux.permission.RUN_COMMAND"
                    ) == PackageManager.PERMISSION_GRANTED

                AcademyScreen(
                    installed = installed,
                    permissionGranted = permissionGranted,
                    status = status.value,
                    result = resultText.value,
                    xp = xp.intValue,
                    completed = completedCommands.value,
                    onSystemCheck = {
                        resultText.value = ""
                        status.value = "Санҷиши система оғоз шуд..."
                        try {
                            TermuxBridge.runTest(this)
                        } catch (e: Exception) {
                            status.value = "Хато: ${e.message}"
                        }
                    },
                    onRunLesson = { command ->
                        resultText.value = ""
                        status.value = "Фармони $command иҷро мешавад..."
                        try {
                            TermuxBridge.runLesson(this, command)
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
fun AcademyScreen(
    installed: Boolean,
    permissionGranted: Boolean,
    status: String,
    result: String,
    xp: Int,
    completed: Set<String>,
    onSystemCheck: () -> Unit,
    onRunLesson: (String) -> Unit
) {
    var showLessons by remember { mutableStateOf(false) }

    if (showLessons) {
        LessonScreen(
            xp = xp,
            completed = completed,
            status = status,
            result = result,
            onBack = { showLessons = false },
            onRunLesson = onRunLesson
        )
    } else {
        SetupScreen(
            installed = installed,
            permissionGranted = permissionGranted,
            status = status,
            result = result,
            onSystemCheck = onSystemCheck,
            onOpenLessons = { showLessons = true }
        )
    }
}

@Composable
fun SetupScreen(
    installed: Boolean,
    permissionGranted: Boolean,
    status: String,
    result: String,
    onSystemCheck: () -> Unit,
    onOpenLessons: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "SONI TERMUX ACADEMY",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("SYSTEM SETUP", style = MaterialTheme.typography.titleLarge)
        HorizontalDivider()

        Text("1. Termux")
        Text(
            if (installed) "Насб шудааст" else "Termux ёфт нашуд",
            color = if (installed) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error
        )

        Text("2. RUN_COMMAND permission")
        Text(
            if (permissionGranted) "Иҷозат дода шудааст"
            else "Иҷозат дастрас нест",
            color = if (permissionGranted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error
        )

        Text("3. Ҳолати система")
        Text(status)

        Button(
            onClick = onSystemCheck,
            enabled = installed && permissionGranted,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("RUN SYSTEM CHECK")
        }

        if (result.isNotBlank()) {
            HorizontalDivider()
            Text("Натиҷаи санҷиш", style = MaterialTheme.typography.titleMedium)
            ResultPanel(result)
        }

        Button(
            onClick = onOpenLessons,
            enabled = installed && permissionGranted,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("OPEN LESSONS")
        }

        Text(
            "Пайвастшавӣ ба Termux барои иҷрои машқҳои амалӣ истифода мешавад.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun LessonScreen(
    xp: Int,
    completed: Set<String>,
    status: String,
    result: String,
    onBack: () -> Unit,
    onRunLesson: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "SONI TERMUX ACADEMY",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("LESSON 01", style = MaterialTheme.typography.titleLarge)
        Text(Lesson01.title, style = MaterialTheme.typography.headlineSmall)
        Text(Lesson01.description)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Пешрафти ту", style = MaterialTheme.typography.titleMedium)
                Text("$xp XP", style = MaterialTheme.typography.headlineMedium)
                Text("${completed.size} аз ${Lesson01.commands.size} машқ иҷро шуд")
            }
        }

        HorizontalDivider()

        Lesson01.commands.forEach { lesson ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        lesson.title,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            "$ ${lesson.command}",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Text(lesson.explanation)
                    Text(
                        "Мисол: ${lesson.example}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (lesson.id in completed) {
                        Text(
                            "✓ Иҷро шуд • 10 XP",
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Button(
                            onClick = {
                                onRunLesson(lesson.command)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("ИҶРО КАРДАН")
                        }
                    }
                }
            }
        }

        Text(status, style = MaterialTheme.typography.bodyMedium)

        if (result.isNotBlank()) {
            Text("Натиҷаи Termux", style = MaterialTheme.typography.titleMedium)
            ResultPanel(result)
        }

        if (completed.size == Lesson01.commands.size) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("ТАБРИК! 🎉", style = MaterialTheme.typography.titleLarge)
                    Text("Ту дарси аввалро ба анҷом расондӣ!")
                    Text("Ҷамъ: $xp XP")
                }
            }
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("БАРГАШТАН")
        }
    }
}

@Composable
fun ResultPanel(result: String) {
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
