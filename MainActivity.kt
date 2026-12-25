package com.journey1095.leadership

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.journey1095.leadership.data.*
import com.journey1095.leadership.domain.ProgrammeTracker
import com.journey1095.leadership.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getInstance(this)
        setContent {
            Journey1095Theme {
                MainAppScaffold(db)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(db: AppDatabase) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = db.journeyDao()

        LaunchedEffect(Unit) {
        try {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                if (dao.moduleCount() == 0) {
                    val jsonStr = context.assets.open("curriculum_seed.json").bufferedReader().use { it.readText() }
                    val listType = object : TypeToken<List<ModuleEntity>>() {}.type
                    val seeded: List<ModuleEntity> = Gson().fromJson(jsonStr, listType)
                    dao.insertModules(seeded)
                    dao.insertTasks(defaultScheduleTasks())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedModule by remember { mutableStateOf<ModuleEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("1095 Leadership Journey", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("SMU BBA • Global SCM • Lean • Finance • Strategy", color = TextSecondary, fontSize = 11.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyDeep)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = NavyCard) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0; selectedModule = null },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("1095 Hub") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; selectedModule = null },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Library") },
                    label = { Text("Curriculum") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2; selectedModule = null },
                    icon = { Icon(Icons.Default.Schedule, contentDescription = "Schedule") },
                    label = { Text("Daily Plan") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3; selectedModule = null },
                    icon = { Icon(Icons.Default.EditNote, contentDescription = "Journal") },
                    label = { Text("Journal") }
                )
            }
        },
        containerColor = NavyDeep
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (selectedModule != null) {
                ModuleDetailScreen(
                    module = selectedModule!!,
                    onBack = { selectedModule = null },
                    onUpdate = { updated ->
                        scope.launch { dao.updateModule(updated) }
                        selectedModule = updated
                    }
                )
            } else {
                when (selectedTab) {
                    0 -> DashboardScreen(dao)
                    1 -> CurriculumLibraryScreen(dao) { selectedModule = it }
                    2 -> AdaptiveScheduleScreen(dao)
                    3 -> JournalAndBackupScreen(dao, context)
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(dao: JourneyDao) {
    val stats = remember { ProgrammeTracker.calculateStats() }
    val modules by dao.observeAllModules().collectAsState(initial = emptyList())
    val completedCount = modules.count { it.isCompleted }
    val quizPassedCount = modules.count { it.quizPassed }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("1,095-DAY TRANSFORMATION TRACKER", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Day ${stats.currentDay} of 1,095", color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Year ${stats.currentYear} • Month ${stats.currentMonth} • ${stats.remainingDays} Days Remaining", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { stats.percentComplete },
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        color = GoldPrimary,
                        trackColor = NavyElevated
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("12 Nov 2026 → 10 Nov 2029", color = GoldLight, fontSize = 12.sp)
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatMiniCard("Modules Done", "$completedCount / ${modules.size}", Modifier.weight(1f))
                StatMiniCard("Assessments Passed", "$quizPassedCount / ${modules.size}", Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("100% OFFLINE-FIRST ARCHITECTURE ACTIVE", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "All theory deep-dives, historical timelines, ASCII diagrams, case studies, and quizzes are saved locally on your phone for zero-internet commute study.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StatMiniCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, color = GoldPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CurriculumLibraryScreen(dao: JourneyDao, onSelect: (ModuleEntity) -> Unit) {
    var query by remember { mutableStateOf("") }
    val modules by (if (query.isBlank()) dao.observeAllModules() else dao.searchModules(query)).collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search subjects, frameworks, concepts...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldPrimary) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(modules) { mod ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(mod) }
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MODULE ${mod.number} • ${mod.proficiencyLevel.uppercase()}", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(mod.title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(mod.category, color = TextSecondary, fontSize = 12.sp)
                        }
                        if (mod.isCompleted) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = EmeraldSuccess)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleDetailScreen(module: ModuleEntity, onBack: () -> Unit, onUpdate: (ModuleEntity) -> Unit) {
    var selectedAnswer by remember { mutableIntStateOf(-1) }
    val options: List<String> = remember(module.quizOptionsJson) {
        Gson().fromJson(module.quizOptionsJson, object : TypeToken<List<String>>() {}.type)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = GoldPrimary)
                Spacer(Modifier.width(6.dp))
                Text("Back to Curriculum", color = GoldPrimary)
            }
            Text("MODULE ${module.number}: ${module.title}", color = GoldPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Target Level: ${module.proficiencyLevel}", color = GoldLight, fontSize = 13.sp)
        }
        item { SectionCard("1. Origins & Historical Development", module.originsAndHistory) }
        item { SectionCard("2. Key Thinkers & Pioneers", module.pioneers) }
        item { SectionCard("3. Core Concepts & Terminology", module.coreConcepts) }
        item { SectionCard("4. Deep Theoretical Framework", module.theoryDeepDive) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = NavyElevated), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("5. Visual Architecture & Diagram", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(module.asciiDiagram, color = TextPrimary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }
            }
        }
        item { SectionCard("6. Practical Industry Application", module.industryExample) }
        item { SectionCard("7. Step-by-Step Execution Exercise", module.stepByStepExercise) }
        item { SectionCard("8. Assignment & Real-World Case Study", module.assignmentCaseStudy) }
        item { SectionCard("9. Learning Outcomes & Books / References", "${module.learningOutcomes}\n\nBooks: ${module.recommendedBooks}\nRefs: ${module.authoritativeRefs}") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("10. Mastery Assessment Quiz", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(module.quizQuestion, color = TextPrimary, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    options.forEachIndexed { idx, opt ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clickable {
                                selectedAnswer = idx
                                if (idx == module.quizCorrectIndex) {
                                    onUpdate(module.copy(quizPassed = true, isCompleted = true))
                                }
                            }.padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = selectedAnswer == idx, onClick = {
                                selectedAnswer = idx
                                if (idx == module.quizCorrectIndex) {
                                    onUpdate(module.copy(quizPassed = true, isCompleted = true))
                                }
                            })
                            Text(opt, color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                    if (selectedAnswer != -1) {
                        Spacer(Modifier.height(8.dp))
                        val correct = selectedAnswer == module.quizCorrectIndex
                        Text(
                            if (correct) "Correct! Module Marked Complete. ${module.quizExplanation}"
                            else "Review theory above and try again.",
                            color = if (correct) EmeraldSuccess else GoldLight,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionCard(heading: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(heading, color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text(body, color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
fun AdaptiveScheduleScreen(dao: JourneyDao) {
    var tier by remember { mutableStateOf("STANDARD") }
    val tasks by dao.observeTasksByTier(tier).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Adaptive Daily Workload (10 AM–7 PM Shift)", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("MINIMUM", "STANDARD", "EXTENDED").forEach { mode ->
                FilterChip(
                    selected = tier == mode,
                    onClick = { tier = mode },
                    label = { Text(mode) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(tasks) { task ->
                Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = { checked -> scope.launch { dao.updateTask(task.copy(isCompleted = checked)) } }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${task.timeSlot} • ${task.durationMinutes} mins", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(task.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(task.description, color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JournalAndBackupScreen(dao: JourneyDao, context: Context) {
    val entries by dao.observeJournal().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf("") }

    // Live JSON Module File Picker so user can import custom lessons right on their phone!
    val jsonPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                val listType = object : TypeToken<List<ModuleEntity>>() {}.type
                val imported: List<ModuleEntity> = Gson().fromJson(text, listType)
                scope.launch {
                    dao.insertModules(imported)
                    statusMsg = "Imported ${imported.size} custom lesson module(s) offline!"
                }
            } catch (e: Exception) {
                statusMsg = "Import error: Make sure you selected a valid 1095 .json file."
            }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Personal Reflection, Backup & Lesson Importer", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Log Title / Metric") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Key Takeaway / Measurement / Reflection") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            val day = ProgrammeTracker.calculateStats().currentDay.toInt()
                            scope.launch {
                                dao.insertJournal(JournalEntity(timestamp = System.currentTimeMillis(), dayNumber = day, title = title, content = notes, metricTag = "LOG"))
                                title = ""; notes = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = NavyDeep)
                ) { Text("Save Entry") }

                OutlinedButton(onClick = {
                    val file = java.io.File(context.getExternalFilesDir(null), "1095_backup.json")
                    file.writeText(Gson().toJson(entries))
                    statusMsg = "Saved backup: ${file.name}"
                }) { Text("Backup") }

                OutlinedButton(onClick = { jsonPicker.launch("application/json") }) {
                    Text("Import JSON")
                }
            }
            if (statusMsg.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(statusMsg, color = EmeraldSuccess, fontSize = 12.sp)
            }
        }
        items(entries) { entry ->
            Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(10.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Day ${entry.dayNumber} • ${entry.title}", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(entry.content, color = TextPrimary, fontSize = 13.sp)
                }
            }
        }
    }
}

fun defaultScheduleTasks(): List<DailyTaskEntity> = listOf(
    DailyTaskEntity(dayNumber = 1, workloadTier = "MINIMUM", timeSlot = "Morning Commute (1h)", title = "Audio Concept & Flashcard Drill", description = "15-min zero-screen review during Delhi NCR commute.", durationMinutes = 15),
    DailyTaskEntity(dayNumber = 1, workloadTier = "MINIMUM", timeSlot = "Evening Commute (1-1.5h)", title = "Daily Reflection & Core Book Note", description = "10-min summary + 5-min breathwork decompression.", durationMinutes = 15),
    DailyTaskEntity(dayNumber = 1, workloadTier = "STANDARD", timeSlot = "Morning Commute (1h)", title = "Core Module Theory & Quiz", description = "Read 1 structured module section + complete mastery quiz offline.", durationMinutes = 30),
    DailyTaskEntity(dayNumber = 1, workloadTier = "STANDARD", timeSlot = "Evening Commute (1-1.5h)", title = "Case Study / Reading Cadence", description = "20-min reading from 24-book list or workout/nutrition log review.", durationMinutes = 25),
    DailyTaskEntity(dayNumber = 1, workloadTier = "STANDARD", timeSlot = "Home Slot (Pre/Post Work)", title = "Focused Execution Block", description = "35-min hands-on practice (Excel/SQL lab OR Strength/Boxing drills).", durationMinutes = 35),
    DailyTaskEntity(dayNumber = 1, workloadTier = "EXTENDED", timeSlot = "Sunday Morning (90m)", title = "Deep Mastery Session 1", description = "SMU BBA Assignment / Full Strength + Supervised Martial Arts Class.", durationMinutes = 90),
    DailyTaskEntity(dayNumber = 1, workloadTier = "EXTENDED", timeSlot = "Sunday Afternoon (150m)", title = "Deep Mastery Session 2", description = "Capstone Case Study, BI Dashboard Build, or Mobility + Meal Prep.", durationMinutes = 150)
)
