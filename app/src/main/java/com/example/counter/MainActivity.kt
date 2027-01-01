package com.example.counter

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    fun save(value: Int) {
        prefs.edit().putInt("count", value).apply()
    }

    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                    count -= 1
                    save(count)
                },
                modifier = Modifier.weight(1f).height(64.dp)
            ) {
                Text("-1", fontSize = 24.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("向右滑动以归零", fontSize = 14.sp)
        Slider(
            value = 0f,
            onValueChange = { v ->
                if (v > 0.95f) {
                    showResetDialog = true
                }
            },
            valueRange = 0f..1f,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("确认归零") },
            text = { Text("确定要将计数器归零吗？此操作不可撤销。") },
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
