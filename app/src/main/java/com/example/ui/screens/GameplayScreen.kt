package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.ClassroomLevelsCatalog
import com.example.game.StudentProfile
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.ClearedGreen
import com.example.ui.theme.ClearedGreenContainer
import com.example.viewmodel.GameOutcome
import com.example.viewmodel.GameplayUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameplayScreen(
    state: GameplayUiState,
    onSelectStudent: (String) -> Unit,
    onDismissStudentSheet: () -> Unit,
    onToggleClearStudent: (String) -> Unit,
    onAccuseStudent: (String) -> Unit,
    onUseHint: () -> Unit,
    onRestartLevel: () -> Unit,
    onNextLevel: (Int) -> Unit,
    onExitLevel: () -> Unit,
) {
    BackHandler {
        onExitLevel()
    }

    val level = state.level
    val isUrgentTime = state.timeLeftSeconds <= 10

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onExitLevel,
                        modifier = Modifier.testTag("back_to_map_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "العودة للخريطة",
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = level.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "الصعوبة: ${level.difficultyTier.arabicLabel} • ${level.students.size} طلاب",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = onUseHint,
                        enabled = !state.hintUsed && state.outcome == null,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("hint_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = "استخدام تلميح",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (state.hintUsed) "مُستخدم" else "تلميح",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // HUD Row: Timer & Hearts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isUrgentTime) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "الوقت المتبقي",
                                tint = if (isUrgentTime) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "${state.timeLeftSeconds} ثانية",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isUrgentTime) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "الفرص:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            for (i in 1..level.maxMistakes) {
                                Icon(
                                    imageVector = if (i <= state.heartsRemaining) {
                                        Icons.Rounded.Favorite
                                    } else {
                                        Icons.Rounded.FavoriteBorder
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // Chalkboard Clues Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 4.dp,
                            color = MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(20.dp),
                        ),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1B4332),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = level.incidentDescription,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFFFFF0C2),
                        )
                        level.clues.forEachIndexed { idx, clue ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = "${idx + 1}.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFF4C150),
                                )
                                Text(
                                    text = clue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFF7FBF8),
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = state.feedbackBanner != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = state.feedbackBanner ?: "",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Classroom Orientation Strip: Window (Right/Start in RTL) & Door (Left/End in RTL)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Window,
                            contentDescription = "جهة النافذة",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "النافذة",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Text(
                        text = "اضغط على أي مقعد للتفتيش",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "الباب",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Icon(
                            imageVector = Icons.Rounded.DoorFront,
                            contentDescription = "جهة الباب",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                // Classroom Rows Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (r in 0 until level.rows) {
                        val rowTitle = when {
                            level.rows == 2 && r == 0 -> "الصف الأمامي"
                            level.rows == 2 && r == 1 -> "الصف الخلفي"
                            level.rows == 3 && r == 0 -> "الصف الأمامي"
                            level.rows == 3 && r == 1 -> "الصف الأوسط"
                            else -> "الصف الخلفي"
                        }
                        Text(
                            text = rowTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (c in 0 until level.cols) {
                                val student = level.students.firstOrNull { it.row == r && it.col == c }
                                if (student != null) {
                                    StudentDeskCard(
                                        student = student,
                                        isInspected = student.id in state.inspectedStudentIds,
                                        isCleared = student.id in state.clearedStudentIds,
                                        isWrongAccused = student.id in state.wrongAccusedIds,
                                        isCompact = level.cols >= 5,
                                        onClick = { onSelectStudent(student.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Student Inspection ModalBottomSheet
    val selectedStudent = state.selectedStudent
    if (selectedStudent != null && state.outcome == null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isCleared = selectedStudent.id in state.clearedStudentIds
        ModalBottomSheet(
            onDismissRequest = onDismissStudentSheet,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.padding(2.dp),
                    ) {
                        StudentAvatar(
                            student = selectedStudent,
                            size = 82.dp,
                            modifier = Modifier,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = selectedStudent.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = ClassroomLevelsCatalog.seatDescription(
                                row = selectedStudent.row,
                                col = selectedStudent.col,
                                totalRows = level.rows,
                                totalCols = level.cols,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                        ) {
                            Text(
                                text = "السلوك: ${selectedStudent.mood.arabicLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                // Desk inspection card
                InspectionInfoBox(
                    icon = Icons.Rounded.Search,
                    title = "تفتيش المقعد (${selectedStudent.deskItem.arabicName})",
                    body = selectedStudent.deskEvidence,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                )

                // Student Alibi card
                InspectionInfoBox(
                    icon = Icons.Rounded.RecordVoiceOver,
                    title = "إفادة الطالب",
                    body = "«${selectedStudent.alibi}»",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                )

                // Witness hint if present
                if (selectedStudent.witnessHint != null) {
                    InspectionInfoBox(
                        icon = Icons.Rounded.Visibility,
                        title = "ملاحظة شاهد عن الجيران",
                        body = selectedStudent.witnessHint,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { onToggleClearStudent(selectedStudent.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("toggle_clear_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCleared) "إلغاء الاستبعاد" else "استبعاد (بريء)",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Button(
                        onClick = { onAccuseStudent(selectedStudent.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("accuse_student_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gavel,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "اتهام المشاغب!",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Outcome Dialog (Won / Time Up / Out of Hearts)
    val outcome = state.outcome
    if (outcome != null) {
        val culprit = state.culprit
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    text = when (outcome) {
                        GameOutcome.WON -> if (level.levelNumber == 20) {
                            "تهانينا! أتممت المراحل العشرين!"
                        } else {
                            "أحسنت أيها الأستاذ!"
                        }
                        GameOutcome.TIME_UP -> "انتهى وقت الحصة!"
                        GameOutcome.OUT_OF_HEARTS -> "نفدت محاولات التفتيش!"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (outcome == GameOutcome.WON) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (outcome == GameOutcome.WON) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            for (i in 1..3) {
                                Icon(
                                    imageVector = if (i <= state.earnedStars) {
                                        Icons.Rounded.Star
                                    } else {
                                        Icons.Rounded.StarBorder
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                        }
                        Text(
                            text = "النقاط المكتسبة: ${state.earnedScore}",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "المشاغب الحقيقي: ${culprit.name}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = culprit.guiltExplanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (state.isSavingResult) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text("جاري حفظ النتيجة...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (state.saveErrorMessage != null) {
                        Text(
                            text = state.saveErrorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                if (outcome == GameOutcome.WON && level.levelNumber < 20) {
                    Button(
                        onClick = { onNextLevel(level.levelNumber + 1) },
                        modifier = Modifier.testTag("next_level_button"),
                    ) {
                        Text("المرحلة ${level.levelNumber + 1}")
                    }
                } else {
                    Button(
                        onClick = onRestartLevel,
                        modifier = Modifier.testTag("retry_level_button"),
                    ) {
                        Text(if (outcome == GameOutcome.WON) "إعادة اللعب" else "إعادة المحاولة")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onExitLevel,
                    modifier = Modifier.testTag("exit_to_map_button"),
                ) {
                    Text("خريطة المراحل")
                }
            },
        )
    }
}

@Composable
private fun StudentAvatar(
    student: StudentProfile,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        com.example.ui.components.StudentAvatar(
            student = student,
            size = size,
        )
    }
}

@Composable
private fun StudentDeskCard(
    student: StudentProfile,
    isInspected: Boolean,
    isCleared: Boolean,
    isWrongAccused: Boolean,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val border = when {
        isWrongAccused -> BorderStroke(2.dp, MaterialTheme.colorScheme.error)
        isCleared -> BorderStroke(2.dp, ClearedGreen)
        isInspected -> BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }

    val containerColor = when {
        isWrongAccused -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
        isCleared -> ClearedGreenContainer.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .alpha(if (isWrongAccused) 0.55f else if (isCleared) 0.78f else 1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !isWrongAccused, onClick = onClick)
            .testTag("student_desk_${student.id}"),
        shape = RoundedCornerShape(16.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCleared || isWrongAccused) 0.dp else 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isCompact) 4.dp else 8.dp, vertical = 8.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                com.example.ui.components.StudentAvatar(
                    student = student,
                    size = if (isCompact) 48.dp else 58.dp,
                    isCleared = isCleared,
                    isWrongAccused = isWrongAccused,
                )
                Text(
                    text = student.name,
                    style = if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!isCompact) {
                    Text(
                        text = student.mood.arabicLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (isCleared) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "مستبعد بريء",
                    tint = ClearedGreen,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp),
                )
            } else if (isWrongAccused) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "اتهام خاطئ",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp),
                )
            } else if (isInspected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiary),
                )
            }
        }
    }
}

@Composable
private fun InspectionInfoBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    containerColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
