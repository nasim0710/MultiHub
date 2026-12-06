
package com.multihub.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.multihub.app.overlay.FloatingService

class MainActivity : ComponentActivity() {

    private var startAfterPermission = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MultiHubScreen(
                onEnableOverlay = {
                    enableFloatingHub()
                }
            )
        }
    }

    private fun enableFloatingHub() {
        if (Settings.canDrawOverlays(this)) {
            startFloatingService()
        } else {
            startAfterPermission = true

            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )

            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()

        if (
            startAfterPermission &&
            Settings.canDrawOverlays(this)
        ) {
            startAfterPermission = false
            startFloatingService()
        }
    }

    private fun startFloatingService() {
        val intent = Intent(this, FloatingService::class.java)

        ContextCompat.startForegroundService(this, intent)
    }
}

@Composable
fun MultiHubScreen(
    onEnableOverlay: () -> Unit
) {
    val slots = remember {
        mutableStateListOf("Chrome", "YouTube", "Files")
    }

    var nextSlot by remember { mutableIntStateOf(4) }

    val background = Color(0xFF101319)
    val surface = Color(0xFF1D232D)
    val accent = Color(0xFF66E6C2)

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp)
            ) {
                Text(
                    text = "MULTIHUB",
                    color = accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Your apps.\nOne floating space.",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 38.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Manage your favorite apps in one place.",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "APP SLOTS",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${slots.size} slots",
                        color = accent,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                slots.forEach { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .background(
                                surface,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "▣",
                            color = accent,
                            fontSize = 22.sp
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Text(
                            text = app,
                            color = Color.White,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "READY",
                            color = accent,
                            fontSize = 10.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            surface,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            slots.add("New App $nextSlot")
                            nextSlot++
                        }
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "+",
                        color = accent,
                        fontSize = 25.sp
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Add new slot",
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onEnableOverlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Enable Floating Hub",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "MULTIHUB • VERSION 1.0",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                )
            }
        }
    }
}
