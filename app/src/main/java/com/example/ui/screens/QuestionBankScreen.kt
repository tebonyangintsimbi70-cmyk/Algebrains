package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.caps.ApprovalStatus
import com.example.data.caps.CapsQuestion
import com.example.data.caps.Grade
import com.example.data.repository.QuestionRepository
import com.example.ui.components.EditQuestionDialog
import com.example.ui.components.QuestionCard
import com.example.ui.theme.AlgebrainPurpleContainer
import com.example.ui.theme.AlgebrainPurplePrimary
import com.example.ui.theme.StatusAiGenerated
import com.example.ui.theme.StatusTeacherApproved
import kotlinx.coroutines.launch

enum class BankFilter(val label: String) {
    ALL("All Questions"),
    GRADE_10("Grade 10"),
    GRADE_11("Grade 11"),
    GRADE_12("Grade 12"),
    TEACHER_APPROVED("Approved Only"),
    AI_DRAFT("AI Drafts Only")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionBankScreen(
    repository: QuestionRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allQuestions by repository.allQuestions.collectAsStateWithLifecycle(initialValue = emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(BankFilter.ALL) }
    var editingQuestion by remember { mutableStateOf<CapsQuestion?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }

    val filteredQuestions = remember(allQuestions, searchQuery, selectedFilter) {
        allQuestions.filter { q ->
            val matchesSearch = searchQuery.isBlank() ||
                q.questionStem.contains(searchQuery, ignoreCase = true) ||
                q.topicName.contains(searchQuery, ignoreCase = true) ||
                q.subtopicName.contains(searchQuery, ignoreCase = true) ||
                q.questionNumber.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (selectedFilter) {
                BankFilter.ALL -> true
                BankFilter.GRADE_10 -> q.grade == Grade.GRADE_10
                BankFilter.GRADE_11 -> q.grade == Grade.GRADE_11
                BankFilter.GRADE_12 -> q.grade == Grade.GRADE_12
                BankFilter.TEACHER_APPROVED -> q.approvalStatus == ApprovalStatus.TEACHER_APPROVED
                BankFilter.AI_DRAFT -> q.approvalStatus == ApprovalStatus.AI_GENERATED
            }

            matchesSearch && matchesFilter
        }
    }

    val approvedCount = allQuestions.count { it.approvalStatus == ApprovalStatus.TEACHER_APPROVED }
    val draftCount = allQuestions.count { it.approvalStatus == ApprovalStatus.AI_GENERATED }
    val totalMarks = filteredQuestions.sumOf { it.totalMarks }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Summary Dashboard Card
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
                                text = "CAPS Question Bank",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AlgebrainPurplePrimary
                                )
                            )
                            Text(
                                text = "${allQuestions.size} Questions in Curriculum Bank",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Button(
                            onClick = { showExportDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AlgebrainPurplePrimary)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export Test", fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stats row: Approved vs Drafts
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = StatusTeacherApproved,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("$approvedCount Approved", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StatusTeacherApproved)
                                    Text("Teacher Verified", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Assignment,
                                    contentDescription = null,
                                    tint = StatusAiGenerated,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("$draftCount Drafts", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StatusAiGenerated)
                                    Text("Pending Review", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search & Filter Section
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by topic, keyword, or question number...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BankFilter.values().forEach { filter ->
                    val isSelected = filter == selectedFilter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlgebrainPurplePrimary,
                            selectedLabelColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        }

        // Questions List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SHOWING ${filteredQuestions.size} OF ${allQuestions.size} QUESTIONS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AlgebrainPurplePrimary,
                        letterSpacing = 0.5.sp
                    )
                )
                Text(
                    text = "Total Marks: $totalMarks",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Questions List
        if (filteredQuestions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No questions match your filter.",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Generate questions in the Studio tab or clear your search filter.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredQuestions) { question ->
                QuestionCard(
                    question = question,
                    onEditClick = { editingQuestion = question },
                    onToggleApproval = {
                        val newStatus = if (question.approvalStatus == ApprovalStatus.TEACHER_APPROVED)
                            ApprovalStatus.AI_GENERATED else ApprovalStatus.TEACHER_APPROVED
                        scope.launch {
                            repository.updateApproval(question.id, newStatus, "Approved in Question Bank")
                        }
                    },
                    onDeleteClick = {
                        scope.launch {
                            repository.deleteQuestion(question.id)
                            Toast.makeText(context, "Deleted question ${question.questionNumber}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onShareClick = {
                        val sendIntent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(
                                android.content.Intent.EXTRA_TEXT,
                                "${question.questionNumber} [${question.totalMarks} Marks]\n${question.grade.displayName} - ${question.topicName}\n\n${question.questionStem}\n\n" +
                                question.subQuestions.joinToString("\n") { "${it.subNumber} ${it.questionText} [${it.marks}]" } +
                                "\n\nMEMORANDUM:\n${question.markingMemorandum}"
                            )
                            type = "text/plain"
                        }
                        context.startActivity(android.content.Intent.createChooser(sendIntent, "Share Question"))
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
                }
                editingQuestion = null
                Toast.makeText(context, "Updated ${updated.questionNumber}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Export Assessment Paper Dialog
    if (showExportDialog) {
        ExportAssessmentDialog(
            questions = filteredQuestions,
            onDismiss = { showExportDialog = false }
        )
    }
}

@Composable
private fun ExportAssessmentDialog(
    questions: List<CapsQuestion>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var includeMemo by remember { mutableStateOf(true) }
    val totalMarks = questions.sumOf { it.totalMarks }

    val formattedPaper = remember(questions, includeMemo) {
        buildString {
            append("====================================================\n")
            append("              ALGEBRAIN QUESTION STUDIO             \n")
            append("   SOUTH AFRICAN CAPS MATHEMATICS EXAMINATION PAPER \n")
            append("====================================================\n")
            append("GRADE: ${questions.firstOrNull()?.grade?.displayName ?: "10-12"}\n")
            append("TOTAL MARKS: $totalMarks MARKS\n")
            append("TIME: ${maxOf(30, totalMarks * 2)} MINUTES\n")
            append("INSTRUCTIONS AND INFORMATION:\n")
            append("1. Answer ALL the questions.\n")
            append("2. Clearly show ALL calculations, diagrams, and graphs.\n")
            append("3. Answers only will NOT necessarily be awarded full marks.\n")
            append("4. Round off answers to TWO decimal places, where necessary.\n")
            append("----------------------------------------------------\n\n")

            questions.forEach { q ->
                append("${q.questionNumber} [${q.totalMarks} MARKS]\n")
                if (q.questionStem.isNotBlank()) {
                    append("${q.questionStem}\n")
                }
                q.subQuestions.forEach { sub ->
                    append("${sub.subNumber} ${sub.questionText} [${sub.marks}]\n")
                }
                append("\n")
            }

            if (includeMemo) {
                append("\n====================================================\n")
                append("          MARKING MEMORANDUM & GUIDELINES           \n")
                append("====================================================\n\n")
                questions.forEach { q ->
                    append("${q.questionNumber} MEMORANDUM:\n")
                    append("${q.markingMemorandum}\n\n")
                    append("WORKED SOLUTION:\n")
                    append("${q.workedSolution}\n")
                    append("----------------------------------------------------\n\n")
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Export Assessment Paper",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = AlgebrainPurplePrimary
                    )
                )
                Text(
                    text = "${questions.size} Questions • $totalMarks Marks Total",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Toggle include memo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Include Marking Memorandum", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    androidx.compose.material3.Switch(
                        checked = includeMemo,
                        onCheckedChange = { includeMemo = it },
                        colors = androidx.compose.material3.SwitchDefaults.colors(checkedThumbColor = AlgebrainPurplePrimary)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Preview text box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = formattedPaper,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action buttons: Copy, Share, Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Algebrain CAPS Assessment", formattedPaper)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Copied assessment paper & memo to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            val sendIntent = android.content.Intent().apply {
                                action = android.content.Intent.ACTION_SEND
                                putExtra(android.content.Intent.EXTRA_TEXT, formattedPaper)
                                type = "text/plain"
                            }
                            context.startActivity(android.content.Intent.createChooser(sendIntent, "Share Assessment Paper"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlgebrainPurplePrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close")
                }
            }
        }
    }
}
