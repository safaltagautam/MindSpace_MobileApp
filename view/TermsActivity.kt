package com.example.mindspaceindividual.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TermsBackground = Color(0xFFDDE5DD)
private val TermsCard = Color(0xFFFAF9F2)
private val TermsGreen = Color(0xFF8DB6A3)
private val TermsText = Color(0xFF45695A)

class TermsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                // finish() closes this page and returns to Sign up
                TermsScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun TermsScreen(onBack: () -> Unit) {
    val sections = listOf(
        "1. Using MindSpace" to "By creating an account, you agree to use MindSpace only for personal and lawful purposes.",
        "2. Your account" to "Give accurate information and keep your password private. You are responsible for activity on your account.",
        "3. Your data" to "We store your name, email and the entries you add so the app can work. We do not sell your personal information.",
        "4. Not medical advice" to "MindSpace helps you reflect on your day. It does not replace a doctor, counsellor or emergency service.",
        "5. Changes to these terms" to "These terms may be updated. Continuing to use the app means you accept the updated terms."
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TermsBackground)
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = TermsCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Terms & Conditions",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TermsText
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    sections.forEach { (title, body) ->
                        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(body, fontSize = 13.sp, lineHeight = 20.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TermsGreen)
                ) {
                    Text("Back to sign up", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TermsScreenPreview() {
    MaterialTheme {
        TermsScreen(onBack = {})
    }
}