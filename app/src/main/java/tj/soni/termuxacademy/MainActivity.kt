package tj.soni.termuxacademy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AcademyHome()
            }
        }
    }
}

@Composable
fun AcademyHome() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "SONI TERMUX ACADEMY",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Аз сифр то мутахассиси Termux",
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.bodyLarge
            )

            Button(
                onClick = {},
                modifier = Modifier.padding(top = 28.dp)
            ) {
                Text("Оғози омӯзиш")
            }

            Text(
                text = "Версия 1.0",
                modifier = Modifier.padding(top = 20.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
