package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

enum class MascotExpression {
    HAPPY,
    CHEF,
    LOVE,
    WORRIED,
    SAD,
    SLEEPY
}

@Composable
fun CuteMascot(
    expression: MascotExpression,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val bodyColor = when (expression) {
            MascotExpression.HAPPY, MascotExpression.CHEF -> Color(0xFFF7FBF9)
            MascotExpression.LOVE -> Color(0xFFFFF7F8)
            MascotExpression.WORRIED -> Color(0xFFFEF7E0)
            MascotExpression.SAD -> Color(0xFFE6EEF2)
            MascotExpression.SLEEPY -> Color(0xFFF3F6F8)
        }

        val accentTrimColor = when (expression) {
            MascotExpression.HAPPY, MascotExpression.CHEF -> Color(0xFFCCFBF1)
            MascotExpression.LOVE -> Color(0xFFFFE4E8)
            MascotExpression.WORRIED -> Color(0xFFFDE68A)
            MascotExpression.SAD -> Color(0xFFCBD5E1)
            MascotExpression.SLEEPY -> Color(0xFFE0F2FE)
        }

        val strokeColor = Color(0xFF23383C)
        val strokeWidth = (w * 0.028f).coerceAtLeast(3.5f)

        // Soft ground oval shadow
        drawOval(
            color = Color(0x180F766E),
            topLeft = Offset(w * 0.22f, h * 0.87f),
            size = Size(w * 0.56f, h * 0.08f)
        )

        val bodyTop = if (expression == MascotExpression.CHEF) h * 0.25f else h * 0.20f
        val bodyBottom = h * 0.88f
        val bodyLeft = w * 0.19f
        val bodyRight = w * 0.81f
        val bodySize = Size(bodyRight - bodyLeft, bodyBottom - bodyTop)
        val cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)

        // Cute tiny feet
        drawRoundRect(
            color = Color(0xFF0F766E),
            topLeft = Offset(w * 0.28f, bodyBottom - h * 0.02f),
            size = Size(w * 0.11f, h * 0.055f),
            cornerRadius = CornerRadius(w * 0.04f)
        )
        drawRoundRect(
            color = Color(0xFF0F766E),
            topLeft = Offset(w * 0.61f, bodyBottom - h * 0.02f),
            size = Size(w * 0.11f, h * 0.055f),
            cornerRadius = CornerRadius(w * 0.04f)
        )

        // Main rounded retro fridge body
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(bodyLeft, bodyTop),
            size = bodySize,
            cornerRadius = cornerRadius
        )

        // Subtle top pastel highlight strip inside body
        drawRoundRect(
            color = accentTrimColor.copy(alpha = 0.65f),
            topLeft = Offset(bodyLeft + w * 0.03f, bodyTop + h * 0.025f),
            size = Size(bodySize.width - w * 0.06f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.08f)
        )

        // Body contour outline
        drawRoundRect(
            color = strokeColor,
            topLeft = Offset(bodyLeft, bodyTop),
            size = bodySize,
            cornerRadius = cornerRadius,
            style = Stroke(width = strokeWidth)
        )

        // Fridge compartment divider line
        val dividerY = bodyTop + bodySize.height * 0.58f
        drawLine(
            color = strokeColor,
            start = Offset(bodyLeft, dividerY),
            end = Offset(bodyRight, dividerY),
            strokeWidth = strokeWidth * 0.85f
        )

        // Mint-gold retro handles
        val handleColor = Color(0xFF14B8A6)
        drawRoundRect(
            color = handleColor,
            topLeft = Offset(w * 0.25f, dividerY - h * 0.12f),
            size = Size(w * 0.045f, h * 0.09f),
            cornerRadius = CornerRadius(w * 0.025f)
        )
        drawRoundRect(
            color = handleColor,
            topLeft = Offset(w * 0.25f, dividerY + h * 0.04f),
            size = Size(w * 0.045f, h * 0.09f),
            cornerRadius = CornerRadius(w * 0.025f)
        )

        // Cute refrigerator magnet (little carrot/leaf badge) on lower door
        drawCircle(
            color = Color(0xFFE07A5F),
            radius = w * 0.032f,
            center = Offset(w * 0.70f, dividerY + h * 0.10f)
        )
        drawCircle(
            color = Color(0xFF10B981),
            radius = w * 0.016f,
            center = Offset(w * 0.70f, dividerY + h * 0.068f)
        )

        val faceCenterY = bodyTop + bodySize.height * 0.28f

        // Warm rosy cheeks
        val cheekColor = if (expression == MascotExpression.SAD) {
            Color(0xFF94A3B8).copy(alpha = 0.35f)
        } else {
            Color(0xFFFDA4AF).copy(alpha = 0.65f)
        }
        drawOval(
            color = cheekColor,
            topLeft = Offset(w * 0.31f, faceCenterY + h * 0.02f),
            size = Size(w * 0.10f, h * 0.055f)
        )
        drawOval(
            color = cheekColor,
            topLeft = Offset(w * 0.59f, faceCenterY + h * 0.02f),
            size = Size(w * 0.10f, h * 0.055f)
        )

        // Eyes & Mouth by expression
        when (expression) {
            MascotExpression.HAPPY, MascotExpression.CHEF -> {
                val leftEye = Path().apply {
                    arcTo(
                        rect = Rect(w * 0.36f, faceCenterY - h * 0.04f, w * 0.44f, faceCenterY + h * 0.03f),
                        startAngleDegrees = 190f,
                        sweepAngleDegrees = 160f,
                        forceMoveTo = false
                    )
                }
                val rightEye = Path().apply {
                    arcTo(
                        rect = Rect(w * 0.56f, faceCenterY - h * 0.04f, w * 0.64f, faceCenterY + h * 0.03f),
                        startAngleDegrees = 190f,
                        sweepAngleDegrees = 160f,
                        forceMoveTo = false
                    )
                }
                drawPath(leftEye, strokeColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                drawPath(rightEye, strokeColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

                val smile = Path().apply {
                    moveTo(w * 0.455f, faceCenterY + h * 0.035f)
                    quadraticTo(w * 0.50f, faceCenterY + h * 0.095f, w * 0.545f, faceCenterY + h * 0.035f)
                }
                drawPath(smile, strokeColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
            }

            MascotExpression.LOVE -> {
                drawMiniHeart(Offset(w * 0.40f, faceCenterY - h * 0.01f), w * 0.042f, Color(0xFFE11D48))
                drawMiniHeart(Offset(w * 0.60f, faceCenterY - h * 0.01f), w * 0.042f, Color(0xFFE11D48))
                val smile = Path().apply {
                    moveTo(w * 0.45f, faceCenterY + h * 0.035f)
                    quadraticTo(w * 0.50f, faceCenterY + h * 0.10f, w * 0.55f, faceCenterY + h * 0.035f)
                }
                drawPath(smile, strokeColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                drawMiniHeart(Offset(w * 0.78f, bodyTop - h * 0.03f), w * 0.045f, Color(0xFFFB7185))
            }

            MascotExpression.WORRIED -> {
                drawCircle(strokeColor, radius = w * 0.026f, center = Offset(w * 0.40f, faceCenterY - h * 0.01f))
                drawCircle(strokeColor, radius = w * 0.026f, center = Offset(w * 0.60f, faceCenterY - h * 0.01f))
                drawCircle(Color.White, radius = w * 0.009f, center = Offset(w * 0.393f, faceCenterY - h * 0.018f))
                drawCircle(Color.White, radius = w * 0.009f, center = Offset(w * 0.593f, faceCenterY - h * 0.018f))

                val wavyMouth = Path().apply {
                    moveTo(w * 0.45f, faceCenterY + h * 0.055f)
                    quadraticTo(w * 0.48f, faceCenterY + h * 0.035f, w * 0.50f, faceCenterY + h * 0.055f)
                    quadraticTo(w * 0.52f, faceCenterY + h * 0.075f, w * 0.55f, faceCenterY + h * 0.055f)
                }
                drawPath(wavyMouth, strokeColor, style = Stroke(width = strokeWidth * 0.85f, cap = StrokeCap.Round))

                // Sweat droplet
                drawCircle(Color(0xFF38BDF8), radius = w * 0.032f, center = Offset(w * 0.72f, faceCenterY - h * 0.06f))
            }

            MascotExpression.SAD -> {
                val leftEye = Path().apply {
                    arcTo(
                        rect = Rect(w * 0.36f, faceCenterY - h * 0.02f, w * 0.44f, faceCenterY + h * 0.04f),
                        startAngleDegrees = 10f,
                        sweepAngleDegrees = -160f,
                        forceMoveTo = false
                    )
                }
                val rightEye = Path().apply {
                    arcTo(
                        rect = Rect(w * 0.56f, faceCenterY - h * 0.02f, w * 0.64f, faceCenterY + h * 0.04f),
                        startAngleDegrees = 10f,
                        sweepAngleDegrees = -160f,
                        forceMoveTo = false
                    )
                }
                drawPath(leftEye, strokeColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                drawPath(rightEye, strokeColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

                val frown = Path().apply {
                    moveTo(w * 0.46f, faceCenterY + h * 0.07f)
                    quadraticTo(w * 0.50f, faceCenterY + h * 0.03f, w * 0.54f, faceCenterY + h * 0.07f)
                }
                drawPath(frown, strokeColor, style = Stroke(width = strokeWidth * 0.9f, cap = StrokeCap.Round))

                drawCircle(Color(0xFF38BDF8), radius = w * 0.024f, center = Offset(w * 0.36f, faceCenterY + h * 0.045f))
                drawCircle(Color(0xFF38BDF8), radius = w * 0.024f, center = Offset(w * 0.64f, faceCenterY + h * 0.045f))
            }

            MascotExpression.SLEEPY -> {
                drawLine(
                    strokeColor,
                    Offset(w * 0.36f, faceCenterY),
                    Offset(w * 0.44f, faceCenterY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    strokeColor,
                    Offset(w * 0.56f, faceCenterY),
                    Offset(w * 0.64f, faceCenterY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawCircle(strokeColor, radius = w * 0.015f, center = Offset(w * 0.50f, faceCenterY + h * 0.05f))
                // Sleep bubbles
                drawCircle(Color(0xFF7DD3FC), radius = w * 0.022f, center = Offset(w * 0.74f, bodyTop - h * 0.01f))
                drawCircle(Color(0xFF38BDF8), radius = w * 0.032f, center = Offset(w * 0.81f, bodyTop - h * 0.06f))
            }
        }

        // Top headgear: Chef toque or Sprout-Heart antenna
        if (expression == MascotExpression.CHEF) {
            val hatColor = Color.White
            drawCircle(hatColor, radius = w * 0.09f, center = Offset(w * 0.42f, bodyTop - h * 0.07f))
            drawCircle(hatColor, radius = w * 0.10f, center = Offset(w * 0.50f, bodyTop - h * 0.09f))
            drawCircle(hatColor, radius = w * 0.09f, center = Offset(w * 0.58f, bodyTop - h * 0.07f))
            drawRoundRect(
                color = hatColor,
                topLeft = Offset(w * 0.36f, bodyTop - h * 0.06f),
                size = Size(w * 0.28f, h * 0.07f),
                cornerRadius = CornerRadius(w * 0.03f)
            )
            drawRoundRect(
                color = strokeColor,
                topLeft = Offset(w * 0.36f, bodyTop - h * 0.06f),
                size = Size(w * 0.28f, h * 0.07f),
                cornerRadius = CornerRadius(w * 0.03f),
                style = Stroke(width = strokeWidth * 0.75f)
            )
        } else {
            val antX = w * 0.50f
            drawLine(
                color = strokeColor,
                start = Offset(antX, bodyTop),
                end = Offset(antX, bodyTop - h * 0.075f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            // Twin sprout leaves + warm berry bud
            drawOval(
                color = Color(0xFF10B981),
                topLeft = Offset(antX - w * 0.085f, bodyTop - h * 0.095f),
                size = Size(w * 0.075f, h * 0.04f)
            )
            drawOval(
                color = Color(0xFF14B8A6),
                topLeft = Offset(antX + w * 0.01f, bodyTop - h * 0.095f),
                size = Size(w * 0.075f, h * 0.04f)
            )
            drawCircle(
                color = Color(0xFFE07A5F),
                radius = w * 0.036f,
                center = Offset(antX, bodyTop - h * 0.085f)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMiniHeart(
    center: Offset,
    radius: Float,
    color: Color
) {
    drawCircle(color = color, radius = radius * 0.6f, center = Offset(center.x - radius * 0.45f, center.y - radius * 0.2f))
    drawCircle(color = color, radius = radius * 0.6f, center = Offset(center.x + radius * 0.45f, center.y - radius * 0.2f))
    val triangle = Path().apply {
        moveTo(center.x - radius * 1.0f, center.y - radius * 0.05f)
        lineTo(center.x + radius * 1.0f, center.y - radius * 0.05f)
        lineTo(center.x, center.y + radius * 1.05f)
        close()
    }
    drawPath(triangle, color = color)
}
