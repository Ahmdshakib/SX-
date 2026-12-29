package com.firebdtour.bd

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

private val Gold = Color(0xFFE7B94F)
private val Bg = Color(0xFF090D16)
private val Panel = Color(0xFF151F30)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { UserHome() } }
}

@Composable private fun UserHome() {
    val ctx = LocalContext.current
    var state by remember { mutableStateOf("Firebase sign-in not started") }
    var deviceId by remember { mutableStateOf("Not paired") }
    LaunchedEffect(Unit) {
        FirebaseAuth.getInstance().signInAnonymously().addOnSuccessListener { result ->
            val uid = result.user?.uid ?: return@addOnSuccessListener
            deviceId = uid.take(10)
            val data = mapOf("deviceLabel" to "My Android", "status" to "online", "updatedAt" to System.currentTimeMillis(), "sharingEnabled" to false)
            FirebaseDatabase.getInstance().reference.child("sxappchanger").child("devices").child(uid).setValue(data)
                .addOnSuccessListener { state = "Firebase connected · device status saved" }
                .addOnFailureListener { state = "Firebase write blocked: ${it.message}" }
        }.addOnFailureListener { state = "Firebase sign-in failed: ${it.message}" }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Bg, surface = Panel)) {
        Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("SX APP CHANGER", color = Gold, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text("USER DEVICE · CONSENT-BASED", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) {
                Text("Device connection", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Device ID: $deviceId", color = Gold, modifier = Modifier.padding(top = 8.dp))
                Text(state, color = Color.LightGray, modifier = Modifier.padding(top = 6.dp))
            } }
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Permissions", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Notification access is an Android special permission. Enable it only on this phone and only when you want notifications shared.", color = Color.LightGray)
                Button(onClick = { ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }) { Text("Open Notification Access settings") }
                OutlinedButton(onClick = { ctx.startActivity(Intent(Settings.ACTION_SETTINGS)) }) { Text("Open Android Settings") }
            } }
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) {
                Text("App appearance", color = Color.White, fontWeight = FontWeight.Bold)
                Text("This demo includes a launcher-style customization placeholder. Android does not allow changing another app's real icon/name; a custom launcher or shortcuts can show your chosen labels and icons.", color = Color.LightGray)
            } }
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) {
                Text("Screen sharing", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Live screen sharing is not silently enabled. A future implementation must use Android's system MediaProjection consent dialog and a visible foreground notification for every sharing session.", color = Color.LightGray)
            } }
            Text("Privacy: this starter writes only this app's device status. It does not collect notification text or stream the screen.", color = Color(0xFF9AABC1), style = MaterialTheme.typography.bodySmall)
        }
    }
}
