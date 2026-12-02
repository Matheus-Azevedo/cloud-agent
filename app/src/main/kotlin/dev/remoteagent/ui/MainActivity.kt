package dev.remoteagent.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.remoteagent.application.ReadOpening

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sentence = ReadOpening().execute().sentence
        setContent {
            MaterialTheme {
                OpeningScreen(sentence)
            }
        }
    }
}

@Composable
fun OpeningScreen(sentence: String) {
    Text(text = sentence)
}
