package com.example.mindspaceindividual.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindspaceindividual.model.UserModel
import com.example.mindspaceindividual.repo.UserRepo
import com.example.mindspaceindividual.viewmodel.UserViewModel
import com.example.mindspaceindividual.repo.UserRepoImpl
import com.google.firebase.auth.FirebaseAuth
private val Green = Color(0xFF45695A)
private val PageBg = Color(0xFFDDE5DD)
private val CardBg = Color(0xFFFAF9F7)
private val FieldBg = Color(0xFFEDEDE8)
private val TextDark = Color(0xFF1F2A24)

class LoginActivity : ComponentActivity() {

    private val userViewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                LoginScreen(viewModel = userViewModel)
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: UserViewModel) {

    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBg, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {

            Text(
                text = "MindSpace",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Green
            )

            Spacer(Modifier.height(4.dp))

            Text(text = "Welcome back", fontSize = 13.sp, color = TextDark)

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Email",
                color = TextDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            TextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("you@example.com", fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(50.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = FieldBg,
                    unfocusedContainerColor = FieldBg,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Green
                )
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Password",
                color = TextDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            TextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Your password", fontSize = 12.sp) },
                singleLine = true,
                visualTransformation =
                    if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                trailingIcon = {
                    Text(
                        text = if (passwordVisible) "Hide" else "Show",
                        fontSize = 10.sp,
                        color = Green,
                        modifier = Modifier.clickable {
                            passwordVisible = !passwordVisible
                        }
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(50.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = FieldBg,
                    unfocusedContainerColor = FieldBg,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Green
                )
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    when {
                        email.isBlank() || password.isBlank() -> {
                            Toast.makeText(
                                context,
                                "Please fill all fields",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        !android.util.Patterns.EMAIL_ADDRESS
                            .matcher(email.trim()).matches() -> {
                            Toast.makeText(
                                context,
                                "Enter a valid email",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        else -> {
                            isLoading = true

                            viewModel.login(email.trim(), password) { success, message, _ ->
                                isLoading = false

                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

                                if (success) {
                                    val uid = FirebaseAuth.getInstance().currentUser?.uid
                                        ?: return@login
                                    isLoading = true

                                    UserRepoImpl().getUserById(uid) { user, found, _ ->
                                        isLoading = false

                                        when {
                                            !found || user == null -> {
                                                FirebaseAuth.getInstance().signOut()
                                                Toast.makeText(context, "Could not load your account", Toast.LENGTH_SHORT).show()
                                            }

                                            user.role == "admin" -> {
                                                FirebaseAuth.getInstance().signOut()
                                                Toast.makeText(context, "Admin dashboard coming soon", Toast.LENGTH_LONG).show()
                                            }

                                            else -> {
                                                context.startActivity(Intent(context, UserDashboardActivity::class.java))
                                                (context as? ComponentActivity)?.finish()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8DB6A3))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Log in", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(text = "New here? ", fontSize = 12.sp, color = TextDark)

                Text(
                    text = "Sign up",
                    fontSize = 12.sp,
                    color = Green,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        context.startActivity(
                            Intent(context, SignupActivity::class.java)
                        )
                    }
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Back to home",
                fontSize = 12.sp,
                color = TextDark,
                modifier = Modifier.clickable {
                    context.startActivity(
                        Intent(context, LandingActivity::class.java)
                    )

                    (context as? ComponentActivity)?.finish()
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    MaterialTheme {

        val dummyRepo = object : UserRepo {
            override fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {}
            override fun login(email: String, password: String, callback: (Boolean, String, String) -> Unit) {}
            override fun addUserToDatabase(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {}
            override fun getUserById(userId: String, callback: (UserModel?, Boolean, String) -> Unit) {}
            override fun logout(callback: (Boolean, String) -> Unit) {}
        }
        LoginScreen(viewModel = UserViewModel(repo = dummyRepo))
    }
}