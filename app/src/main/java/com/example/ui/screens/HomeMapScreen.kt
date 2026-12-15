package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LevelProgress
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.game.ClassroomLevel
import com.example.game.ClassroomLevelsCatalog
import com.example.game.DifficultyTier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeMapScreen(
    teacherName: String,
    profileState: UiState<PlayerProfile?>,
    levelsState: UiState<List<LevelProgress>>,
    onStartLevel: (Int) -> Unit,
    onSignOut: () -> Unit,
) {
    var showGuideDialog by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val completedLevels = (levelsState as? UiState.Success)?.data.orEmpty()
    val levelMap = remember(completedLevels) {
        completedLevels.associateBy { it.levelNumber.toInt() }
    }
    val unlockedLevel = (profile?.unlockedLevel?.toInt() ?: 1).coerceIn(1, 20)
    val totalStars = profile?.totalStars?.toInt() ?: completedLevels.sumOf { it.stars.toInt() }
    val totalScore = profile?.totalScore?.toInt() ?: completedLevels.sumOf { it.bestScore.toInt() }
    val levelsCompletedCount = profile?.levelsCompleted?.toInt() ?: completedLevels.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_teacher_badge),
                            contentDescription = "شارة الأستاذ",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.tertiary, CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                        Column {
                            Text(
                                text = "كاشف المشاغب",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "أ. $teacherName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showGuideDialog = true },
                        modifier = Modifier.testTag("how_to_play_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "طريقة اللعب",
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "تسجيل الخروج",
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (profileState is UiState.Error || levelsState is UiState.Error) {
                    val errMsg = (profileState as? UiState.Error)?.message
                        ?: (levelsState as? UiState.Error)?.message
                        ?: "حدث خطأ في الاتصال بقاعدة البيانات"
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = errMsg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }
                }

                // Hero Card
                item {
                    val nextLevel = ClassroomLevelsCatalog.getLevel(unlockedLevel)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_classroom_hero),
                                    contentDescription = "خلفية الصف المدرسي",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                                                )
                                            )
                                        )
                                )
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.tertiary,
                                ) {
                                    Text(
                                        text = "المستوى: ${nextLevel.difficultyTier.arabicLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onTertiary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                ) {
                                    Text(
                                        text = if (levelsCompletedCount >= 20) {
                                            "أتممت المراحل العشرين بنجاح!"
                                        } else {
                                            "المهمة الحالية: ${nextLevel.title}"
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                    Text(
                                        text = nextLevel.incidentDescription,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Stats row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    StatBadge(
                                        icon = Icons.Rounded.Star,
                                        label = "النجوم",
                                        value = "$totalStars / 60",
                                        modifier = Modifier.weight(1f),
                                    )
                                    StatBadge(
                                        icon = Icons.Rounded.EmojiEvents,
                                        label = "النقاط",
                                        value = totalScore.toString(),
                                        modifier = Modifier.weight(1f),
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { levelsCompletedCount / 20f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = MaterialTheme.colorScheme.tertiary,
                                    trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                                )

                                Button(
                                    onClick = { onStartLevel(unlockedLevel) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("play_next_level_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        contentColor = MaterialTheme.colorScheme.onTertiary,
                                    ),
                                ) {
                                    if (profileState is UiState.Loading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onTertiary,
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = if (levelsCompletedCount >= 20) {
                                            "إعادة المرحلة ٢٠"
                                        } else {
                                            "ابدأ المرحلة $unlockedLevel"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }
                    }
                }

                // 20 Levels grouped by 5 Difficulty Chapters
                val tiers = listOf(
                    DifficultyTier.BEGINNER to "الفصل الأول: بداية الأستاذ (٤ - ٦ طلاب)",
                    DifficultyTier.INTERMEDIATE to "الفصل الثاني: همسات الفوضى (٦ - ٨ طلاب)",
                    DifficultyTier.ADVANCED to "الفصل الثالث: شهود وألغاز (٩ طلاب)",
                    DifficultyTier.EXPERT to "الفصل الرابع: تضليل ذكي (١٢ طالباً)",
                    DifficultyTier.LEGENDARY to "الفصل الخامس: التحدي الأسطوري (١٢ - ١٥ طالباً)",
                )

                tiers.forEach { (tier, chapterTitle) ->
                    val tierLevels = ClassroomLevelsCatalog.allLevels.filter { it.difficultyTier == tier }
                    item(key = "header_${tier.name}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = chapterTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = tier.arabicLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    item(key = "grid_${tier.name}") {
                        LevelChapterGrid(
                            levels = tierLevels,
                            unlockedLevel = unlockedLevel,
                            progressByNumber = levelMap,
                            onSelectLevel = onStartLevel,
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = {
                Text(
                    text = "كيف تلعب كاشف المشاغب؟",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("١. اقرأ وصف الحادثة والأدلة المكتوبة على السبورة الخضراء بدقة.", style = MaterialTheme.typography.bodyMedium)
                    Text("٢. انتبه لاتجاهات الصف: النافذة على اليمين، الباب على اليسار، والصفوف من الأمامي إلى الخلفي.", style = MaterialTheme.typography.bodyMedium)
                    Text("٣. اضغط على أي مقعد لتفتيش طاولة الطالب وسماع إفادته وشهادته عن جيرانه.", style = MaterialTheme.typography.bodyMedium)
                    Text("٤. استخدم زر (استبعاد بريء) لتمييز الأبرياء، وعند التأكد اضغط (اتهام المشاغب)!", style = MaterialTheme.typography.bodyMedium)
                    Text("٥. كلما تقدمت نحو المرحلة ٢٠ يزداد عدد الطلاب وتقل المحاولات ويزداد التمويه!", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = { showGuideDialog = false }) {
                    Text("فهمت، لنبدأ!")
                }
            },
        )
    }
}

@Composable
private fun StatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(20.dp),
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun LevelChapterGrid(
    levels: List<ClassroomLevel>,
    unlockedLevel: Int,
    progressByNumber: Map<Int, LevelProgress>,
    onSelectLevel: (Int) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 520.dp) 4 else 2
        val rows = levels.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowLevels ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowLevels.forEach { level ->
                        val progress = progressByNumber[level.levelNumber]
                        val isUnlocked = level.levelNumber <= unlockedLevel
                        val isCurrent = level.levelNumber == unlockedLevel
                        LevelCard(
                            level = level,
                            progress = progress,
                            isUnlocked = isUnlocked,
                            isCurrent = isCurrent,
                            onClick = { if (isUnlocked) onSelectLevel(level.levelNumber) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(columns - rowLevels.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelCard(
    level: ClassroomLevel,
    progress: LevelProgress?,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stars = progress?.stars?.toInt() ?: 0
    val borderStroke = when {
        isCurrent -> BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary)
        progress != null -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }

    Card(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .alpha(if (isUnlocked) 1f else 0.58f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("level_card_${level.levelNumber}"),
        shape = RoundedCornerShape(18.dp),
        border = borderStroke,
        colors = CardDefaults.cardColors(
            containerColor = when {
                isCurrent -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                progress != null -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.40f)
                else -> MaterialTheme.colorScheme.surface
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = level.levelNumber.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isUnlocked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "مقفل",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                } else if (progress != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                } else {
                    Text(
                        text = "جديد",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            Text(
                text = level.title.substringAfter(": "),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${level.students.size} طلاب • ${level.timeLimitSeconds} ث",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
