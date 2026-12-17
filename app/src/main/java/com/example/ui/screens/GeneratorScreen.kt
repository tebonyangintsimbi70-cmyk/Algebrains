package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.caps.ApprovalStatus
import com.example.data.caps.CapsCurriculumRepository
import com.example.data.caps.CapsPromptEngine
import com.example.data.caps.CapsQuestion
import com.example.data.caps.Difficulty
import com.example.data.caps.Grade
import com.example.data.repository.QuestionRepository
import com.example.ui.components.EditQuestionDialog
import com.example.ui.components.QuestionCard
import com.example.ui.theme.AlgebrainPurpleContainer
import com.example.ui.theme.AlgebrainPurplePrimary
import com.example.ui.theme.StatusTeacherApproved
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratorScreen(
    repository: QuestionRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedGrade by remember { mutableStateOf(Grade.GRADE_12) }
    val availableTopics = remember(selectedGrade) {
        CapsCurriculumRepository.getTopicsForGrade(selectedGrade)
    }
    var selectedTopic by remember(selectedGrade) {
        mutableStateOf(availableTopics.firstOrNull() ?: CapsCurriculumRepository.topics.first())
    }
    var selectedSubtopic by remember(selectedTopic) {
        mutableStateOf(selectedTopic.subtopics.firstOrNull() ?: CapsCurriculumRepository.topics.first().subtopics.first())
    }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.MEDIUM) }
    var questionCount by remember { mutableIntStateOf(1) }
    var teacherPrompt by remember { mutableStateOf("") }
    var useOfflineExemplar by remember { mutableStateOf(!repository.ollamaClient.isApiKeyConfigured()) }

    var isGenerating by remember { mutableStateOf(false) }
    var generatedQuestions by remember(selectedGrade, selectedTopic) {
        mutableStateOf<List<CapsQuestion>>(CapsPromptEngine.getVerifiedExemplarQuestions(selectedGrade, selectedTopic))
    }
    var editingQuestion by remember { mutableStateOf<CapsQuestion?>(null) }
    var topicDropdownExpanded by remember { mutableStateOf(false) }
    var subtopicDropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Hero Title Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AlgebrainPurpleContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CAPS Question Studio",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AlgebrainPurplePrimary
                                )
                            )
                            Text(
                                text = "South African Mathematics Curriculum (Grades 10–12)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Studio",
                            tint = AlgebrainPurplePrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Connection Indicator Chip
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (repository.ollamaClient.isApiKeyConfigured()) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = "Status",
                            tint = if (repository.ollamaClient.isApiKeyConfigured()) StatusTeacherApproved else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (repository.ollamaClient.isApiKeyConfigured())
                                "Connected to Ollama Cloud (deepseek-v4.1-flash)"
                            else "Offline Mode / CAPS Verified Exemplars Active",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Section 1: Grade Selection
        item {
            Text(
                text = "1. SELECT GRADE",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = AlgebrainPurplePrimary,
                    letterSpacing = 0.5.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Grade.values().forEach { grade ->
                    val isSelected = grade == selectedGrade
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedGrade = grade
                            val newTopics = CapsCurriculumRepository.getTopicsForGrade(grade)
                            selectedTopic = newTopics.firstOrNull() ?: CapsCurriculumRepository.topics.first()
                            selectedSubtopic = selectedTopic.subtopics.firstOrNull() ?: CapsCurriculumRepository.topics.first().subtopics.first()
                        },
                        label = { Text(grade.displayName, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlgebrainPurplePrimary,
                            selectedLabelColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        }

        // Section 2: Topic & Subtopic Selection
        item {
            Text(
                text = "2. CAPS MATHEMATICS TOPIC & SUBTOPIC",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = AlgebrainPurplePrimary,
                    letterSpacing = 0.5.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Quick Select Topic Chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                availableTopics.forEach { topic ->
                    val isTopicSelected = topic.id == selectedTopic.id
                    FilterChip(
                        selected = isTopicSelected,
                        onClick = {
                            selectedTopic = topic
                            selectedSubtopic = topic.subtopics.firstOrNull() ?: CapsCurriculumRepository.topics.first().subtopics.first()
                        },
                        label = { Text(topic.name, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlgebrainPurplePrimary,
                            selectedLabelColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Topic Selector with Full-Box Tap
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = "${selectedTopic.name} (${selectedTopic.paper.name.replace("_", " ")})",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Selected CAPS Topic") },
                    trailingIcon = {
                        IconButton(onClick = { topicDropdownExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Topic")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                // Transparent click catcher overlay
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { topicDropdownExpanded = true }
                )
                DropdownMenu(
                    expanded = topicDropdownExpanded,
                    onDismissRequest = { topicDropdownExpanded = false }
                ) {
                    availableTopics.forEach { topic ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(topic.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        topic.paper.label,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                selectedTopic = topic
                                selectedSubtopic = topic.subtopics.firstOrNull() ?: CapsCurriculumRepository.topics.first().subtopics.first()
                                topicDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Subtopic Selector with Full-Box Tap
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = "${selectedSubtopic.name} [${selectedSubtopic.commonMarksRange.first}-${selectedSubtopic.commonMarksRange.last} marks]",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Subtopic / Specific Skill") },
                    trailingIcon = {
                        IconButton(onClick = { subtopicDropdownExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Subtopic")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                // Transparent click catcher overlay
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { subtopicDropdownExpanded = true }
                )
                DropdownMenu(
                    expanded = subtopicDropdownExpanded,
                    onDismissRequest = { subtopicDropdownExpanded = false }
                ) {
                    selectedTopic.subtopics.forEach { sub ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(sub.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        sub.description,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                selectedSubtopic = sub
                                subtopicDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Section 3: Difficulty & Quantity
        item {
            Text(
                text = "3. DIFFICULTY & NUMBER OF QUESTIONS",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = AlgebrainPurplePrimary,
                    letterSpacing = 0.5.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Difficulty.values().forEach { diff ->
                    val isSelected = diff == selectedDifficulty
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedDifficulty = diff },
                        label = { Text(diff.displayName) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlgebrainPurplePrimary,
                            selectedLabelColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Stepper for quantity
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Number of Questions", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("CAPS structured questions with full memos", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (questionCount > 1) questionCount-- },
                        enabled = questionCount > 1
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                    Text(
                        text = "$questionCount",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(
                        onClick = { if (questionCount < 5) questionCount++ },
                        enabled = questionCount < 5
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }
            }
        }

        // Section 4: Teacher Custom Instructions & Offline Toggle
        item {
            OutlinedTextField(
                value = teacherPrompt,
                onValueChange = { teacherPrompt = it },
                label = { Text("Teacher Focus Instructions (Optional)") },
                placeholder = { Text("e.g. Focus on questions with fractions, or include an optimization word problem") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Offline Exemplar Mode Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Instant Verified CAPS Exemplars",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Generates instantly without network or when testing offline",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = useOfflineExemplar,
                    onCheckedChange = { useOfflineExemplar = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = AlgebrainPurplePrimary)
                )
            }
        }

        // Section 5: Generate Action Button
        item {
            Button(
                onClick = {
                    isGenerating = true
                    scope.launch {
                        val result = repository.generateQuestions(
                            grade = selectedGrade,
                            topic = selectedTopic,
                            subtopic = selectedSubtopic,
                            difficulty = selectedDifficulty,
                            numQuestions = questionCount,
                            customTeacherNote = teacherPrompt,
                            forceOfflineExemplar = useOfflineExemplar
                        )

                        isGenerating = false
                        if (result.isSuccess) {
                            val list = result.getOrThrow()
                            generatedQuestions = list
                            Toast.makeText(
                                context,
                                "Generated ${list.size} CAPS question(s) with marking memoranda!",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            val err = result.exceptionOrNull()?.localizedMessage ?: "Generation failed"
                            Toast.makeText(
                                context,
                                "AI Generation Notice: $err. Check connection in Settings.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                enabled = !isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AlgebrainPurplePrimary)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Generating CAPS Assessment & Memo...")
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate CAPS Mathematics Questions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        // Section 6: Generated Questions Review
        if (generatedQuestions.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NEWLY GENERATED QUESTIONS (${generatedQuestions.size})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AlgebrainPurplePrimary,
                            letterSpacing = 0.5.sp
                        )
                    )
                    Text(
                        text = "Saved to Question Bank",
                        fontSize = 11.sp,
                        color = StatusTeacherApproved,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            items(generatedQuestions) { q ->
                QuestionCard(
                    question = q,
                    onEditClick = { editingQuestion = q },
                    onToggleApproval = {
                        val newStatus = if (q.approvalStatus == ApprovalStatus.TEACHER_APPROVED)
                            ApprovalStatus.AI_GENERATED else ApprovalStatus.TEACHER_APPROVED
                        scope.launch {
                            repository.updateApproval(q.id, newStatus, "Verified by teacher in studio")
                            generatedQuestions = generatedQuestions.map {
                                if (it.id == q.id) it.copy(approvalStatus = newStatus) else it
                            }
                        }
                    },
                    onDeleteClick = {
                        scope.launch {
                            repository.deleteQuestion(q.id)
                            generatedQuestions = generatedQuestions.filter { it.id != q.id }
                        }
                    },
                    onShareClick = {
                        val sendIntent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(
                                android.content.Intent.EXTRA_TEXT,
                                "${q.questionNumber} [${q.totalMarks} Marks]\n${q.grade.displayName} - ${q.topicName}\n\n${q.questionStem}\n\n" +
                                q.subQuestions.joinToString("\n") { "${it.subNumber} ${it.questionText} [${it.marks}]" } +
                                "\n\nMEMORANDUM:\n${q.markingMemorandum}"
                            )
                            type = "text/plain"
                        }
                        context.startActivity(android.content.Intent.createChooser(sendIntent, "Share CAPS Question"))
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal dialog for editing
    editingQuestion?.let { question ->
        EditQuestionDialog(
            question = question,
            onDismiss = { editingQuestion = null },
            onSave = { updated ->
                scope.launch {
                    repository.saveQuestion(updated)
                    generatedQuestions = generatedQuestions.map { if (it.id == updated.id) updated else it }
                    editingQuestion = null
                    Toast.makeText(context, "Question updated & saved!", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}
