package com.lancast.tv.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun StandbyScreen(ip: String, pin: String, status: String, update: String, onUpdate: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFF09090B)).padding(48.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("◉  LanCast", fontSize = 30.sp, color = Color(0xFFB5F36B))
            Text("LOCAL NETWORK  /  ${Build.MODEL}", color = Color.LightGray)
        }
        Column {
            Text("Your screen. A little bigger.", fontSize = 42.sp, color = Color.White)
            Spacer(Modifier.height(16.dp))
            Text(status, fontSize = 22.sp, color = Color.LightGray)
            Spacer(Modifier.height(24.dp))
            Text("CONNECT MANUALLY   $ip:8989", fontSize = 20.sp, color = Color(0xFFB5F36B))
            Text("PAIRING PIN   $pin", fontSize = 38.sp, color = Color.White)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Same Wi-Fi or Ethernet. No cloud. No subscription.", color = Color.Gray)
                Text(update, color = Color.LightGray, modifier = Modifier.widthIn(max = 550.dp))
            }
            Button(onClick = onUpdate) { Text("Check for TV app update") }
        }
    }
}
