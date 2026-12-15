package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.AccessoryType
import com.example.game.StudentMood
import com.example.game.StudentProfile

@Composable
fun StudentAvatar(
    student: StudentProfile,
    size: Dp = 64.dp,
    isCleared: Boolean = false,
    isWrongAccused: Boolean = false,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "student_motion_${student.id}")
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (student.mood) {
                    StudentMood.FIDGETING, StudentMood.NERVOUS -> 420
                    StudentMood.WHISPERING, StudentMood.SMIRKING -> 750
                    else -> 1300
                },
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob",
    )

    val shirtColor = Color(student.shirtColorHex)
    val skinColor = when (student.hairStyle % 3) {
        0 -> Color(0xFFF3C6A5)
        1 -> Color(0xFFE5AE84)
        else -> Color(0xFFD5966C)
    }
    val hairColor = when (student.hairStyle % 4) {
        0 -> Color(0xFF231F20)
        1 -> Color(0xFF4A2C1D)
        2 -> Color(0xFF2B2118)
        else -> Color(0xFF6B3E26)
    }

    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val yShift = if (isCleared || isWrongAccused) 0f else bobOffset * (h / 64f)

        // Shoulders / Shirt
        drawRoundRect(
            color = shirtColor,
            topLeft = Offset(w * 0.20f, h * 0.62f + yShift * 0.4f),
            size = Size(w * 0.60f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
        )

        // Raising hand animation/pose
        if (student.mood == StudentMood.RAISING_HAND) {
            drawLine(
                color = skinColor,
                start = Offset(w * 0.78f, h * 0.68f),
                end = Offset(w * 0.86f, h * 0.30f + yShift),
                strokeWidth = w * 0.085f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = skinColor,
                radius = w * 0.055f,
                center = Offset(w * 0.86f, h * 0.28f + yShift),
            )
        }

        // Bowtie
        if (student.accessory == AccessoryType.BOWTIE) {
            val bowColor = Color(0xFFD64045)
            val bowY = h * 0.64f + yShift * 0.4f
            val path = Path().apply {
                moveTo(cx, bowY)
                lineTo(cx - w * 0.10f, bowY - h * 0.05f)
                lineTo(cx - w * 0.10f, bowY + h * 0.05f)
                close()
                moveTo(cx, bowY)
                lineTo(cx + w * 0.10f, bowY - h * 0.05f)
                lineTo(cx + w * 0.10f, bowY + h * 0.05f)
                close()
            }
            drawPath(path = path, color = bowColor)
            drawCircle(color = Color(0xFF9B2226), radius = w * 0.025f, center = Offset(cx, bowY))
        }

        // Head
        val headCenter = Offset(cx, h * 0.38f + yShift)
        val headRadius = w * 0.23f
        drawCircle(
            color = skinColor,
            radius = headRadius,
            center = headCenter,
        )

        // Hair styles
        when (student.hairStyle % 5) {
            0 -> { // Neat parted hair
                drawArc(
                    color = hairColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headRadius * 1.04f, headCenter.y - headRadius * 1.08f),
                    size = Size(headRadius * 2.08f, headRadius * 1.35f),
                )
            }
            1 -> { // Spiky hair
                val spikePath = Path().apply {
                    moveTo(headCenter.x - headRadius, headCenter.y - headRadius * 0.2f)
                    lineTo(headCenter.x - headRadius * 0.7f, headCenter.y - headRadius * 1.15f)
                    lineTo(headCenter.x - headRadius * 0.2f, headCenter.y - headRadius * 0.85f)
                    lineTo(headCenter.x + headRadius * 0.1f, headCenter.y - headRadius * 1.22f)
                    lineTo(headCenter.x + headRadius * 0.55f, headCenter.y - headRadius * 0.85f)
                    lineTo(headCenter.x + headRadius * 0.9f, headCenter.y - headRadius * 1.1f)
                    lineTo(headCenter.x + headRadius, headCenter.y - headRadius * 0.2f)
                    close()
                }
                drawPath(spikePath, color = hairColor)
            }
            2 -> { // Long side hair
                drawCircle(
                    color = hairColor,
                    radius = headRadius * 1.1f,
                    center = Offset(headCenter.x, headCenter.y - headRadius * 0.15f),
                )
                drawRoundRect(
                    color = hairColor,
                    topLeft = Offset(headCenter.x - headRadius * 1.08f, headCenter.y - headRadius * 0.2f),
                    size = Size(headRadius * 0.45f, headRadius * 1.6f),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawRoundRect(
                    color = hairColor,
                    topLeft = Offset(headCenter.x + headRadius * 0.63f, headCenter.y - headRadius * 0.2f),
                    size = Size(headRadius * 0.45f, headRadius * 1.6f),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawCircle(color = skinColor, radius = headRadius * 0.94f, center = headCenter)
                drawArc(
                    color = hairColor,
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headRadius, headCenter.y - headRadius * 1.05f),
                    size = Size(headRadius * 2f, headRadius * 1.1f),
                )
            }
            3 -> { // Ponytail / curly top
                drawCircle(
                    color = hairColor,
                    radius = headRadius * 0.48f,
                    center = Offset(headCenter.x + headRadius * 0.95f, headCenter.y - headRadius * 0.75f),
                )
                drawArc(
                    color = hairColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headRadius * 1.04f, headCenter.y - headRadius * 1.05f),
                    size = Size(headRadius * 2.08f, headRadius * 1.25f),
                )
            }
            else -> { // Curly afro/tuft
                for (dx in listOf(-0.6f, 0f, 0.6f)) {
                    drawCircle(
                        color = hairColor,
                        radius = headRadius * 0.55f,
                        center = Offset(headCenter.x + headRadius * dx, headCenter.y - headRadius * 0.85f),
                    )
                }
            }
        }

        // Accessories on head/face
        when (student.accessory) {
            AccessoryType.CAP_BACKWARDS -> {
                drawArc(
                    color = Color(0xFFD64045),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headRadius * 1.05f, headCenter.y - headRadius * 1.18f),
                    size = Size(headRadius * 2.1f, headRadius * 1.15f),
                )
                drawRoundRect(
                    color = Color(0xFF9B2226),
                    topLeft = Offset(headCenter.x + headRadius * 0.4f, headCenter.y - headRadius * 0.72f),
                    size = Size(headRadius * 0.95f, headRadius * 0.28f),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
            AccessoryType.HEADBAND -> {
                drawLine(
                    color = Color(0xFFE9A825),
                    start = Offset(headCenter.x - headRadius * 0.92f, headCenter.y - headRadius * 0.45f),
                    end = Offset(headCenter.x + headRadius * 0.92f, headCenter.y - headRadius * 0.45f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round,
                )
            }
            AccessoryType.BANDAGE -> {
                drawRoundRect(
                    color = Color(0xFFFFF8EC),
                    topLeft = Offset(headCenter.x + headRadius * 0.25f, headCenter.y + headRadius * 0.05f),
                    size = Size(headRadius * 0.52f, headRadius * 0.24f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
            else -> Unit
        }

        // Eyes based on mood
        val eyeY = headCenter.y - headRadius * 0.05f
        val leftEyeX = headCenter.x - headRadius * 0.36f
        val rightEyeX = headCenter.x + headRadius * 0.36f
        if (student.mood == StudentMood.SLEEPY) {
            drawLine(
                color = Color(0xFF1E2923),
                start = Offset(leftEyeX - headRadius * 0.16f, eyeY),
                end = Offset(leftEyeX + headRadius * 0.16f, eyeY),
                strokeWidth = w * 0.03f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFF1E2923),
                start = Offset(rightEyeX - headRadius * 0.16f, eyeY),
                end = Offset(rightEyeX + headRadius * 0.16f, eyeY),
                strokeWidth = w * 0.03f,
                cap = StrokeCap.Round,
            )
        } else {
            val pupilShift = if (student.mood == StudentMood.WHISPERING || student.mood == StudentMood.SMIRKING) {
                headRadius * 0.06f
            } else 0f
            drawCircle(color = Color.White, radius = headRadius * 0.16f, center = Offset(leftEyeX, eyeY))
            drawCircle(color = Color.White, radius = headRadius * 0.16f, center = Offset(rightEyeX, eyeY))
            drawCircle(color = Color(0xFF1E2923), radius = headRadius * 0.09f, center = Offset(leftEyeX + pupilShift, eyeY))
            drawCircle(color = Color(0xFF1E2923), radius = headRadius * 0.09f, center = Offset(rightEyeX + pupilShift, eyeY))
        }

        // Glasses overlay
        if (student.accessory == AccessoryType.GLASSES) {
            val frameColor = Color(0xFF1B2620)
            drawCircle(
                color = frameColor,
                radius = headRadius * 0.26f,
                center = Offset(leftEyeX, eyeY),
                style = Stroke(width = w * 0.028f),
            )
            drawCircle(
                color = frameColor,
                radius = headRadius * 0.26f,
                center = Offset(rightEyeX, eyeY),
                style = Stroke(width = w * 0.028f),
            )
            drawLine(
                color = frameColor,
                start = Offset(leftEyeX + headRadius * 0.26f, eyeY),
                end = Offset(rightEyeX - headRadius * 0.26f, eyeY),
                strokeWidth = w * 0.026f,
            )
        }

        // Mouth expression
        val mouthY = headCenter.y + headRadius * 0.40f
        when (student.mood) {
            StudentMood.SMIRKING -> {
                drawArc(
                    color = Color(0xFF5A2A27),
                    startAngle = 10f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(headCenter.x - headRadius * 0.15f, mouthY - headRadius * 0.15f),
                    size = Size(headRadius * 0.55f, headRadius * 0.28f),
                    style = Stroke(width = w * 0.028f, cap = StrokeCap.Round),
                )
            }
            StudentMood.NERVOUS -> {
                drawLine(
                    color = Color(0xFF5A2A27),
                    start = Offset(headCenter.x - headRadius * 0.25f, mouthY),
                    end = Offset(headCenter.x + headRadius * 0.25f, mouthY - headRadius * 0.05f),
                    strokeWidth = w * 0.028f,
                    cap = StrokeCap.Round,
                )
                // Nervous sweat drop
                drawCircle(
                    color = Color(0xFF4EA8DE),
                    radius = headRadius * 0.12f,
                    center = Offset(headCenter.x + headRadius * 0.85f, headCenter.y - headRadius * 0.35f),
                )
            }
            else -> {
                drawArc(
                    color = Color(0xFF5A2A27),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(headCenter.x - headRadius * 0.26f, mouthY - headRadius * 0.14f),
                    size = Size(headRadius * 0.52f, headRadius * 0.26f),
                    style = Stroke(width = w * 0.026f, cap = StrokeCap.Round),
                )
            }
        }

        // Wooden School Desk at the bottom
        drawRoundRect(
            color = Color(0xFFB56B38),
            topLeft = Offset(w * 0.08f, h * 0.77f),
            size = Size(w * 0.84f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
        drawRoundRect(
            color = Color(0xFF8C4E22),
            topLeft = Offset(w * 0.10f, h * 0.88f),
            size = Size(w * 0.80f, h * 0.07f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )
    }
}
