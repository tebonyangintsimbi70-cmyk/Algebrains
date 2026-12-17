package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.caps.Grade
import com.example.ui.theme.AlgebrainPurpleContainer
import com.example.ui.theme.AlgebrainPurplePrimary
import com.example.ui.theme.DifficultyEasy
import com.example.ui.theme.DifficultyMedium
import com.example.ui.theme.StatusTeacherApproved

data class SolverMove(
    val title: String,
    val resultingExpression: String,
    val explanation: String,
    val isCorrect: Boolean
)

data class SolverStep(
    val stepNumber: Int,
    val instruction: String,
    val options: List<SolverMove>
)

data class SolverProblem(
    val id: String,
    val title: String,
    val grade: Grade,
    val topic: String,
    val initialExpression: String,
    val steps: List<SolverStep>
)

object SolverProblemBank {
    val problems = listOf(
        SolverProblem(
            id = "prob_quad",
            title = "Solve Quadratic Equation",
            grade = Grade.GRADE_11,
            topic = "Equations & Inequalities",
            initialExpression = "2x² - 5x - 3 = 0",
            steps = listOf(
                SolverStep(
                    stepNumber = 1,
                    instruction = "Choose the correct factorisation move:",
                    options = listOf(
                        SolverMove(
                            title = "Move A: Factorise as (2x + 1)(x - 3) = 0",
                            resultingExpression = "(2x + 1)(x - 3) = 0",
                            explanation = "Correct! 2x·(-3) + 1·x = -6x + x = -5x, and 1·(-3) = -3.",
                            isCorrect = true
                        ),
                        SolverMove(
                            title = "Move B: Factorise as (2x - 1)(x + 3) = 0",
                            resultingExpression = "(2x - 1)(x + 3) = 0",
                            explanation = "Incorrect: Expanding gives 2x² + 5x - 3 (wrong middle sign).",
                            isCorrect = false
                        ),
                        SolverMove(
                            title = "Move C: Divide through by 2 first: x² - 2.5x - 1.5 = 0",
                            resultingExpression = "x² - 2.5x - 1.5 = 0",
                            explanation = "Valid but unnecessary; standard integer factorisation is faster in CAPS.",
                            isCorrect = false
                        )
                    )
                ),
                SolverStep(
                    stepNumber = 2,
                    instruction = "Apply Zero Product Principle to find roots:",
                    options = listOf(
                        SolverMove(
                            title = "Move A: Set 2x + 1 = 0 => x = -1/2 OR x - 3 = 0 => x = 3",
                            resultingExpression = "x = -1/2  or  x = 3",
                            explanation = "Spot on! Both roots satisfy the original equation [3 Marks].",
                            isCorrect = true
                        ),
                        SolverMove(
                            title = "Move B: Set 2x = 1 => x = 1/2 OR x = -3",
                            resultingExpression = "x = 1/2  or  x = -3",
                            explanation = "Sign error when transposing across the equal sign.",
                            isCorrect = false
                        )
                    )
                )
            )
        ),

        SolverProblem(
            id = "prob_calc",
            title = "First Principles Calculus",
            grade = Grade.GRADE_12,
            topic = "Differential Calculus",
            initialExpression = "f(x) = 2x² - 3x",
            steps = listOf(
                SolverStep(
                    stepNumber = 1,
                    instruction = "Determine f(x + h) by substituting (x + h):",
                    options = listOf(
                        SolverMove(
                            title = "Move A: Expand 2(x + h)² - 3(x + h) = 2x² + 4xh + 2h² - 3x - 3h",
                            resultingExpression = "f(x + h) = 2x² + 4xh + 2h² - 3x - 3h",
                            explanation = "Correct substitution and algebraic binomial expansion.",
                            isCorrect = true
                        ),
                        SolverMove(
                            title = "Move B: 2(x² + h²) - 3x - 3h = 2x² + 2h² - 3x - 3h",
                            resultingExpression = "f(x + h) = 2x² + 2h² - 3x - 3h",
                            explanation = "Common error: forgot middle cross-term 2xh in (x + h)².",
                            isCorrect = false
                        )
                    )
                ),
                SolverStep(
                    stepNumber = 2,
                    instruction = "Compute numerator f(x + h) - f(x):",
                    options = listOf(
                        SolverMove(
                            title = "Move A: Subtract (2x² - 3x) => 4xh + 2h² - 3h",
                            resultingExpression = "f(x + h) - f(x) = 4xh + 2h² - 3h",
                            explanation = "Correct! The 2x² and -3x terms cancel out cleanly.",
                            isCorrect = true
                        ),
                        SolverMove(
                            title = "Move B: 4xh + 2h² - 6x - 3h",
                            resultingExpression = "f(x + h) - f(x) = 4xh + 2h² - 6x - 3h",
                            explanation = "Sign error: -3x - (-3x) = 0, not -6x.",
                            isCorrect = false
                        )
                    )
                ),
                SolverStep(
                    stepNumber = 3,
                    instruction = "Factorise common h and take limit as h → 0:",
                    options = listOf(
                        SolverMove(
                            title = "Move A: lim(h→0) [h(4x + 2h - 3)] / h = 4x - 3",
                            resultingExpression = "f'(x) = 4x - 3",
                            explanation = "Excellent! Full 5/5 CAPS examination marks awarded.",
                            isCorrect = true
                        ),
                        SolverMove(
                            title = "Move B: Divide by h => 4x + 2h - 3h => 4x",
                            resultingExpression = "f'(x) = 4x",
                            explanation = "Incorrect: -3h / h = -3, not 0.",
                            isCorrect = false
                        )
                    )
                )
            )
        ),

        SolverProblem(
            id = "prob_ineq",
            title = "Quadratic Inequality",
            grade = Grade.GRADE_11,
            topic = "Equations & Inequalities",
            initialExpression = "x(x - 4) < 12",
            steps = listOf(
                SolverStep(
                    stepNumber = 1,
                    instruction = "Rewrite in standard form ax² + bx + c < 0:",
                    options = listOf(
                        SolverMove(
                            title = "Move A: Expand & transpose: x² - 4x - 12 < 0",
                            resultingExpression = "x² - 4x - 12 < 0",
                            explanation = "Standard form achieved.",
                            isCorrect = true
                        ),
                        SolverMove(
                            title = "Move B: Set x < 12 or x - 4 < 12",
                            resultingExpression = "x < 12  or  x < 16",
                            explanation = "Critical error: zero product property only applies when equal/compared to 0!",
                            isCorrect = false
                        )
                    )
                ),
                SolverStep(
                    stepNumber = 2,
                    instruction = "Factorise to find critical values (CV):",
                    options = listOf(
                        SolverMove(
                            title = "Move A: (x - 6)(x + 2) < 0 => Critical Values: x = -2 and x = 6",
                            resultingExpression = "CV: x = -2,  x = 6",
                            explanation = "Correct critical values identified.",
                            isCorrect = true
                        ),
                        SolverMove(
                            title = "Move B: (x - 4)(x + 3) < 0 => CV: x = -3 and x = 4",
                            resultingExpression = "CV: x = -3,  x = 4",
                            explanation = "Incorrect factors: -4·3 = -12, but -4+3 = -1 ≠ -4.",
                            isCorrect = false
                        )
                    )
                ),
                SolverStep(
                    stepNumber = 3,
                    instruction = "Determine inequality solution interval:",
                    options = listOf(
                        SolverMove(
                            title = "Move A: Parabola opens up, negative between roots: -2 < x < 6",
                            resultingExpression = "-2 < x < 6  (or x ∈ (-2; 6))",
                            explanation = "Correct! Parabola is below the x-axis strictly between -2 and 6 [4 Marks].",
                            isCorrect = true
                        ),
                        SolverMove(
                            title = "Move B: x < -2 or x > 6",
                            resultingExpression = "x < -2  or  x > 6",
                            explanation = "This would be the solution if the inequality was > 0, not < 0.",
                            isCorrect = false
                        )
                    )
                )
            )
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveMathSolverScreen(
    modifier: Modifier = Modifier
) {
    var selectedProblemIndex by remember { mutableIntStateOf(0) }
    val currentProblem = SolverProblemBank.problems[selectedProblemIndex]

    var currentStepIndex by remember { mutableIntStateOf(0) }
    var selectedMoveForStep by remember { mutableStateOf<SolverMove?>(null) }
    var completedMoves by remember { mutableStateOf<List<SolverMove>>(emptyList()) }
    var showHint by remember { mutableStateOf(false) }

    fun resetProblem(newIndex: Int) {
        selectedProblemIndex = newIndex
        currentStepIndex = 0
        selectedMoveForStep = null
        completedMoves = emptyList()
        showHint = false
    }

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
                                text = "Interactive Step Solver",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AlgebrainPurplePrimary
                                )
                            )
                            Text(
                                text = "Make step-by-step mathematical moves on CAPS problems",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = "Solver",
                            tint = AlgebrainPurplePrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        // Problem Picker Chips
        item {
            Text(
                text = "SELECT CAPS PROBLEM TO SOLVE:",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = AlgebrainPurplePrimary,
                    letterSpacing = 0.5.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SolverProblemBank.problems.forEachIndexed { index, problem ->
                    val isSelected = index == selectedProblemIndex
                    FilterChip(
                        selected = isSelected,
                        onClick = { resetProblem(index) },
                        label = { Text("${problem.grade.displayName}: ${problem.title}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlgebrainPurplePrimary,
                            selectedLabelColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        }

        // Active Problem Expression Board
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, AlgebrainPurplePrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = AlgebrainPurpleContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${currentProblem.grade.displayName} • ${currentProblem.topic}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlgebrainPurplePrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(onClick = { resetProblem(selectedProblemIndex) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Restart Problem", tint = AlgebrainPurplePrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "PROBLEM EQUATION:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentProblem.initialExpression,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AlgebrainPurplePrimary,
                            fontFamily = FontFamily.Monospace
                        )
                    )

                    // Completed Moves History
                    if (completedMoves.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "COMPLETED MOVES SO FAR:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusTeacherApproved,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        completedMoves.forEachIndexed { i, move ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = StatusTeacherApproved,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Step ${i + 1}: ${move.resultingExpression}",
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Step / Make Moves Section
        if (currentStepIndex < currentProblem.steps.size) {
            val step = currentProblem.steps[currentStepIndex]

            item {
                Text(
                    text = "STEP ${step.stepNumber} OF ${currentProblem.steps.size}: MAKE YOUR MOVE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AlgebrainPurplePrimary,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = step.instruction,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            // Move Options
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    step.options.forEach { move ->
                        val isSelected = selectedMoveForStep == move
                        val borderColor = when {
                            isSelected && move.isCorrect -> StatusTeacherApproved
                            isSelected && !move.isCorrect -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedMoveForStep = move },
                            color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = move.title,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Yields: ${move.resultingExpression}",
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = AlgebrainPurplePrimary
                                )
                            }
                        }
                    }
                }
            }

            // Feedback and Next Move Action
            selectedMoveForStep?.let { move ->
                item {
                    Surface(
                        color = if (move.isCorrect) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (move.isCorrect) Icons.Default.CheckCircle else Icons.Default.HelpOutline,
                                    contentDescription = null,
                                    tint = if (move.isCorrect) StatusTeacherApproved else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (move.isCorrect) "Move Validated! ✓" else "Not quite right!",
                                    fontWeight = FontWeight.Bold,
                                    color = if (move.isCorrect) StatusTeacherApproved else MaterialTheme.colorScheme.error,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = move.explanation,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (move.isCorrect) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        completedMoves = completedMoves + move
                                        currentStepIndex++
                                        selectedMoveForStep = null
                                        showHint = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusTeacherApproved),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Apply Move & Advance", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Problem Solved Celebration Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFD1FAE5))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Solved",
                            tint = StatusTeacherApproved,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Problem Solved Successfully!",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = StatusTeacherApproved
                            )
                        )
                        Text(
                            text = "All CAPS procedural criteria and notation verified.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                val nextIndex = (selectedProblemIndex + 1) % SolverProblemBank.problems.size
                                resetProblem(nextIndex)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AlgebrainPurplePrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Try Next CAPS Problem")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
