package com.example.timefighter

import android.os.Bundle
import android.os.CountDownTimer
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import com.example.timefighter.ui.theme.TimefighterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TimefighterTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = androidx.compose.ui.Alignment.Center

                    ) {
                        GameScreen()
                    }

                }
            }
        }
    }
}


@Composable
fun GameScreen() {
    var score by remember { mutableIntStateOf(0) }

    var timeLeft by remember { mutableIntStateOf(60) }
    var gameState by remember { mutableStateOf(GameState.IDLE) }
    var timer: CountDownTimer? by remember { mutableStateOf(null) }


    val goal = 100

    fun startGame() {
        score = 0
        timeLeft = 60
        gameState = GameState.PLAYING
        timer?.cancel()
        timer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeft = (millisUntilFinished / 1000).toInt()
            }

            override fun onFinish() {
                gameState = GameState.ENDED
            }
        }.start()
    }

    fun resetGame() {
        timer?.cancel()
        gameState = GameState.IDLE
        timeLeft = 60
        score = 0
    }


    fun handleGameButton() {
        when (gameState) {

            GameState.IDLE -> startGame()

            GameState.PLAYING -> {

                score++

                if (score >= goal) {

                    timer?.cancel()

                    gameState = GameState.WON

                }

            }

            GameState.ENDED, GameState.WON -> resetGame()

        }

    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.padding(24.dp)
    ) {
        Text("⏳ Time Left: $timeLeft", style = MaterialTheme.typography.headlineSmall)
        UserScore(score)

        LinearProgressIndicator(
            progress = { score / goal.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .padding(horizontal = 16.dp),
        )
        Text("${(score * 100) / goal}% towards goal")

        Button(
            onClick = { handleGameButton() },
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Text(
                text = when (gameState) {
                    GameState.IDLE -> "Start Game"
                    GameState.PLAYING -> "Tap Me!"
                    GameState.ENDED -> "Reset Game"
                    GameState.WON -> "Play Again"
                }
            )
        }
    }


    if (gameState == GameState.WON) {
        AlertDialog(
            onDismissRequest = { resetGame() },
            title = { Text("🎉 Congrats!") },
            text = { Text("You reached $score points and won the game!") },
            confirmButton = {
                TextButton(onClick = { startGame() }) {
                    Text("Try Again")
                }
            },
            dismissButton = {
                TextButton(onClick = {resetGame()}) {
                    Text("Cancel")
                }
            }
        )
    }


}

@Composable
fun UserScore(score: Int, modifier: Modifier = Modifier) {
    Text(
        text = "⭐ Score: $score",
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier
    )
}

enum class GameState {
    IDLE, PLAYING, ENDED, WON
}


@Preview(showBackground = true)
@Composable
fun PreviewGame() {
    TimefighterTheme {
        GameScreen()
    }
}