
package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

data class Enemy(
    val lane: Int,
    val y: Float,
    val color: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                RacingGame()
            }
        }
    }
}

@Composable
fun RacingGame() {

    var playing by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }

    var score by remember { mutableStateOf(0) }
    var record by remember { mutableStateOf(0) }
    var lives by remember { mutableStateOf(3) }

    var playerLane by remember { mutableStateOf(1) }
    var roadOffset by remember { mutableStateOf(0f) }

    val enemies = remember {
        mutableStateListOf<Enemy>()
    }

    val enemyColors = listOf(
        Color(0xFFFF5252),
        Color(0xFFFFD740),
        Color(0xFF40C4FF),
        Color(0xFFE040FB)
    )

    fun startGame() {
        score = 0
        lives = 3
        playerLane = 1
        roadOffset = 0f
        enemies.clear()
        gameOver = false
        playing = true
    }

    LaunchedEffect(playing) {

        if (playing) {

            var spawnTimer = 0f
            var previousTime = System.nanoTime()

            while (playing) {

                delay(16)

                val currentTime = System.nanoTime()
                val delta = ((currentTime - previousTime) / 1_000_000_000f)
                    .coerceIn(0f, 0.05f)

                previousTime = currentTime

                roadOffset = (roadOffset + delta * 500f) % 90f

                spawnTimer += delta

                if (spawnTimer >= 1.0f) {
                    spawnTimer = 0f

                    enemies.add(
                        Enemy(
                            lane = Random.nextInt(0, 3),
                            y = -0.15f,
                            color = enemyColors.random()
                        )
                    )
                }

                val speed = 0.65f + score * 0.002f

                val updatedEnemies = enemies.map { enemy ->
                    enemy.copy(y = enemy.y + delta * speed)
                }

                enemies.clear()
                enemies.addAll(updatedEnemies)

                val collision = enemies.any { enemy ->
                    enemy.lane == playerLane &&
                            enemy.y > 0.70f &&
                            enemy.y < 0.91f
                }

                if (collision) {

                    val hitEnemy = enemies.first {
                        it.lane == playerLane &&
                                it.y > 0.70f &&
                                it.y < 0.91f
                    }

                    enemies.remove(hitEnemy)
                    lives--

                    if (lives <= 0) {
                        playing = false
                        gameOver = true

                        if (score > record) {
                            record = score
                        }
                    }
                }

                val passed = enemies.count {
                    it.y > 1.05f
                }

                if (passed > 0) {
                    score += passed
                    enemies.removeAll {
                        it.y > 1.05f
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF10101E))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "🏎️ NEON RACING",
            color = Color(0xFF00E5FF),
            fontSize = 29.sp
        )

        Spacer(modifier = Modifier.height(15.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            Text(
                text = "🏆 $score",
                color = Color.Yellow,
                fontSize = 21.sp
            )

            Text(
                text = "❤️ $lives",
                color = Color.Red,
                fontSize = 21.sp
            )

            Text(
                text = "⭐ $record",
                color = Color.Cyan,
                fontSize = 21.sp
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {

            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {

                val w = size.width
                val h = size.height

                val roadLeft = w * 0.10f
                val roadWidth = w * 0.80f
                val laneWidth = roadWidth / 3f

                // Background
                drawRect(
                    Color(0xFF15352D),
                    size = size
                )

                // Road
                drawRoundRect(
                    color = Color(0xFF292936),
                    topLeft = Offset(roadLeft, 0f),
                    size = Size(roadWidth, h),
                    cornerRadius = CornerRadius(12f)
                )

                // Road borders
                drawLine(
                    color = Color(0xFF00E5FF),
                    start = Offset(roadLeft, 0f),
                    end = Offset(roadLeft, h),
                    strokeWidth = 6f
                )

                drawLine(
                    color = Color(0xFF00E5FF),
                    start = Offset(roadLeft + roadWidth, 0f),
                    end = Offset(roadLeft + roadWidth, h),
                    strokeWidth = 6f
                )

                // Moving road lines
                for (lane in 1..2) {

                    val lineX = roadLeft + laneWidth * lane

                    var lineY = -90f + roadOffset

                    while (lineY < h) {

                        drawLine(
                            color = Color.White.copy(alpha = 0.65f),
                            start = Offset(lineX, lineY),
                            end = Offset(lineX, lineY + 45f),
                            strokeWidth = 5f
                        )

                        lineY += 90f
                    }
                }

                // Enemy cars
                enemies.forEach { enemy ->

                    val centerX = roadLeft +
                            laneWidth * (enemy.lane + 0.5f)

                    val centerY = enemy.y * h

                    drawCar(
                        centerX = centerX,
                        centerY = centerY,
                        laneWidth = laneWidth,
                        color = enemy.color
                    )
                }

                // Player car
                val playerX = roadLeft +
                        laneWidth * (playerLane + 0.5f)

                drawCar(
                    centerX = playerX,
                    centerY = h * 0.82f,
                    laneWidth = laneWidth,
                    color = Color(0xFF00E5FF)
                )
            }

            if (!playing) {

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(
                            Color(0xEE151526),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = if (gameOver)
                            "💥 АВАРИЯ!"
                        else
                            "🏎️ NEON RACING",
                        color = Color.White,
                        fontSize = 26.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (gameOver)
                            "Твой результат: $score"
                        else
                            "Готов к гонке?",
                        color = Color.Yellow,
                        fontSize = 19.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { startGame() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF7C4DFF)
                        )
                    ) {
                        Text(
                            text = "ИГРАТЬ",
                            fontSize = 20.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "УПРАВЛЕНИЕ",
            color = Color.White,
            fontSize = 17.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            Button(
                onClick = {
                    if (playing && playerLane > 0) {
                        playerLane--
                    }
                },
                enabled = playing,
                modifier = Modifier
                    .weight(1f)
                    .height(65.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF3949AB)
                )
            ) {
                Text("⬅", fontSize = 30.sp)
            }

            Spacer(modifier = Modifier.width(15.dp))

            Button(
                onClick = {
                    if (playing && playerLane < 2) {
                        playerLane++
                    }
                },
                enabled = playing,
                modifier = Modifier
                    .weight(1f)
                    .height(65.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF3949AB)
                )
            ) {
                Text("➡", fontSize = 30.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

private fun DrawScope.drawCar(
    centerX: Float,
    centerY: Float,
    laneWidth: Float,
    color: Color
) {

    val carWidth = laneWidth * 0.58f
    val carHeight = size.height * 0.115f

    val left = centerX - carWidth / 2f
    val top = centerY - carHeight / 2f

    // Wheels
    val wheelWidth = carWidth * 0.16f
    val wheelHeight = carHeight * 0.25f

    for (side in listOf(0f, 1f)) {
        for (position in listOf(0.18f, 0.68f)) {

            drawRoundRect(
                color = Color.Black,
                topLeft = Offset(
                    left + side * (carWidth - wheelWidth),
                    top + carHeight * position
                ),
                size = Size(wheelWidth, wheelHeight),
                cornerRadius = CornerRadius(5f)
            )
        }
    }

    // Main car body
    drawRoundRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(carWidth, carHeight),
        cornerRadius = CornerRadius(18f)
    )

    // Front window
    drawRoundRect(
        color = Color(0xFF182A45),
        topLeft = Offset(
            left + carWidth * 0.20f,
            top + carHeight * 0.15f
        ),
        size = Size(
            carWidth * 0.60f,
            carHeight * 0.25f
        ),
        cornerRadius = CornerRadius(8f)
    )

    // Rear window
    drawRoundRect(
        color = Color(0xFF182A45),
        topLeft = Offset(
            left + carWidth * 0.20f,
            top + carHeight * 0.60f
        ),
        size = Size(
            carWidth * 0.60f,
            carHeight * 0.22f
        ),
        cornerRadius = CornerRadius(8f)
    )

    // Headlights
    drawCircle(
        color = Color.White,
        radius = carWidth * 0.07f,
        center = Offset(
            left + carWidth * 0.22f,
            top + carHeight * 0.06f
        )
    )

    drawCircle(
        color = Color.White,
        radius = carWidth * 0.07f,
        center = Offset(
            left + carWidth * 0.78f,
            top + carHeight * 0.06f
        )
    )
}
