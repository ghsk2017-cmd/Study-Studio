package com.haroonrashid.studystudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF12345A), secondary = androidx.compose.ui.graphics.Color(0xFFC9A64B))) { StudyStudioApp() } }
    }
}

private val curriculum = mapOf(
6 to mapOf("Mathematics" to listOf("Patterns in Mathematics","Lines and Angles","Number Play","Data Handling and Presentation","Prime Time","Perimeter and Area","Fractions","Playing with Constructions","Symmetry","The Other Side of Zero"), "Science" to listOf("The Wonderful World of Science","Diversity in the Living World","Mindful Eating: A Path to a Healthy Body","Exploring Magnets","Measurement of Length and Motion","Materials Around Us","Temperature and its Measurement","A Journey through States of Water","Methods of Separation in Everyday Life","Living Creatures: Exploring their Characteristics","Nature’s Treasures","Beyond Earth")),
7 to mapOf("Mathematics" to listOf("Large Numbers Around Us","Arithmetic Expressions","A Peek Beyond the Point","Expressions Using Letter-Numbers","Parallel and Intersecting Lines","Number Play","A Tale of Three Intersecting Lines","Working with Fractions","Geometric Twins","Operations with Integers","Finding Common Ground","Another Peek Beyond the Point","Connecting the Dots","Constructions and Tilings","Finding the Unknown"), "Science" to listOf("The Ever-Evolving World of Science","Exploring Substances: Acidic, Basic, and Neutral","Electricity: Circuits and their Components","The World of Metals and Non-metals","Changes Around Us: Physical and Chemical","Adolescence: A Stage of Growth and Change","Heat Transfer in Nature","Measurement of Time and Motion","Life Processes in Animals","Life Processes in Plants","Light: Shadows and Reflections","Earth, Moon, and the Sun")),
8 to mapOf("Mathematics" to listOf("A Square and A Cube","Power Play","A Story of Numbers","Quadrilaterals","Number Play","We Distribute, Yet Things Multiply","Proportional Reasoning – 1","Fractions in Disguise","The Baudhayana-Pythagoras Theorem","Proportional Reasoning – 2","Exploring Some Geometric Themes","Tales by Dots and Lines","Algebra Play","Area"), "Science" to listOf("Exploring the Investigative World of Science","The Invisible Living World: Beyond Our Naked Eye","Health: The Ultimate Treasure","Electricity: Magnetic and Heating Effects","Exploring Forces","Pressure, Winds, Storms, and Cyclones","Particulate Nature of Matter","Nature of Matter: Elements, Compounds, and Mixtures","The Amazing World of Solutes, Solvents, and Solutions","Light: Mirrors and Lenses","Keeping Time with the Skies","How Nature Works in Harmony","Our Home: Earth, a Unique Life Sustaining Planet")),
9 to mapOf("Mathematics" to listOf("Number Systems","Polynomials","Coordinate Geometry","Linear Equations in Two Variables","Introduction to Euclid’s Geometry","Lines and Angles","Triangles","Quadrilaterals","Circles","Heron’s Formula","Surface Areas and Volumes","Statistics"), "Science" to listOf("Matter in Our Surroundings","Is Matter Around Us Pure?","Atoms and Molecules","Structure of the Atom","The Fundamental Unit of Life","Tissues","Motion","Force and Laws of Motion","Gravitation","Work and Energy","Sound","Improvement in Food Resources")),
10 to mapOf("Mathematics" to listOf("Real Numbers","Polynomials","Pair of Linear Equations in Two Variables","Quadratic Equations","Arithmetic Progressions","Triangles","Coordinate Geometry","Introduction to Trigonometry","Some Applications of Trigonometry","Circles","Areas Related to Circles","Surface Areas and Volumes","Statistics","Probability"), "Science" to listOf("Chemical Reactions and Equations","Acids, Bases and Salts","Metals and Non-metals","Carbon and its Compounds","Life Processes","Control and Coordination","How do Organisms Reproduce?","Heredity","Light – Reflection and Refraction","The Human Eye and the Colourful World","Electricity","Magnetic Effects of Electric Current","Our Environment"))
)

