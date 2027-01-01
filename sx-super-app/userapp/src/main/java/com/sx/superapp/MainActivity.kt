package com.sx.superapp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

private val Gold = Color(0xFFD4AF37)
private val Black = Color(0xFF080808)
private val Panel = Color(0xFF171717)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initFirebase(this)
        setContent { UserApp() }
    }
}

private fun initFirebase(context: Context) {
    if (FirebaseApp.getApps(context).isNotEmpty()) return
    if (BuildConfig.FIREBASE_API_KEY == "REPLACE_ME" || BuildConfig.FIREBASE_APP_ID == "REPLACE_ME") return
    val options = FirebaseOptions.Builder().setApiKey(BuildConfig.FIREBASE_API_KEY)
        .setApplicationId(BuildConfig.FIREBASE_APP_ID).setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
        .setDatabaseUrl(BuildConfig.FIREBASE_DATABASE_URL).build()
    FirebaseApp.initializeApp(context, options)
}

@Composable
private fun UserApp() {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var info by remember { mutableStateOf("Sign in to continue") }
    var signedIn by remember { mutableStateOf(false) }
    var features by remember { mutableStateOf(mapOf("deviceInfo" to true, "networkTools" to true, "notifications" to true)) }
    var announcements by remember { mutableStateOf(listOf<String>()) }
    val auth = try { if (FirebaseApp.getApps(context).isNotEmpty()) FirebaseAuth.getInstance() else null } catch (_: Exception) { null }
    val notificationLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()) { granted ->
        info = if (granted) "Notification permission granted" else "Notification permission not granted"
    }

    LaunchedEffect(signedIn) {
        if (signedIn && auth?.currentUser != null) {
            val fref = FirebaseDatabase.getInstance().getReference("settings/features")
            val fl = object : ValueEventListener {
                override fun onDataChange(s: DataSnapshot) {
                    features = mapOf(
                        "deviceInfo" to (s.child("deviceInfo").getValue(Boolean::class.java) ?: true),
                        "networkTools" to (s.child("networkTools").getValue(Boolean::class.java) ?: true),
                        "notifications" to (s.child("notifications").getValue(Boolean::class.java) ?: true)
                    )
                }
                override fun onCancelled(e: DatabaseError) { info = e.message }
            }
            fref.addValueEventListener(fl)
            val aref = FirebaseDatabase.getInstance().getReference("announcements").limitToLast(20)
            val al = object : ValueEventListener {
                override fun onDataChange(s: DataSnapshot) {
                    announcements = s.children.mapNotNull { it.child("title").getValue(String::class.java) }
                }
                override fun onCancelled(e: DatabaseError) {}
            }
            aref.addValueEventListener(al)
        }
    }

    MaterialTheme {
        Column(Modifier.fillMaxSize().background(Black).verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Text("♛", color=Gold, fontSize=48.sp, fontWeight=FontWeight.Bold)
            Text("SX Super App", color=Gold, fontSize=27.sp, fontWeight=FontWeight.ExtraBold)
            Text("Smart Utility Platform", color=Color.LightGray)
            Spacer(Modifier.height(22.dp))
            if (!signedIn || auth == null) {
                Text("Welcome Back", color=Color.White, fontSize=23.sp, fontWeight=FontWeight.Bold)
                OutlinedTextField(email,{email=it},label={Text("Email")},singleLine=true,modifier=Modifier.fillMaxWidth())
                OutlinedTextField(password,{password=it},label={Text("Password")},visualTransformation=PasswordVisualTransformation(),singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    auth?.signInWithEmailAndPassword(email.trim(),password)?.addOnCompleteListener { t ->
                        if(t.isSuccessful) {
                            signedIn=true; info="Signed in"
                            auth.currentUser?.uid?.let { uid ->
                                FirebaseDatabase.getInstance().getReference("users/$uid").updateChildren(
                                    mapOf("email" to email.trim(),"lastSeen" to ServerValue.TIMESTAMP))
                            }
                        } else info=t.exception?.localizedMessage ?: "Login failed"
                    } ?: run { info="Firebase config missing. Add firebase-config.properties first." }
                },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Gold,contentColor=Black)) { Text("LOGIN") }
                Text(info,color=Color.LightGray)
                Text("Create the account in Firebase Authentication before signing in.",color=Color.Gray,fontSize=12.sp)
            } else {
                Text("Your Dashboard",color=Color.White,fontSize=23.sp,fontWeight=FontWeight.Bold)
                Text(info,color=Gold)
                if (features["deviceInfo"] == true) {
                    Tile("Device Information","Android ${Build.VERSION.RELEASE} • ${Build.MODEL}")
                }
                if (features["networkTools"] == true) {
                    Tile("Network Tools","Network status: ${if (android.net.ConnectivityManager::class.java != null) "Available" else "Unknown"}")
                }
                if (features["notifications"] == true) {
                    Tile("Notification Center","App announcements: ${announcements.size}")
                    announcements.forEach { Tile("Announcement",it) }
                    Button(onClick={
                        if (Build.VERSION.SDK_INT >= 33 &&
                            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else info="Notification permission is already granted or not required on this Android version."
                    },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Gold,contentColor=Black)) {
                        Text("ALLOW APP NOTIFICATIONS")
                    }
                } else Tile("Notifications","This feature is disabled by the administrator.")

                AccessibilityCard()
                Tile("Permission status","Android permissions are controlled by you in system Settings. Admin cannot grant them remotely.")
                Button(onClick={
                    auth.signOut(); signedIn=false; info="Signed out"
                },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color.DarkGray)) { Text("LOG OUT") }
            }
        }
    }
}

@Composable
private fun AccessibilityCard() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(accessibilityEnabled(context)) }
    Card(Modifier.fillMaxWidth().padding(vertical=7.dp),colors=CardDefaults.cardColors(containerColor=Panel)) {
        Column(Modifier.padding(15.dp)) {
            Text("Accessibility Permission",color=Gold,fontWeight=FontWeight.Bold)
            Text(if(enabled) "Status: Enabled" else "Status: Not enabled",color=Color.White)
            Text("Optional. Only enable if you understand the service. This app does not read screen text, passwords, messages, or other app notifications.",color=Color.LightGray,fontSize=12.sp)
            Button(onClick={context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))},
                modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Gold,contentColor=Black)) {
                Text("OPEN ACCESSIBILITY SETTINGS")
            }
            OutlinedButton(onClick={enabled=accessibilityEnabled(context)},modifier=Modifier.fillMaxWidth()) { Text("REFRESH STATUS",color=Gold) }
        }
    }
}

@Composable
private fun Tile(title:String,body:String) {
    Card(Modifier.fillMaxWidth().padding(vertical=6.dp),colors=CardDefaults.cardColors(containerColor=Panel)) {
        Column(Modifier.padding(15.dp)) {
            Text(title,color=Gold,fontWeight=FontWeight.Bold)
            Text(body,color=Color.White)
        }
    }
}

private fun accessibilityEnabled(c:Context):Boolean {
    val expected=c.packageName+"/"+UserConsentAccessibilityService::class.java.name
    val raw=Settings.Secure.getString(c.contentResolver,Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
    return raw.split(':').any { it.equals(expected,true) }
}
