package com.example.counter

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

    // 滑块动画值
    var sliderTarget by remember { mutableStateOf(0f) }
    val animatedSlider by animateFloatAsState(
        targetValue = sliderTarget,
        animationSpec = tween(durationMillis = 300),
        label = "sliderAnim"
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 顶部标题
            Text(
                text = "您今年已起飞",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 数字显示区域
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

            // 加一 / 减一 按钮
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

            Spacer(modifier = Modifier.height(24.dp))

            // 底部滑动归零（带动画）
            Text("向右滑动以归零", fontSize = 14.sp)
            Slider(
                value = animatedSlider,
                onValueChange = { v ->
                    sliderTarget = v
                    if (v > 0.95f) {
                        showResetDialog = true
                    }
                },
                valueRange = 0f..1f,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = 0.95f + 0.05f * animatedSlider }
            )
        }

        // 处理负数提示
        LaunchedEffect(showToast) {
            if (showToast) {
                snackbarHostState.showSnackbar("起飞次数不能为负数")
                showToast = false
            }
        }
    }

    // 归零确认弹窗
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("确认归零") },
            text = { Text("确定要将起飞次数归零吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = {
                    count = 0
                    save(0)
                    sliderTarget = 0f
                    showResetDialog = false
                }) {
                    Text("确认")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    sliderTarget = 0f
                    showResetDialog = false
                }) {
                    Text("取消")
                }
            }
        )
    }
}