@Composable
private fun StudyStudioApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("study_studio", 0) }
    var tab by remember { mutableIntStateOf(0) }
    var grade by remember { mutableIntStateOf(6) }
    var subject by remember { mutableStateOf("Mathematics") }
    var chapter by remember { mutableStateOf(curriculum[6]!!["Mathematics"]!!.first()) }
    var expanded by remember { mutableStateOf(false) }
    var explanation by remember { mutableStateOf("") }
    var examples by remember { mutableStateOf("") }
    var applications by remember { mutableStateOf("") }
    var keyPoints by remember { mutableStateOf("") }
    var misconceptions by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var plan by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val chapters = curriculum[grade]?.get(subject).orEmpty()
    val storageKey = "${grade}_${subject}_${chapter}"

    fun loadChapter() {
        explanation = prefs.getString("${storageKey}_explanation", "") ?: ""
        examples = prefs.getString("${storageKey}_examples", "") ?: ""
        applications = prefs.getString("${storageKey}_applications", "") ?: ""
        keyPoints = prefs.getString("${storageKey}_key", "") ?: ""
        misconceptions = prefs.getString("${storageKey}_misconceptions", "") ?: ""
        videoUrl = prefs.getString("${storageKey}_video", "") ?: ""
        if (explanation.isBlank()) explanation = "${chapter}: core idea and meaning.\n\nRead the related section in your prescribed NCERT textbook. Identify the key terms, rules, principles and diagrams. Explain the concept in your own words."
        if (examples.isBlank()) examples = "Worked example 1:\nWrite the given information, identify the concept, show each step and check the result.\n\nPractice: Create one simple example and one challenge question from this chapter."
        if (applications.isBlank()) applications = "Look for ${chapter.lowercase()} in daily life, at home, in school, in shops, during travel or in the local environment. Record one observation and explain how the concept is used."
        if (keyPoints.isBlank()) keyPoints = "Important definitions, formulae, symbols, units and labelled diagrams from the prescribed textbook."
        if (misconceptions.isBlank()) misconceptions = "Common checks:\n• Do not memorise without understanding.\n• Show working and units.\n• Read diagrams and conditions carefully.\n• Verify the answer against the textbook."
    }
    LaunchedEffect(grade, subject) { chapter = curriculum[grade]!![subject]!!.first(); loadChapter() }
    LaunchedEffect(chapter) { loadChapter() }

    Scaffold(bottomBar = {
        NavigationBar {
            listOf("Topics", "AI Explorer", "Videos", "Lesson Plans").forEachIndexed { i, label ->
                NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Text(listOf("📚", "✨", "▶", "📝")[i]) }, label = { Text(label) })
            }
        }
    }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("HAROON RASHID", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("STUDY STUDIO • NCERT MATHEMATICS & SCIENCE • CLASSES VI–X", style = MaterialTheme.typography.labelMedium)
            when (tab) {
                0 -> {
                    Text("Study Material & Student Learning", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var gradeMenu by remember { mutableStateOf(false) }
                        Box { OutlinedButton(onClick = { gradeMenu = true }) { Text("Class $grade ▾") }; DropdownMenu(expanded = gradeMenu, onDismissRequest = { gradeMenu = false }) { (6..10).forEach { DropdownMenuItem(text = { Text("Class $it") }, onClick = { grade = it; gradeMenu = false }) } } }
                        var subjectMenu by remember { mutableStateOf(false) }
                        Box { OutlinedButton(onClick = { subjectMenu = true }) { Text("$subject ▾") }; DropdownMenu(expanded = subjectMenu, onDismissRequest = { subjectMenu = false }) { listOf("Mathematics", "Science").forEach { DropdownMenuItem(text = { Text(it) }, onClick = { subject = it; subjectMenu = false }) } } }
                    }
                    var chapterMenu by remember { mutableStateOf(false) }
                    Box { OutlinedButton(onClick = { chapterMenu = true }, modifier = Modifier.fillMaxWidth()) { Text(chapter, modifier = Modifier.weight(1f)); Text("▾") }; DropdownMenu(expanded = chapterMenu, onDismissRequest = { chapterMenu = false }, modifier = Modifier.heightIn(max = 420.dp)) { chapters.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { chapter = it; chapterMenu = false; expanded = false }) } } }
                    Card { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(chapter, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Tap each section to expand. Edit the notes and save them on this device.", style = MaterialTheme.typography.bodySmall)
                        NoteEditor("Topic Explanation", explanation, { explanation = it })
                        NoteEditor("Worked Examples & Practice", examples, { examples = it })
                        NoteEditor("Daily-life Applications", applications, { applications = it })
                        NoteEditor("Key Points & Formulae", keyPoints, { keyPoints = it })
                        NoteEditor("Misconceptions & Self-assessment", misconceptions, { misconceptions = it })
                        Button(onClick = { prefs.edit().putString("${storageKey}_explanation", explanation).putString("${storageKey}_examples", examples).putString("${storageKey}_applications", applications).putString("${storageKey}_key", keyPoints).putString("${storageKey}_misconceptions", misconceptions).apply() }, modifier = Modifier.fillMaxWidth()) { Text("Save chapter notes") }
                    } }
                }
                1 -> {
                    Text("AI Topic Explorer", style = MaterialTheme.typography.titleLarge)
                    Text("Ask difficult questions, request deeper explanations, examples and applications. Internet and an OpenAI API key are required.")
                    OutlinedTextField(apiKey, { apiKey = it }, label = { Text("OpenAI API key (session only)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField("Class $grade • $subject • $chapter", {}, readOnly = true, label = { Text("Current chapter") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(question, { question = it }, label = { Text("What would you like to understand?") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    var webResearch by remember { mutableStateOf(true) }
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { Checkbox(webResearch, { webResearch = it }); Text("Use web search for further research") }
                    Button(onClick = {
                        if (apiKey.isBlank() || question.isBlank()) { aiAnswer = "Enter an API key and a question first."; return@Button }
                        aiBusy = true; aiAnswer = "Preparing explanation…"
                        scope.launch {
                            try { aiAnswer = askOpenAI(apiKey, "You are a patient NCERT teacher. Explain for Class $grade, subject $subject, chapter $chapter. Give a clear step-by-step explanation, worked examples, daily-life applications, common misconceptions and practice questions. ${if (webResearch) "Use web search where useful and cite sources." else "Do not use web search."}\n\nQuestion: $question", webResearch) }
                            catch (e: Exception) { aiAnswer = "AI request failed: ${e.message}\nCheck internet, API key, model access and API billing." }
                            aiBusy = false
                        }
                    }, enabled = !aiBusy, modifier = Modifier.fillMaxWidth()) { Text(if (aiBusy) "Please wait…" else "Ask AI / Research Topic") }
                    if (aiAnswer.isNotBlank()) Card { Column(Modifier.padding(12.dp)) { Text("AI response", fontWeight = FontWeight.Bold); Text(aiAnswer); Button(onClick = { explanation += "\n\nAI EXPLORATION\n$aiAnswer"; prefs.edit().putString("${storageKey}_explanation", explanation).apply(); aiAnswer = "Saved to this chapter's explanation." }) { Text("Save response to chapter notes") } } }
                }
                2 -> {
                    Text("Chapter Video Links", style = MaterialTheme.typography.titleLarge)
                    Text("Save a separate video or playlist URL for every chapter. Links remain on this device.")
                    OutlinedTextField("Class $grade • $subject • $chapter", {}, readOnly = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(videoUrl, { videoUrl = it }, label = { Text("Paste YouTube / educational video URL") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { prefs.edit().putString("${storageKey}_video", videoUrl.trim()).apply() }, modifier = Modifier.fillMaxWidth()) { Text("Save video link") }
                    OutlinedButton(onClick = { val url = prefs.getString("${storageKey}_video", "") ?: ""; if (url.startsWith("https://") || url.startsWith("http://")) context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }, modifier = Modifier.fillMaxWidth()) { Text("Open saved video") }
                    Text("Note: video URLs are user-managed. This app does not claim to include verified video files for every chapter.", style = MaterialTheme.typography.bodySmall)
                }
                else -> {
                    Text("Annual Lesson Plans", style = MaterialTheme.typography.titleLarge)
                    Text("Create and edit a lesson plan for the selected chapter. Save plans locally on your phone.")
                    OutlinedTextField("Class $grade • $subject • $chapter", {}, readOnly = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(plan, { plan = it }, label = { Text("Objectives, activities, resources, assessment, homework and reflection") }, minLines = 10, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { prefs.edit().putString("plan_${storageKey}", plan).apply() }, modifier = Modifier.fillMaxWidth()) { Text("Save lesson plan") }
                    OutlinedButton(onClick = { plan = prefs.getString("plan_${storageKey}", "") ?: "" }, modifier = Modifier.fillMaxWidth()) { Text("Load saved lesson plan") }
                }
            }
            Text("Study guides are learning aids. Check the prescribed NCERT edition and school syllabus for exact chapter coverage.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun NoteEditor(title: String, value: String, onChange: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp)) {
            TextButton(onClick = { open = !open }, modifier = Modifier.fillMaxWidth()) { Text(if (open) "▼ $title" else "▶ $title", fontWeight = FontWeight.SemiBold) }
            if (open) OutlinedTextField(value, onChange, modifier = Modifier.fillMaxWidth(), minLines = 4, label = { Text("Editable notes") })
            else Text(value.take(150).replace('\n', ' ') + if (value.length > 150) "…" else "", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private suspend fun askOpenAI(apiKey: String, prompt: String, web: Boolean): String = withContext(Dispatchers.IO) {
    val client = OkHttpClient.Builder().callTimeout(90, TimeUnit.SECONDS).build()
    val gson = com.google.gson.JsonObject().apply {
        addProperty("model", "gpt-4.1-mini")
        addProperty("input", prompt)
        if (web) add("tools", com.google.gson.JsonArray().apply { add(com.google.gson.JsonObject().apply { addProperty("type", "web_search_preview") }) })
    }
    val request = Request.Builder().url("https://api.openai.com/v1/responses").addHeader("Authorization", "Bearer $apiKey").addHeader("Content-Type", "application/json").post(gson.toString().toRequestBody("application/json".toMediaType())).build()
    client.newCall(request).execute().use { response ->
        val body = response.body?.string().orEmpty()
        if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}: ${body.take(600)}")
        val root = JsonParser.parseString(body).asJsonObject
        val output = root.getAsJsonArray("output") ?: return@withContext body
        val texts = mutableListOf<String>()
        output.forEach { item ->
            val content = item.asJsonObject.getAsJsonArray("content")
            content?.forEach { part -> if (part.asJsonObject.has("text")) texts += part.asJsonObject.get("text").asString }
        }
        texts.joinToString("\n\n").ifBlank { "The service returned no text. Try again." }
    }
}
