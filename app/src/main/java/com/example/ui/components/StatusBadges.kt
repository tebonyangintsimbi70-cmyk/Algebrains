package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.caps.ApprovalStatus
import com.example.data.caps.Difficulty
import com.example.ui.theme.DifficultyDifficult
import com.example.ui.theme.DifficultyEasy
import com.example.ui.theme.DifficultyMedium
import com.example.ui.theme.StatusAiGenerated
import com.example.ui.theme.StatusAiGeneratedContainer
import com.example.ui.theme.StatusOnAiGenerated
import com.example.ui.theme.StatusOnTeacherApproved
import com.example.ui.theme.StatusTeacherApproved
import com.example.ui.theme.StatusTeacherApprovedContainer

@Composable
fun ApprovalStatusBadge(
    status: ApprovalStatus,
    modifier: Modifier = Modifier
) {
    val isApproved = status == ApprovalStatus.TEACHER_APPROVED
    val backgroundColor = if (isApproved) StatusTeacherApprovedContainer else StatusAiGeneratedContainer
    val contentColor = if (isApproved) StatusOnTeacherApproved else StatusOnAiGenerated
    val borderColor = if (isApproved) StatusTeacherApproved else StatusAiGenerated
    val label = if (isApproved) "TEACHER APPROVED" else "AI GENERATED DRAFT"

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (isApproved) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = contentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun DifficultyBadge(
    difficulty: Difficulty,
    modifier: Modifier = Modifier
) {
    val (color, label) = when (difficulty) {
        Difficulty.EASY -> Pair(DifficultyEasy, "Easy")
        Difficulty.MEDIUM -> Pair(DifficultyMedium, "Medium")
        Difficulty.DIFFICULT -> Pair(DifficultyDifficult, "Difficult")
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.4f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun MarkBadge(
    marks: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "[$marks Marks]",
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
