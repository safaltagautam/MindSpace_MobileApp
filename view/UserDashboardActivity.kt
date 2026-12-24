package com.example.mindspaceindividual.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindspaceindividual.repo.UserRepoImpl
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DashBg = Color(0xFFF7F5EE)
private val DashCard = Color(0xFFFEFDF8)
private val DashGreen = Color(0xFF45695A)
private val DashSoftGreen = Color(0xFFE3EEE8)
private val DashQuote = Color(0xFFE9E0F3)
private val DashQuoteText = Color(0xFF66567A)

class UserDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                var name by remember { mutableStateOf("User") }
                var role by remember { mutableStateOf("user") }
                var created by remember { mutableStateOf("-") }

                LaunchedEffect(Unit) {
                    val user = FirebaseAuth.getInstance().currentUser ?: return@LaunchedEffect

                    user.metadata?.creationTimestamp?.let {
                        created = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(it))
                    }

                    UserRepoImpl().getUserById(user.uid) { model, success, _ ->
                        if (success && model != null) {
                            name = model.name.ifBlank { "User" }
                            role = model.role
                        }
                    }
                }

                DashboardScreen(name, role, created)
            }
        }
    }
}

@Composable
fun DashboardScreen(name: String, role: String, created: String) {
    val context = LocalContext.current
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
    val features = listOf(
        Triple("📓", "Daily Journal", "0 total entries"),
        Triple("✅", "Habit Tracker", "0% weekly completion"),
        Triple("💧", "Water Tracker", "Daily goal: 8 glasses"),
        Triple("📅", "Mood Calendar", "Your month at a glance"),
        Triple("📊", "Weekly Stats", "Mood, water and habits"),
        Triple("👤", "Profile & Settings", "Appearance and account")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DashBg)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("MindSpace", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DashGreen)
            Surface(shape = CircleShape, color = Color(0xFF8DB6A3), modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column {
            Text("$greeting, $name", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DashGreen)
            Text("What would you like to look after today?", fontSize = 13.sp, color = Color.Gray)
        }

        Surface(shape = RoundedCornerShape(20.dp), color = DashSoftGreen) {
            Text(
                "🔥 0-day active streak",
                fontSize = 12.sp,
                color = DashGreen,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DashCard)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoRow("Name", name)
                InfoRow("Role", role.replaceFirstChar { it.uppercase() })
                InfoRow("Account created", created)
            }
        }


        features.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { (icon, title, subtitle) ->
                    Card(
                        onClick = {
                            when (title) {
                                "Daily Journal" -> context.startActivity(Intent(context, JournalActivity::class.java))
                                "Habit Tracker" -> context.startActivity(Intent(context, HabitActivity::class.java))
                                "Water Tracker" -> context.startActivity(Intent(context, WaterActivity::class.java))
                                else -> Toast.makeText(context, "$title coming soon", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 130.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DashCard)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(shape = RoundedCornerShape(10.dp), color = DashSoftGreen) {
                                Text(icon, modifier = Modifier.padding(8.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DashGreen)
                            Text(subtitle, fontSize = 11.sp, lineHeight = 15.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = DashQuote
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Quote of the day", fontSize = 11.sp, color = DashQuoteText)
                Spacer(Modifier.height(6.dp))
                Text(
                    "“One glass of water, one deep breath, one good moment.”",
                    fontSize = 13.sp,
                    color = DashQuoteText
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DashGreen)
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
fun DashboardScreenPreview() {
    MaterialTheme {
        DashboardScreen("User", "user", "December 22, 2026")
    }
}