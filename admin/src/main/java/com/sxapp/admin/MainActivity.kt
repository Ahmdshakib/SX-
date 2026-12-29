package com.sxapp.admin

import android.os.Bundle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

private val Gold = Color(0xFFE7B94F)
private val Bg = Color(0xFF090D16)
private val Panel = Color(0xFF151F30)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setProjectId("firebdtour")
                .setApplicationId("1:578931478601:android:fd01fb001620bf81626f98")
                .setApiKey("AIzaSyARBZ2qwxYO8gMtSjXhxKb7mlX7b69lNpI")
                .setDatabaseUrl("https://firebdtour-default-rtdb.firebaseio.com")
                .setStorageBucket("firebdtour.firebasestorage.app")
                .build()
            FirebaseApp.initializeApp(this, options)
        }
        setContent { AdminHome() }
    }
}

@Composable private fun AdminHome() {
    var status by remember { mutableStateOf("Admin sign-in not started") }
    var uid by remember { mutableStateOf("—") }
    LaunchedEffect(Unit) {
        FirebaseAuth.getInstance().signInAnonymously().addOnSuccessListener { r -> uid = r.user?.uid?.take(10) ?: "—"; status = "Firebase Auth connected" }
            .addOnFailureListener { status = "Firebase Auth failed: ${it.message}" }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Bg, surface = Panel)) {
        Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("SX ADMIN PANEL", color = Gold, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text("DEVICE MANAGEMENT · DEMO", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) {
                Text("Admin connection", color = Color.White, fontWeight = FontWeight.Bold)
                Text(status, color = Gold, modifier = Modifier.padding(top = 8.dp))
                Text("Admin session: $uid", color = Color.LightGray)
            } }
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) {
                Text("Paired devices", color = Color.White, fontWeight = FontWeight.Bold)
                Text("No secure pairing service configured yet.", color = Color.LightGray, modifier = Modifier.padding(top = 8.dp))
                Text("A trusted backend (Cloud Functions or another server) must verify one-time pairing codes and grant the admin access to a specific device. This app intentionally does not expose every Firebase device record to anonymous users.", color = Color.LightGray, modifier = Modifier.padding(top = 8.dp))
            } }
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) {
                Text("Monitoring", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Notification viewing and live screen viewing are not active in this starter. They require explicit device-side consent, a visible sharing indicator, secure pairing, and scoped access rules.", color = Color.LightGray, modifier = Modifier.padding(top = 8.dp))
            } }
            Text("Firebase project: firebdtour · Realtime Database", color = Color(0xFF9AABC1), style = MaterialTheme.typography.bodySmall)
        }
    }
}
