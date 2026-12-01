package com.finding.social

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

private val Ink = Color(0xFF090909)
private val Panel = Color(0xFF171717)
private val Gold = Color(0xFFD6AD55)
private val Soft = Color(0xFFE8E2D5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContent { FindingApp(this) }
    }
}

@Composable
fun FindingApp(activity: ComponentActivity) {
    val auth = remember { FirebaseAuth.getInstance() }
    var user by remember { mutableStateOf(auth.currentUser) }
    var page by remember { mutableStateOf("Home") }
    var message by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold, background = Ink, surface = Panel,
        onPrimary = Ink, onBackground = Soft, onSurface = Soft
    )) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            if (user == null) {
                AuthScreen(
                    activity = activity,
                    onMessage = { message = it },
                    onSignedIn = { user = auth.currentUser }
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("FINDING", color = Gold, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        IconButton(onClick = {
                            auth.signOut()
                            user = null
                        }) { Icon(Icons.Default.Logout, "Sign out", tint = Gold) }
                    }
                    NavigationBar(containerColor = Panel) {
                        listOf("Home", "Explore", "Create", "Inbox", "Profile").forEach {
                            NavigationBarItem(
                                selected = page == it,
                                onClick = { page = it },
                                icon = {
                                    Icon(
                                        when (it) {
                                            "Home" -> Icons.Default.Home
                                            "Explore" -> Icons.Default.Search
                                            "Create" -> Icons.Default.AddBox
                                            "Inbox" -> Icons.Default.Chat
                                            else -> Icons.Default.Person
                                        }, contentDescription = it
                                    )
                                },
                                label = { Text(it) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Gold, selectedTextColor = Gold,
                                    indicatorColor = Color(0xFF302719),
                                    unselectedIconColor = Soft, unselectedTextColor = Soft
                                )
                            )
                        }
                    }
                    when (page) {
                        "Home" -> HomeScreen()
                        "Explore" -> SimpleScreen("Explore", "Discover public posts and creators.")
                        "Create" -> CreatePostScreen(user!!.uid, { message = it })
                        "Inbox" -> SimpleScreen("Inbox", "Messaging is planned for the next release.")
                        else -> ProfileScreen(user!!.uid, user!!.email ?: "FINDING member")
                    }
                    if (message.isNotBlank()) {
                        Text(message, color = Gold, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    activity: ComponentActivity,
    onMessage: (String) -> Unit,
    onSignedIn: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("FINDING", color = Gold, fontSize = 38.sp, fontWeight = FontWeight.Black)
        Text("Connect. Share. Discover.", color = Soft, modifier = Modifier.padding(bottom = 28.dp))
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            password, { password = it }, label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        GoldButton("Create account") {
            if (email.isBlank() || password.length < 6) onMessage("Enter an email and a password of at least 6 characters.")
            else auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener { onSignedIn() }
                .addOnFailureListener { onMessage(it.localizedMessage ?: "Sign-up failed") }
        }
        GoldButton("Sign in with email") {
            auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener { onSignedIn() }
                .addOnFailureListener { onMessage(it.localizedMessage ?: "Sign-in failed") }
        }
        HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Gold.copy(alpha = .4f))
        Text("Phone sign-in", color = Gold, fontWeight = FontWeight.Bold)
        OutlinedTextField(phone, { phone = it }, label = { Text("+countrycode phone number") }, modifier = Modifier.fillMaxWidth())
        GoldButton("Send OTP") {
            if (!phone.startsWith("+") || phone.length < 8) onMessage("Enter your full phone number with country code.")
            else {
                val options = PhoneAuthOptions.newBuilder(auth)
                    .setPhoneNumber(phone.trim())
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(activity)
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                            auth.signInWithCredential(credential).addOnSuccessListener { onSignedIn() }
                        }
                        override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                            onMessage(e.localizedMessage ?: "Phone verification failed")
                        }
                        override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                            verificationId = id
                            onMessage("OTP sent. Enter the code received on your phone.")
                        }
                    }).build()
                PhoneAuthProvider.verifyPhoneNumber(options)
            }
        }
        OutlinedTextField(otp, { otp = it }, label = { Text("OTP code") }, modifier = Modifier.fillMaxWidth())
        GoldButton("Verify OTP") {
            val id = verificationId
            if (id == null || otp.isBlank()) onMessage("Request an OTP first.")
            else auth.signInWithCredential(PhoneAuthProvider.getCredential(id, otp.trim()))
                .addOnSuccessListener { onSignedIn() }
                .addOnFailureListener { onMessage(it.localizedMessage ?: "OTP verification failed") }
        }
        Text(
            "Google sign-in setup: enable Google provider in Firebase Authentication and add your app SHA fingerprints and OAuth client configuration. The Google button is enabled after that integration.",
            color = Soft.copy(alpha = .65f), fontSize = 11.sp,
            modifier = Modifier.padding(top = 14.dp)
        )
    }
}

@Composable
fun GoldButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
        shape = RoundedCornerShape(12.dp)
    ) { Text(label, fontWeight = FontWeight.Bold) }
}

data class FeedPost(val author: String, val caption: String)

@Composable
fun HomeScreen() {
    var posts by remember { mutableStateOf(listOf(
        FeedPost("FINDING Community", "Welcome to FINDING. Share your moments and discover new perspectives."),
        FeedPost("Creator spotlight", "Your story starts here. Keep your community kind and respectful.")
    )) }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Text("Your feed", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Stories", color = Soft, modifier = Modifier.padding(top = 12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 12.dp)) {
                listOf("Your story", "Friends", "Creators", "Community").forEach {
                    Surface(color = Panel, shape = RoundedCornerShape(18.dp)) {
                        Text(it, color = Gold, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }
        items(posts) { post ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(post.author, color = Gold, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(post.caption, color = Soft)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = {}) { Text("♡ Like", color = Gold) }
                        TextButton(onClick = {}) { Text("Comment", color = Gold) }
                        TextButton(onClick = {}) { Text("Report", color = Soft) }
                    }
                }
            }
        }
    }
}

@Composable
fun CreatePostScreen(uid: String, onMessage: (String) -> Unit) {
    var caption by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Create a post", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Text posts are enabled in this starter. Photo/video upload is the next integration step.", color = Soft)
        OutlinedTextField(
            value = caption, onValueChange = { caption = it },
            label = { Text("What's on your mind?") },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            minLines = 4
        )
        GoldButton("Publish text post") {
            if (caption.isBlank()) onMessage("Write something before publishing.")
            else {
                val data = hashMapOf(
                    "authorId" to uid,
                    "caption" to caption.trim(),
                    "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "visibility" to "public"
                )
                FirebaseFirestore.getInstance().collection("posts").add(data)
                    .addOnSuccessListener { onMessage("Post published.") }
                    .addOnFailureListener { onMessage(it.localizedMessage ?: "Could not publish post.") }
            }
        }
    }
}

@Composable
fun ProfileScreen(uid: String, email: String) {
    var isPrivate by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Your profile", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(email, color = Soft, modifier = Modifier.padding(vertical = 12.dp))
        Text("User ID: $uid", color = Soft.copy(alpha = .65f), fontSize = 11.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Private account", color = Soft, modifier = Modifier.weight(1f))
            Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
        }
        Text(
            "Privacy preference preview only. Server-side follow approvals and Firestore security rules must be deployed before private accounts are secure.",
            color = Gold, fontSize = 12.sp
        )
    }
}

@Composable
fun SimpleScreen(title: String, description: String) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text(title, color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Soft, modifier = Modifier.padding(top = 8.dp))
    }
}
