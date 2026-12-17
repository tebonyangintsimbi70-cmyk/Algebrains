package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.caps.ApprovalStatus
import com.example.data.caps.CapsQuestion
import com.example.ui.theme.AlgebrainPurplePrimary
import com.example.ui.theme.StatusTeacherApproved

@Composable
fun EditQuestionDialog(
    question: CapsQuestion,
    onDismiss: () -> Unit,
    onSave: (CapsQuestion) -> Unit
) {
    var questionNumber by remember { mutableStateOf(question.questionNumber) }
    var questionStem by remember { mutableStateOf(question.questionStem) }
    var totalMarks by remember { mutableStateOf(question.totalMarks.toString()) }
    var workedSolution by remember { mutableStateOf(question.workedSolution) }
    var markingMemorandum by remember { mutableStateOf(question.markingMemorandum) }
    var teacherNotes by remember { mutableStateOf(question.teacherNotes) }
    var markAsApproved by remember {
        mutableStateOf(question.approvalStatus == ApprovalStatus.TEACHER_APPROVED)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Edit Question & Marking Memo",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = AlgebrainPurplePrimary
                    )
                )
                Text(
                    text = "${question.grade.displayName} • ${question.topicName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = questionNumber,
                        onValueChange = { questionNumber = it },
                        label = { Text("Question Label") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = totalMarks,
                        onValueChange = { totalMarks = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Total Marks") },
                        modifier = Modifier.width(110.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = questionStem,
                    onValueChange = { questionStem = it },
                    label = { Text("Question Text / Stem") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = workedSolution,
                    onValueChange = { workedSolution = it },
                    label = { Text("Step-by-Step Worked Solution") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = markingMemorandum,
                    onValueChange = { markingMemorandum = it },
                    label = { Text("Marking Memorandum (Ticks ✓)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = teacherNotes,
                    onValueChange = { teacherNotes = it },
                    label = { Text("Teacher Notes / Review Remarks") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Teacher Approval Checkbox
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = markAsApproved,
                        onCheckedChange = { markAsApproved = it },
                        colors = CheckboxDefaults.colors(checkedColor = StatusTeacherApproved)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Mark as Teacher-Approved",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Confirms mathematical accuracy and CAPS alignment",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsedMarks = totalMarks.toIntOrNull() ?: question.totalMarks
                            val updated = question.copy(
                                questionNumber = questionNumber.trim(),
                                questionStem = questionStem.trim(),
                                totalMarks = parsedMarks,
                                workedSolution = workedSolution.trim(),
                                markingMemorandum = markingMemorandum.trim(),
                                teacherNotes = teacherNotes.trim(),
                                approvalStatus = if (markAsApproved) ApprovalStatus.TEACHER_APPROVED else ApprovalStatus.AI_GENERATED
                            )
                            onSave(updated)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlgebrainPurplePrimary)
                    ) {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}
