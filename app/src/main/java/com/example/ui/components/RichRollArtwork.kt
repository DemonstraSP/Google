package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.playerColor

/**
 * Cute expressive RichRoll circular character token with glossy eyes and optional leader crown.
 */
@Composable
fun PlayerAvatarToken(
    colorId: Int,
    size: Dp = 28.dp,
    isActive: Boolean = false,
    isLeader: Boolean = false,
    isBankrupt: Boolean = false,
    modifier: Modifier = Modifier
) {
    val baseColor = if (isBankrupt) Color(0xFF475569) else playerColor(colorId)
    val pulse = if (isActive) {
        val infinite = rememberInfiniteTransition(label = "avatar_pulse")
        infinite.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_scale"
        ).value
    } else 1f

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
            .semantics { contentDescription = "Player token" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = (minOf(w, h) / 2f) * 0.88f

            // Active glowing halo
            if (isActive && !isBankrupt) {
                drawCircle(
                    color = baseColor.copy(alpha = 0.36f),
                    radius = r * 1.18f,
                    center = Offset(cx, cy)
                )
            }

            // Main character body with subtle spherical shading
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(baseColor.copy(alpha = 1f), baseColor.copy(alpha = 0.78f)),
                    center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                    radius = r * 1.4f
                ),
                radius = r,
                center = Offset(cx, cy)
            )
            // Crisp dark rim
            drawCircle(
                color = Color(0xFF141024),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = (r * 0.14f).coerceAtLeast(1.2f))
            )

            // Cute twin eyes
            val eyeY = cy - r * 0.06f
            val eyeOffsetX = r * 0.32f
            val eyeRadius = r * 0.25f
            if (isBankrupt) {
                // X eyes
                val d = eyeRadius * 0.65f
                listOf(cx - eyeOffsetX, cx + eyeOffsetX).forEach { ex ->
                    drawLine(Color(0xFF0F172A), Offset(ex - d, eyeY - d), Offset(ex + d, eyeY + d), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF0F172A), Offset(ex + d, eyeY - d), Offset(ex - d, eyeY + d), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
                }
            } else {
                listOf(cx - eyeOffsetX, cx + eyeOffsetX).forEach { ex ->
                    drawCircle(Color.White, radius = eyeRadius, center = Offset(ex, eyeY))
                    drawCircle(Color(0xFF110D20), radius = eyeRadius * 0.52f, center = Offset(ex + eyeRadius * 0.12f, eyeY))
                    drawCircle(Color.White, radius = eyeRadius * 0.18f, center = Offset(ex - eyeRadius * 0.15f, eyeY - eyeRadius * 0.18f))
                }
                // Tiny smile arc
                val smilePath = Path().apply {
                    moveTo(cx - r * 0.22f, cy + r * 0.30f)
                    quadraticTo(cx, cy + r * 0.48f, cx + r * 0.22f, cy + r * 0.30f)
                }
                drawPath(
                    path = smilePath,
                    color = Color(0xFF141024),
                    style = Stroke(width = (r * 0.12f).coerceAtLeast(1f), cap = StrokeCap.Round)
                )
            }

            // Tiny golden leader crown on top
            if (isLeader && !isBankrupt) {
                val cw = r * 0.9f
                val ch = r * 0.48f
                val topY = cy - r - ch * 0.15f
                val crown = Path().apply {
                    moveTo(cx - cw * 0.45f, topY + ch)
                    lineTo(cx - cw * 0.5f, topY + ch * 0.2f)
                    lineTo(cx - cw * 0.18f, topY + ch * 0.55f)
                    lineTo(cx, topY)
                    lineTo(cx + cw * 0.18f, topY + ch * 0.55f)
                    lineTo(cx + cw * 0.5f, topY + ch * 0.2f)
                    lineTo(cx + cw * 0.45f, topY + ch)
                    close()
                }
                drawPath(crown, GoldCrown)
            }
        }
    }
}

/**
 * Clean vector circular flag badges matching the world-cities board (BR, IL, IT, DE, CN, FR, GB, US).
 */
