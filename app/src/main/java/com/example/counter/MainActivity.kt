package com.example.counter

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CounterScreen()
            }
        }
    }
}

@Composable
fun CounterScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("counter_prefs", Context.MODE_PRIVATE) }

    var count by remember { mutableStateOf(prefs.getInt("count", 0)) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showToast by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    fun save(value: Int) {
        prefs.edit().putInt("count", value).apply()
    }

    // 滑块动画：跟手 + 松手回弹
    val sliderAnim = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.cover),
                contentDescription = "封面",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "您今年已起飞",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = {
                        count += 1
                        save(count)
                    },
                    modifier = Modifier.weight(1f).height(64.dp)
                ) {
                    Text("+1", fontSize = 24.sp)
                }

                Button(
                    onClick = {
                        if (count <= 0) {
                            showToast = true
                        } else {
                            count -= 1
                            save(count)
                        }
                    },
                    modifier = Modifier.weight(1f).height(64.dp)
                ) {
                    Text("-1", fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("向右滑动以归零", fontSize = 14.sp)

            // 滑块长度减半：用 Box 包一层居中
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Slider(
                    value = sliderAnim.value,
                    onValueChange = { v ->
                        scope.launch {
                            sliderAnim.snapTo(v)
                        }
                    },
                    onValueChangeFinished = {
                        scope.launch {
                            if (sliderAnim.value > 0.95f) {
                                showResetDialog = true
                            }
                            sliderAnim.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            )
                        }
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.fillMaxWidth(0.5f) // 长度减半
                )
            }
        }

        LaunchedEffect(showToast) {
            if (showToast) {
                snackbarHostState.showSnackbar("起飞次数不能为负数")
                showToast = false
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("确认归零") },
            text = { Text("确定要将起飞次数归零吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = {
                    count = 0
                    save(0)
                    showResetDialog = false
                }) {
                    Text("确认")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}
