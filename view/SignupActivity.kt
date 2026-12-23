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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

private val SignupBackground = Color(0xFFDDE5DD)
private val SignupCard = Color(0xFFFAF9F2)
private val SignupGreen = Color(0xFF8DB6A3)
private val SignupText = Color(0xFF45695A)
private val SignupField = Color(0xFFF0EBE5)

class SignupActivity : ComponentActivity() {

    private val userViewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                SignupScreen(
                    viewModel = userViewModel
                )
            }
        }
    }
}

@Composable
fun SignupScreen(viewModel: UserViewModel) {

    val context = androidx.compose.ui.platform.LocalContext.current

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var agreedToTerms by rememberSaveable { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SignupBackground),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(25.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SignupCard
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 5.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(
                        horizontal = 24.dp,
                        vertical = 24.dp
                    )
                ) {

                    Text(
                        text = "MindSpace",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = SignupText
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Create your account",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    SignupLabel("Name")

                    SignupField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "Aisha",
                        keyboardType = KeyboardType.Text
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SignupLabel("Email")

                    SignupField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "you@example.com",
                        keyboardType = KeyboardType.Email
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SignupLabel("Password")

                    SignupField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "At least 8 characters",
                        keyboardType = KeyboardType.Password,
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onVisibilityChange = {
                            passwordVisible = !passwordVisible
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SignupLabel("Confirm password")

                    SignupField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = "Repeat password",
                        keyboardType = KeyboardType.Password,
                        isPassword = true,
                        passwordVisible = confirmVisible,
                        onVisibilityChange = {
                            confirmVisible = !confirmVisible
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Terms & Conditions checkbox
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Checkbox(
                            checked = agreedToTerms,
                            onCheckedChange = { agreedToTerms = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = SignupGreen
                            )
                        )

                        Text(
                            text = "I agree to the ",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )

                        Text(
                            text = "Terms & Conditions",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SignupText,
                            modifier = Modifier.clickable {
                                context.startActivity(
                                    Intent(context, TermsActivity::class.java)
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {

                            when {
                                name.isBlank() -> {
                                    Toast.makeText(
                                        context,
                                        "Please enter your name",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                email.isBlank() -> {
                                    Toast.makeText(
                                        context,
                                        "Please enter your email",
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

                                password.length < 8 -> {
                                    Toast.makeText(
                                        context,
                                        "Password must be at least 8 characters",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                password != confirmPassword -> {
                                    Toast.makeText(
                                        context,
                                        "Passwords do not match",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                !agreedToTerms -> {
                                    Toast.makeText(
                                        context,
                                        "Please accept the Terms & Conditions",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                else -> {

                                    isLoading = true

                                    viewModel.signUp(
                                        name.trim(),
                                        email.trim(),
                                        password
                                    ) { success, message ->

                                        isLoading = false

                                        Toast.makeText(
                                            context,
                                            message,
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        if (success) {

                                            context.startActivity(
                                                Intent(
                                                    context,
                                                    LoginActivity::class.java
                                                )
                                            )

                                            (context as? ComponentActivity)?.finish()
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(30.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SignupGreen
                        )
                    ) {

                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Sign up",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = "Already have an account? ",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )

                        Text(
                            text = "Log in",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SignupText,
                            modifier = Modifier.clickable {
                                context.startActivity(
                                    Intent(context, LoginActivity::class.java)
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Back to home",
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        modifier = Modifier.clickable {
                            context.startActivity(
                                Intent(context, MainActivity::class.java)
                            )

                            (context as? ComponentActivity)?.finish()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SignupLabel(label: String) {

    Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.DarkGray
    )

    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun SignupField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onVisibilityChange: (() -> Unit)? = null
) {

    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 12.sp,
                color = Color.Gray
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(30.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = if (isPassword) {
            {
                Text(
                    text = if (passwordVisible) "Hide" else "Show",
                    fontSize = 10.sp,
                    color = SignupText,
                    modifier = Modifier.clickable {
                        onVisibilityChange?.invoke()
                    }
                )
            }
        } else {
            null
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = SignupField,
            unfocusedContainerColor = SignupField,
            disabledContainerColor = SignupField,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = SignupText
        )
    )
}

@Preview(showBackground = true)
@Composable
fun SignupScreenPreview() {
    MaterialTheme {
        val dummyRepo = object : UserRepo {
            override fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {}
            override fun login(email: String, password: String, callback: (Boolean, String, String) -> Unit) {}
            override fun addUserToDatabase(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {}
            override fun getUserById(userId: String, callback: (UserModel?, Boolean, String) -> Unit) {}
            override fun logout(callback: (Boolean, String) -> Unit) {}
        }
        SignupScreen(viewModel = UserViewModel(repo = dummyRepo))
    }
}