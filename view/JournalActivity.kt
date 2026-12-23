package com.example.mindspaceindividual.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val JBg = Color(0xFF171E1C)
private val JCard = Color(0xFF202927)
private val JField = Color(0xFF2A3432)
private val JGreen = Color(0xFF7FB094)
private val JText = Color(0xFFDCEBE3)
private val JMuted = Color(0xFF8A9994)
private val JPurple = Color(0xFF51476A)

class JournalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = JGreen)) {
                JournalScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun JournalScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val today = remember { LocalDate.now() }


    val entryRef = remember(isPreview) {
        if (!isPreview) {
            FirebaseAuth.getInstance().currentUser?.uid?.let {
                FirebaseDatabase.getInstance().getReference("journals").child(it).child(today.toString())
            }
        } else {
            null
        }
    }

    var mood by remember { mutableIntStateOf(0) }
    var gratitude by remember { mutableStateOf("") }
    var journal by remember { mutableStateOf("") }
    var newGoal by remember { mutableStateOf("") }
    val goals = remember { mutableStateListOf<Pair<String, Boolean>>() }
    var loaded by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    fun toast(message: String) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()


    LaunchedEffect(Unit) {
        if (isPreview) {
            mood = 4
            gratitude = "A warm cup of tea and good health"
            journal = "Had a peaceful and productive day."
            goals.clear()
            goals.addAll(listOf("Drink 8 glasses of water" to true, "Go for a walk" to false))
            loaded = true
            return@LaunchedEffect
        }
        if (entryRef == null) {
            toast("Please log in again")
            return@LaunchedEffect
        }
        entryRef.get()
            .addOnSuccessListener { data ->
                mood = data.child("mood").getValue(Int::class.java) ?: 0
                gratitude = data.child("gratitude").getValue(String::class.java) ?: ""
                journal = data.child("journal").getValue(String::class.java) ?: ""
                goals.clear()
                data.child("goals").children.forEach {
                    val text = it.child("text").getValue(String::class.java) ?: ""
                    val done = it.child("done").getValue(Boolean::class.java) ?: false
                    goals.add(text to done)
                }
                loaded = true
            }
            .addOnFailureListener { toast("Could not load: ${it.message}") }
    }

    fun save() {
        val ref = entryRef ?: return
        saving = true
        val entry = mapOf(
            "mood" to mood,
            "gratitude" to gratitude,
            "journal" to journal,
            "goals" to goals.map { mapOf("text" to it.first, "done" to it.second) }
        )
        ref.setValue(entry)
            .addOnSuccessListener {
                saving = false
                toast("Entry saved")
            }
            .addOnFailureListener {
                saving = false
                toast("Not saved: ${it.message}")
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JBg)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("‹ Back", color = JGreen, modifier = Modifier.clickable { onBack() })

        Column {
            Text("Daily Journal", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = JText)
            Text(
                today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())),
                fontSize = 13.sp,
                color = JMuted
            )
        }

        JournalCard {
            Heading("How are you feeling?")
            Spacer(Modifier.height(12.dp))
            val moods = listOf(
                "Very low" to Color(0xFF7A4F59),
                "Low" to Color(0xFF8A6350),
                "Okay" to Color(0xFF8A7A50),
                "Good" to Color(0xFF5F7A5C),
                "Great" to Color(0xFF497056)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                moods.forEachIndexed { index, (label, color) ->
                    val selected = mood == index + 1
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(3.dp, if (selected) JGreen else Color.Transparent, CircleShape)
                                .clickable { mood = index + 1 }
                        )
                        Text(label, fontSize = 10.sp, color = if (selected) JText else JMuted)
                    }
                }
            }
        }

        JournalCard {
            Heading("Gratitude")
            JournalInput(gratitude, { gratitude = it }, "What are you grateful for?")
            Spacer(Modifier.height(12.dp))
            Heading("Journal")
            JournalInput(journal, { journal = it }, "How was your day?", lines = 4)
        }

        JournalCard {
            Heading("Today's goals")
            goals.forEachIndexed { index, (text, done) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = done, onClick = { goals[index] = text to !done })
                    Text(text, fontSize = 13.sp, color = if (done) JMuted else JText)
                }
            }
            JournalInput(newGoal, { newGoal = it }, "Add a goal")
            TextButton(
                onClick = {
                    if (newGoal.isNotBlank()) {
                        goals.add(newGoal.trim() to false)
                        newGoal = ""
                    }
                }
            ) {
                Text("+ Add goal")
            }
        }

        Button(
            onClick = { save() },
            enabled = loaded && !saving,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(if (saving) "Saving..." else "Save entry", fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(JPurple, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text("Quote of the day", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = JText)
            Text("“Small steps, taken daily, still count.”", fontSize = 13.sp, color = JText)
        }
    }
}

@Composable
private fun JournalCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(JCard, RoundedCornerShape(16.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun Heading(text: String) {
    Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = JText)
}

@Composable
private fun JournalInput(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    lines: Int = 1
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(hint, fontSize = 13.sp, color = JMuted) },
        minLines = lines,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = JField,
            unfocusedContainerColor = JField,
            focusedTextColor = JText,
            unfocusedTextColor = JText,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Preview(showBackground = true)
@Composable
fun JournalScreenPreview() {
    MaterialTheme(colorScheme = darkColorScheme(primary = JGreen)) {
        JournalScreen(onBack = {})
    }
}