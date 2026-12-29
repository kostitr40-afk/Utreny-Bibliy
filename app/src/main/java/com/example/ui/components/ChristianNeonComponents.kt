package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalSacredNeon
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reverent glowing Christian card used across the app.
 * Automatically reacts to both global neon intensity and the Bible reading dimmer slider.
 * Optionally draws delicate iconographic corner filigree arches.
 */
@Composable
fun SacredNeonCard(
    modifier: Modifier = Modifier,
    glowMultiplier: Float = 1f,
    cornerRadius: Dp = 20.dp,
    goldAccentBorder: Boolean = false,
    ornateCorners: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalSacredNeon.current
    val effectiveAlpha = (tokens.neonIntensity * glowMultiplier).coerceIn(0f, 1f)
    val accent = if (goldAccentBorder) tokens.sacredGold else MaterialTheme.colorScheme.primary
    val borderColor = if (goldAccentBorder) {
        tokens.sacredGold.copy(alpha = 0.25f + 0.35f * effectiveAlpha)
    } else {
        MaterialTheme.colorScheme.primary.copy(
            alpha = if (tokens.isDark) 0.14f + 0.38f * effectiveAlpha else 0.10f + 0.22f * effectiveAlpha
        )
    }

    val shape = RoundedCornerShape(cornerRadius)
    val bevelBrush = if (tokens.isDark) {
        Brush.verticalGradient(
            listOf(
                accent.copy(alpha = (0.34f + 0.36f * effectiveAlpha).coerceIn(0.20f, 0.72f)),
                borderColor.copy(alpha = 0.28f),
                Color.Black.copy(alpha = 0.55f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White,
                accent.copy(alpha = 0.22f + 0.20f * effectiveAlpha),
                MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)
            )
        )
    }
    val cardGradient = if (tokens.isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF1D1336),
                MaterialTheme.colorScheme.surfaceContainer,
                Color(0xFF0E091B)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFFFFFFFF),
                Color(0xFFFBF8FF),
                Color(0xFFF1E7FF)
            )
        )
    }

    val outlineColor = MaterialTheme.colorScheme.outline
    val bottomRimColor = if (tokens.isDark) Color.Black.copy(alpha = 0.35f) else outlineColor.copy(alpha = 0.32f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (effectiveAlpha > 0.08f && tokens.isDark) {
                    val haloColor = if (goldAccentBorder) tokens.sacredGold else tokens.glowPrimary
                    drawRoundRect(
                        color = haloColor.copy(alpha = 0.11f * effectiveAlpha),
                        topLeft = Offset(-3.dp.toPx(), -2.dp.toPx()),
                        size = Size(size.width + 6.dp.toPx(), size.height + 6.dp.toPx()),
                        cornerRadius = CornerRadius(cornerRadius.toPx() + 4.dp.toPx())
                    )
                }
            },
        shape = shape,
        color = Color.Transparent,
        tonalElevation = if (tokens.isDark) 3.dp else 2.dp,
        shadowElevation = if (tokens.isDark) 4.dp else 6.dp,
        border = BorderStroke(if (tokens.isDark) 1.dp else 1.25.dp, bevelBrush)
    ) {
        Column(
            modifier = Modifier
                .background(cardGradient)
                .drawWithContent {
                    drawContent()
                    // Subtle volumetric top highlight & bottom bevel rim
                    val insetX = (cornerRadius.toPx() * 0.65f).coerceAtMost(size.width / 3f)
                    drawLine(
                        color = if (tokens.isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.85f),
                        start = Offset(insetX, 1.dp.toPx()),
                        end = Offset(size.width - insetX, 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = bottomRimColor,
                        start = Offset(insetX, size.height - 1.dp.toPx()),
                        end = Offset(size.width - insetX, size.height - 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    if (ornateCorners && effectiveAlpha > 0.05f) {
                        val inset = 9.dp.toPx()
                        val arm = 12.dp.toPx()
                        val filigreeColor = accent.copy(alpha = (0.28f + 0.28f * effectiveAlpha).coerceIn(0.12f, 0.6f))
                        val stroke = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round)
                        val dotR = 1.3.dp.toPx()

                        // Top-left arch
                        val tl = Path().apply {
                            moveTo(inset, inset + arm)
                            quadraticTo(inset, inset, inset + arm, inset)
                        }
                        drawPath(tl, filigreeColor, style = stroke)
                        drawCircle(filigreeColor, dotR, Offset(inset + 2.5.dp.toPx(), inset + 2.5.dp.toPx()))

                        // Top-right arch
                        val tr = Path().apply {
                            moveTo(size.width - inset - arm, inset)
                            quadraticTo(size.width - inset, inset, size.width - inset, inset + arm)
                        }
                        drawPath(tr, filigreeColor, style = stroke)
                        drawCircle(filigreeColor, dotR, Offset(size.width - inset - 2.5.dp.toPx(), inset + 2.5.dp.toPx()))

                        // Bottom-left arch
                        val bl = Path().apply {
                            moveTo(inset, size.height - inset - arm)
                            quadraticTo(inset, size.height - inset, inset + arm, size.height - inset)
                        }
                        drawPath(bl, filigreeColor, style = stroke)

                        // Bottom-right arch
                        val br = Path().apply {
                            moveTo(size.width - inset - arm, size.height - inset)
                            quadraticTo(size.width - inset, size.height - inset, size.width - inset, size.height - inset - arm)
                        }
                        drawPath(br, filigreeColor, style = stroke)
                    }
                }
                .padding(16.dp),
            content = content
        )
    }
}

/**
 * Custom Canvas Christian hero artwork: radiant animated morning dawn arch with glowing cross,
 * breathing sunrise rays, pulsing golden nimbus, gently drifting sanctuary light motes, and open
 * Scripture silhouette. Adapts to AMOLED dark and lavender light.
 */
@Composable
fun ChristianDawnCrossArt(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    animate: Boolean = true
) {
    val tokens = LocalSacredNeon.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gold = tokens.sacredGold
    val intensity = tokens.neonIntensity

    val transition = rememberInfiniteTransition(label = "dawn_cross")
    val breath by if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "cross_breath"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
    }
    val drift by if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cross_mote_drift"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * 0.44f

        // Halo / Sanctuary Arch breathing glow
        val haloRadius = w * (0.52f + 0.07f * breath)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    gold.copy(alpha = (0.22f + 0.16f * intensity + 0.08f * breath).coerceIn(0f, 0.7f)),
                    primary.copy(alpha = (0.18f + 0.22f * intensity + 0.07f * breath).coerceIn(0f, 0.65f)),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = haloRadius
            ),
            radius = haloRadius,
            center = Offset(cx, cy)
        )

        // Delicate arched nimbus ring (Orthodox/Christian iconographic arch)
        drawCircle(
            color = gold.copy(alpha = (0.34f + 0.22f * intensity + 0.14f * breath).coerceIn(0.1f, 0.85f)),
            radius = w * (0.305f + 0.015f * breath),
            center = Offset(cx, cy),
            style = Stroke(width = 1.4.dp.toPx())
        )
        // Outer faint whisper ring
        drawCircle(
            color = secondary.copy(alpha = (0.12f + 0.14f * intensity + 0.06f * breath).coerceIn(0.05f, 0.45f)),
            radius = w * (0.385f + 0.02f * breath),
            center = Offset(cx, cy),
            style = Stroke(width = 0.8.dp.toPx())
        )

        // Dawn rays radiating gently behind the cross with soft breathing shimmer
        val rayCount = 8
        for (i in 0 until rayCount) {
            val angle = (i * (2.0 * PI / rayCount)) - PI / 2.0 + (drift * 0.12 * PI)
            val rayPhase = (sin((breath * PI + i * 0.85)).toFloat() + 1f) * 0.5f
            val startR = w * 0.17f
            val endR = if (i % 2 == 0) {
                w * (0.39f + 0.065f * rayPhase)
            } else {
                w * (0.33f + 0.045f * rayPhase)
            }
            val rayAlpha = ((if (i % 2 == 0) 0.28f else 0.22f) + 0.24f * intensity + 0.16f * rayPhase)
                .coerceIn(0.1f, 0.78f)
            drawLine(
                color = (if (i % 2 == 0) gold else secondary).copy(alpha = rayAlpha),
                start = Offset(cx + cos(angle).toFloat() * startR, cy + sin(angle).toFloat() * startR),
                end = Offset(cx + cos(angle).toFloat() * endR, cy + sin(angle).toFloat() * endR),
                strokeWidth = (if (i % 2 == 0) 1.75f else 1.35f).dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Gently drifting sanctuary light motes
        val moteCount = 6
        for (m in 0 until moteCount) {
            val angle = (m * (2.0 * PI / moteCount)) + drift * 2.0 * PI
            val orbitR = w * (0.33f + 0.08f * ((m % 3) / 2f))
            val mx = cx + cos(angle).toFloat() * orbitR
            val my = cy + sin(angle).toFloat() * orbitR * 0.85f
            val twinkle = (sin((drift * 2.0 * PI * 2.0 + m * 1.7)).toFloat() + 1f) * 0.5f
            drawCircle(
                color = (if (m % 2 == 0) gold else secondary).copy(
                    alpha = (0.18f + 0.45f * twinkle * (0.4f + 0.6f * intensity)).coerceIn(0.08f, 0.8f)
                ),
                radius = (1.1f + 1.1f * twinkle).dp.toPx(),
                center = Offset(mx, my)
            )
        }

        // Cross outer neon aura
        val barWidth = w * 0.08f
        val crossTop = cy - h * 0.26f
        val crossBottom = cy + h * 0.28f
        val armY = cy - h * 0.06f
        val armHalf = w * 0.18f

        val auraAlpha = (0.42f + 0.22f * breath).coerceIn(0.25f, 0.72f)
        drawLine(
            color = primary.copy(alpha = auraAlpha),
            start = Offset(cx, crossTop),
            end = Offset(cx, crossBottom),
            strokeWidth = barWidth * (1.85f + 0.2f * breath),
            cap = StrokeCap.Round
        )
        drawLine(
            color = primary.copy(alpha = auraAlpha),
            start = Offset(cx - armHalf, armY),
            end = Offset(cx + armHalf, armY),
            strokeWidth = barWidth * (1.85f + 0.2f * breath),
            cap = StrokeCap.Round
        )

        // Inner luminous cross (ivory-gold core)
        val crossCore = if (tokens.isDark) Color(0xFFFFF8E8) else gold
        drawLine(
            color = crossCore,
            start = Offset(cx, crossTop),
            end = Offset(cx, crossBottom),
            strokeWidth = barWidth * 0.85f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = crossCore,
            start = Offset(cx - armHalf, armY),
            end = Offset(cx + armHalf, armY),
            strokeWidth = barWidth * 0.85f,
            cap = StrokeCap.Round
        )

        // Graceful open Scripture horizon at the base
        val bookY = h * 0.82f
        val leftPage = Path().apply {
            moveTo(cx, bookY + h * 0.06f)
            quadraticTo(cx - w * 0.16f, bookY - h * 0.02f, cx - w * 0.30f, bookY + h * 0.03f)
        }
        val rightPage = Path().apply {
            moveTo(cx, bookY + h * 0.06f)
            quadraticTo(cx + w * 0.16f, bookY - h * 0.02f, cx + w * 0.30f, bookY + h * 0.03f)
        }
        drawPath(leftPage, color = secondary.copy(alpha = 0.88f), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
        drawPath(rightPage, color = secondary.copy(alpha = 0.88f), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
    }
}

/**
 * Small inline Christian cross glyph rendered cleanly with Canvas (no emoji dependencies).
 */
@Composable
fun SmallCrossGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val stroke = (this.size.width * 0.16f).coerceAtLeast(1.4.dp.toPx())
        drawLine(
            color = color,
            start = Offset(cx, this.size.height * 0.08f),
            end = Offset(cx, this.size.height * 0.92f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.18f, this.size.height * 0.36f),
            end = Offset(this.size.width * 0.82f, this.size.height * 0.36f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Ornamental liturgical divider with centered cross motif and optional gentle shimmer.
 */
@Composable
fun ChristianCrossDivider(
    modifier: Modifier = Modifier,
    label: String? = null,
    animated: Boolean = false
) {
    val tokens = LocalSacredNeon.current
    val shimmer = if (animated) {
        val tr = rememberInfiniteTransition(label = "cross_divider")
        val v by tr.animateFloat(
            initialValue = 0.65f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "divider_shimmer"
        )
        v
    } else {
        1f
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f * shimmer + 0.1f)
        )
        Spacer(Modifier.width(10.dp))
        SmallCrossGlyph(color = tokens.sacredGold.copy(alpha = shimmer), size = 12.dp)
        if (!label.isNullOrBlank()) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tokens.sacredGold.copy(alpha = (0.78f + 0.22f * shimmer).coerceIn(0f, 1f)),
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.width(10.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f * shimmer + 0.1f)
        )
    }
}

/**
 * Sacred badge chip used to highlight Ethiopian extended canon books, day numbers, or liturgical status.
 */
@Composable
fun SacredPillBadge(
    text: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = accentColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Gentle sanctuary halo ring visualizer for the worship music player.
 */
@Composable
fun WorshipHaloVisualizer(
    isPlaying: Boolean,
    pulsePhase: Float,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gold = tokens.sacredGold

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = size.minDimension * 0.36f

        val ringCount = 3
        for (i in 0 until ringCount) {
            val wave = if (isPlaying) sin((pulsePhase * 2 * PI + i * 1.4).toDouble()).toFloat() else 0f
            val r = baseR + (i * 18.dp.toPx()) + wave * 6.dp.toPx()
            val alpha = (0.34f - i * 0.09f) * (0.4f + 0.6f * tokens.neonIntensity)
            drawCircle(
                color = (if (i == 0) gold else if (i == 1) secondary else primary).copy(alpha = alpha.coerceIn(0.06f, 0.5f)),
                radius = r.coerceAtLeast(10f),
                center = Offset(cx, cy),
                style = Stroke(width = (2.6f - i * 0.5f).dp.toPx())
            )
        }

        // Soft glowing core halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = if (isPlaying) 0.42f else 0.22f),
                    secondary.copy(alpha = if (isPlaying) 0.16f else 0.08f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = baseR * 1.45f
            ),
            radius = baseR * 1.45f,
            center = Offset(cx, cy)
        )
    }
}