@Composable
fun CountryFlagBadge(
    countryCode: String,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val r = minOf(w, h) / 2f
        val clip = Path().apply { addOval(androidx.compose.ui.geometry.Rect(0f, 0f, w, h)) }

        clipPath(clip) {
            when (countryCode) {
                "BR" -> {
                    drawRect(Color(0xFF16A34A))
                    val diamond = Path().apply {
                        moveTo(w * 0.5f, h * 0.15f)
                        lineTo(w * 0.88f, h * 0.5f)
                        lineTo(w * 0.5f, h * 0.85f)
                        lineTo(w * 0.12f, h * 0.5f)
                        close()
                    }
                    drawPath(diamond, Color(0xFFFACC15))
                    drawCircle(Color(0xFF1D4ED8), radius = r * 0.32f)
                }
                "IL" -> {
                    drawRect(Color.White)
                    drawRect(Color(0xFF1D4ED8), topLeft = Offset(0f, h * 0.12f), size = Size(w, h * 0.14f))
                    drawRect(Color(0xFF1D4ED8), topLeft = Offset(0f, h * 0.74f), size = Size(w, h * 0.14f))
                    drawCircle(Color(0xFF1D4ED8), radius = r * 0.26f, style = Stroke(width = w * 0.08f))
                }
                "IT" -> {
                    drawRect(Color(0xFF16A34A), size = Size(w / 3f, h))
                    drawRect(Color.White, topLeft = Offset(w / 3f, 0f), size = Size(w / 3f, h))
                    drawRect(Color(0xFFDC2626), topLeft = Offset(w * 2f / 3f, 0f), size = Size(w / 3f, h))
                }
                "DE" -> {
                    drawRect(Color(0xFF18181B), size = Size(w, h / 3f))
                    drawRect(Color(0xFFDC2626), topLeft = Offset(0f, h / 3f), size = Size(w, h / 3f))
                    drawRect(Color(0xFFFACC15), topLeft = Offset(0f, h * 2f / 3f), size = Size(w, h / 3f))
                }
                "CN" -> {
                    drawRect(Color(0xFFDC2626))
                    drawCircle(Color(0xFFFACC15), radius = r * 0.24f, center = Offset(w * 0.34f, h * 0.38f))
                    drawCircle(Color(0xFFFACC15), radius = r * 0.10f, center = Offset(w * 0.62f, h * 0.28f))
                    drawCircle(Color(0xFFFACC15), radius = r * 0.10f, center = Offset(w * 0.68f, h * 0.45f))
                }
                "FR" -> {
                    drawRect(Color(0xFF1D4ED8), size = Size(w / 3f, h))
                    drawRect(Color.White, topLeft = Offset(w / 3f, 0f), size = Size(w / 3f, h))
                    drawRect(Color(0xFFDC2626), topLeft = Offset(w * 2f / 3f, 0f), size = Size(w / 3f, h))
                }
                "GB" -> {
                    drawRect(Color(0xFF1E3A8A))
                    drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.20f)
                    drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.20f)
                    drawRect(Color.White, topLeft = Offset(w * 0.38f, 0f), size = Size(w * 0.24f, h))
                    drawRect(Color.White, topLeft = Offset(0f, h * 0.38f), size = Size(w, h * 0.24f))
                    drawRect(Color(0xFFDC2626), topLeft = Offset(w * 0.43f, 0f), size = Size(w * 0.14f, h))
                    drawRect(Color(0xFFDC2626), topLeft = Offset(0f, h * 0.43f), size = Size(w, h * 0.14f))
                }
                "US" -> {
                    drawRect(Color.White)
                    for (i in 0 until 7) {
                        if (i % 2 == 0) {
                            drawRect(Color(0xFFDC2626), topLeft = Offset(0f, h * i / 7f), size = Size(w, h / 7f))
                        }
                    }
                    drawRect(Color(0xFF1E3A8A), size = Size(w * 0.52f, h * 0.54f))
                }
                else -> {
                    drawRect(Color(0xFF6366F1))
                }
            }
        }
        drawCircle(
            color = Color.White.copy(alpha = 0.7f),
            radius = r,
            style = Stroke(width = (w * 0.08f).coerceAtLeast(1f))
        )
    }
}

/**
 * Chunky white 3D-styled twin dice with playful tilts and rolling spin animation.
 */
@Composable
fun AnimatedTwinDice(
    dice1: Int,
    dice2: Int,
    rollCounter: Int,
    isRolling: Boolean,
    dieSize: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val spinTarget = if (isRolling) 360f else (rollCounter % 2) * 360f
    val rot1 by animateFloatAsState(
        targetValue = spinTarget - 9f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "die1_rot"
    )
    val rot2 by animateFloatAsState(
        targetValue = -spinTarget + 11f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "die2_rot"
    )
    val popScale by animateFloatAsState(
        targetValue = if (isRolling) 1.14f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dice_pop"
    )

    Row(
        modifier = modifier.graphicsLayer {
            scaleX = popScale
            scaleY = popScale
        },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SingleDie(
            value = dice1.coerceIn(1, 6),
            size = dieSize,
            modifier = Modifier.graphicsLayer { rotationZ = rot1 }
        )
        SingleDie(
            value = dice2.coerceIn(1, 6),
            size = dieSize,
            modifier = Modifier.graphicsLayer { rotationZ = rot2 }
        )
    }
}

@Composable
private fun SingleDie(
    value: Int,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.22f

        // Drop shadow / 3D base
        drawRoundRect(
            color = Color(0xFF0A0814),
            topLeft = Offset(w * 0.04f, h * 0.10f),
            size = Size(w * 0.96f, h * 0.94f),
            cornerRadius = CornerRadius(corner, corner)
        )
        // Lower 3D edge bevel
        drawRoundRect(
            color = Color(0xFFCBD5E1),
            topLeft = Offset(0f, h * 0.06f),
            size = Size(w, h * 0.94f),
            cornerRadius = CornerRadius(corner, corner)
        )
        // Crisp white top face
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFEFF3F8)),
                start = Offset.Zero,
                end = Offset(w, h)
            ),
            topLeft = Offset(0f, 0f),
            size = Size(w, h * 0.90f),
            cornerRadius = CornerRadius(corner, corner)
        )

        val pipRadius = w * 0.088f
        val c1 = w * 0.25f
        val c2 = w * 0.50f
        val c3 = w * 0.75f
        val r1 = h * 0.22f
        val r2 = h * 0.45f
        val r3 = h * 0.68f

        val pips: List<Offset> = when (value) {
            1 -> listOf(Offset(c2, r2))
            2 -> listOf(Offset(c1, r1), Offset(c3, r3))
            3 -> listOf(Offset(c1, r1), Offset(c2, r2), Offset(c3, r3))
            4 -> listOf(Offset(c1, r1), Offset(c3, r1), Offset(c1, r3), Offset(c3, r3))
            5 -> listOf(Offset(c1, r1), Offset(c3, r1), Offset(c2, r2), Offset(c1, r3), Offset(c3, r3))
            else -> listOf(Offset(c1, r1), Offset(c3, r1), Offset(c1, r2), Offset(c3, r2), Offset(c1, r3), Offset(c3, r3))
        }
        pips.forEach { pos ->
            drawCircle(
                color = if (value == 1) Color(0xFF4F46E5) else Color(0xFF18142B),
                radius = pipRadius,
                center = pos
            )
        }
    }
}
