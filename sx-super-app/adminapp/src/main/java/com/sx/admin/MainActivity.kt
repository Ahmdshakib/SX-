package com.sx.admin

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

private val Gold=Color(0xFFD4AF37)
private val Black=Color(0xFF080808)
private val Panel=Color(0xFF171717)

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        initFirebase(this)
        setContent { AdminApp() }
    }
}
private fun initFirebase(c:Context){
    if(FirebaseApp.getApps(c).isNotEmpty())return
    if(BuildConfig.FIREBASE_API_KEY=="REPLACE_ME"||BuildConfig.FIREBASE_APP_ID=="REPLACE_ME")return
    val o=FirebaseOptions.Builder().setApiKey(BuildConfig.FIREBASE_API_KEY)
        .setApplicationId(BuildConfig.FIREBASE_APP_ID).setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
        .setDatabaseUrl(BuildConfig.FIREBASE_DATABASE_URL).build()
    FirebaseApp.initializeApp(c,o)
}
@Composable
private fun AdminApp(){
    val context=androidx.compose.ui.platform.LocalContext.current
    val auth=try{if(FirebaseApp.getApps(context).isNotEmpty())FirebaseAuth.getInstance() else null}catch(_:Exception){null}
    var email by remember{mutableStateOf("")}
    var password by remember{mutableStateOf("")}
    var signed by remember{mutableStateOf(false)}
    var msg by remember{mutableStateOf("Administrator sign in")}
    var tab by remember{mutableStateOf("Overview")}
    var users by remember{mutableStateOf(listOf<String>())}
    var logs by remember{mutableStateOf(listOf<String>())}
    var title by remember{mutableStateOf("")}
    var body by remember{mutableStateOf("")}
    var device by remember{mutableStateOf(true)}
    var network by remember{mutableStateOf(true)}
    var notifications by remember{mutableStateOf(true)}
    var userCount by remember{mutableIntStateOf(0)}
    LaunchedEffect(signed){
        if(signed){
            val root=FirebaseDatabase.getInstance().reference
            root.child("users").addValueEventListener(object:ValueEventListener{
                override fun onDataChange(s:DataSnapshot){userCount=s.childrenCount.toInt();users=s.children.map{"${it.key} • ${it.child("email").getValue(String::class.java)?: "No email"} • ${it.child("role").getValue(String::class.java)?: "user"}"}}
                override fun onCancelled(e:DatabaseError){msg=e.message}
            })
            root.child("activity").limitToLast(100).addValueEventListener(object:ValueEventListener{
                override fun onDataChange(s:DataSnapshot){logs=s.children.flatMap{u->u.children.map{ev->"${u.key}: ${ev.child("event").getValue(String::class.java)?: "Activity"}"}}.takeLast(100)}
                override fun onCancelled(e:DatabaseError){}
            })
            root.child("settings/features").get().addOnSuccessListener{s->
                device=s.child("deviceInfo").getValue(Boolean::class.java)?:true
                network=s.child("networkTools").getValue(Boolean::class.java)?:true
                notifications=s.child("notifications").getValue(Boolean::class.java)?:true
            }
        }
    }
    MaterialTheme{
        Column(Modifier.fillMaxSize().background(Black).verticalScroll(rememberScrollState()).padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
            Spacer(Modifier.height(22.dp))
            Text("♛",color=Gold,fontSize=46.sp,fontWeight=FontWeight.Bold)
            Text("SX ADMIN PANEL",color=Gold,fontSize=26.sp,fontWeight=FontWeight.ExtraBold)
            if(!signed||auth==null){
                Text("Authorized administrators only",color=Color.LightGray)
                OutlinedTextField(email,{email=it},label={Text("Admin Email")},singleLine=true,modifier=Modifier.fillMaxWidth())
                OutlinedTextField(password,{password=it},label={Text("Password")},visualTransformation=PasswordVisualTransformation(),singleLine=true,modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    if(auth==null){msg="Firebase config missing. Add firebase-config.properties and rebuild."}
                    else auth.signInWithEmailAndPassword(email.trim(),password).addOnCompleteListener{t->
                        if(t.isSuccessful){
                            val uid=auth.currentUser?.uid ?: ""
                            FirebaseDatabase.getInstance().getReference("users/$uid/role").get()
                                .addOnSuccessListener{s->if(s.getValue(String::class.java)=="admin"){signed=true;msg="Admin verified"}else{auth.signOut();msg="Access denied: admin role required"}}
                                .addOnFailureListener{msg="Role check failed: ${it.message}"}
                        }else msg=t.exception?.localizedMessage?:"Login failed"
                    }
                },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Gold,contentColor=Black)){Text("SIGN IN")}
                Text(msg,color=Color.LightGray)
            }else{
                Text("Admin Dashboard",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
                Text(msg,color=Gold)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    listOf("Overview","Users","Features","Notify","Logs").forEach{v->
                        Button(onClick={tab=v},modifier=Modifier.weight(1f),contentPadding=PaddingValues(4.dp),
                            colors=ButtonDefaults.buttonColors(containerColor=if(tab==v)Gold else Panel,contentColor=if(tab==v)Black else Color.White)){Text(v,fontSize=10.sp)}
                    }
                }
                Spacer(Modifier.height(12.dp))
                when(tab){
                    "Overview"->{
                        AdminTile("Registered users",userCount.toString())
                        AdminTile("Activity events",logs.size.toString())
                        AdminTile("Feature control","Use Features to enable or disable app modules.")
                        AdminTile("Security","Admin role is verified from users/{uid}/role.")
                    }
                    "Users"->{
                        AdminTile("User Management","$userCount registered accounts")
                        users.forEach{AdminTile("Account",it)}
                    }
                    "Features"->{
                        Text("Remote feature controls",color=Gold,fontWeight=FontWeight.Bold)
                        FeatureSwitch("Device Information",device){device=it;saveFeature("deviceInfo",it,msgSetter={msg=it})}
                        FeatureSwitch("Network Tools",network){network=it;saveFeature("networkTools",it,msgSetter={msg=it})}
                        FeatureSwitch("Notification Center",notifications){notifications=it;saveFeature("notifications",it,msgSetter={msg=it})}
                        Text("These switches control app features only. They cannot grant or revoke Android system permissions.",color=Color.LightGray,fontSize=12.sp)
                    }
                    "Notify"->{
                        Text("Send Announcement",color=Gold,fontWeight=FontWeight.Bold)
                        OutlinedTextField(title,{title=it},label={Text("Title")},modifier=Modifier.fillMaxWidth())
                        OutlinedTextField(body,{body=it},label={Text("Message")},modifier=Modifier.fillMaxWidth(),minLines=3)
                        Button(onClick={
                            if(title.isBlank()||body.isBlank())msg="Enter title and message"
                            else FirebaseDatabase.getInstance().getReference("announcements").push()
                                .setValue(mapOf("title" to title.trim(),"body" to body.trim(),"createdAt" to ServerValue.TIMESTAMP))
                                .addOnSuccessListener{msg="Announcement published";title="";body=""}
                                .addOnFailureListener{msg="Publish failed: ${it.message}"}
                        },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Gold,contentColor=Black)){Text("PUBLISH ANNOUNCEMENT")}
                        Text("This publishes an in-app announcement. Push notifications require Firebase Cloud Messaging setup separately.",color=Color.LightGray,fontSize=12.sp)
                    }
                    "Logs"->{
                        Text("Recent activity",color=Gold,fontWeight=FontWeight.Bold)
                        if(logs.isEmpty())AdminTile("No activity","No activity records found.")
                        logs.forEach{AdminTile("Activity",it)}
                    }
                }
                Button(onClick={auth?.signOut();signed=false},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color.DarkGray)){Text("LOG OUT")}
            }
        }
    }
}
private fun saveFeature(key:String,value:Boolean,msgSetter:(String)->Unit){
    try{FirebaseDatabase.getInstance().getReference("settings/features/$key").setValue(value)
        .addOnSuccessListener{msgSetter("$key updated")}
        .addOnFailureListener{msgSetter("Update failed: ${it.message}")}
    }catch(e:Exception){msgSetter("Firebase unavailable: ${e.message}")}
}
@Composable private fun FeatureSwitch(label:String,checked:Boolean,onChange:(Boolean)->Unit){
    Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Panel)){
        Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically){
            Text(label,color=Color.White,modifier=Modifier.weight(1f))
            Switch(checked,onChange)
        }
    }
}
@Composable private fun AdminTile(title:String,body:String){
    Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Panel)){
        Column(Modifier.padding(14.dp)){Text(title,color=Gold,fontWeight=FontWeight.Bold);Text(body,color=Color.White)}
    }
}
