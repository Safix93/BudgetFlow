package com.budgetflow.app.ui.components

import com.budgetflow.app.i18n.tr
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.budgetflow.app.domain.CategoryShare
import com.budgetflow.app.domain.MonthTotal
import com.budgetflow.app.util.formatMoney
import com.budgetflow.app.util.formatMoneyShort
import com.budgetflow.app.util.labelLong
import com.budgetflow.app.util.labelShort
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min

/**
 * Camembert (anneau) interactif : touchez un segment ou une ligne de légende
 * pour afficher son montant au centre.
 */
@Composable
fun DonutChart(data: List<CategoryShare>, modifier: Modifier = Modifier) {
    var selected by remember(data) { mutableStateOf<Int?>(null) }
    val sweep = remember(data) { Animatable(0f) }
    LaunchedEffect(data) { sweep.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    val total = data.sumOf { it.cents }
    val track = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier) {
        Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
            Canvas(
                Modifier.size(220.dp).pointerInput(data) {
                    detectTapGestures { pos ->
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = min(size.width, size.height) / 2f
                        val dist = hypot(pos.x - c.x, pos.y - c.y)
                        if (dist < r * 0.55f || dist > r) { selected = null; return@detectTapGestures }
                        // Angle depuis 12 h, sens horaire
                        var angle = Math.toDegrees(atan2((pos.y - c.y).toDouble(), (pos.x - c.x).toDouble())).toFloat() + 90f
                        if (angle < 0) angle += 360f
                        var acc = 0f
                        data.forEachIndexed { i, s ->
                            acc += s.share * 360f
                            if (angle <= acc) { selected = if (selected == i) null else i; return@detectTapGestures }
                        }
                    }
                }
            ) {
                val strokeBase = size.minDimension * 0.16f
                val inset = strokeBase * 0.75f
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(strokeBase))
                var start = -90f
                data.forEachIndexed { i, s ->
                    val angle = s.share * 360f * sweep.value
                    val isSel = selected == i
                    drawArc(
                        color = s.category.color.copy(alpha = if (selected == null || isSel) 1f else 0.35f),
                        startAngle = start + 0.8f,
                        sweepAngle = (angle - 1.6f).coerceAtLeast(0.1f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(if (isSel) strokeBase * 1.35f else strokeBase),
                    )
                    start += angle
                }
            }
            val sel = selected?.let { data.getOrNull(it) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    sel?.let { "${it.category.emoji} ${it.category.label}" } ?: "Total",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(formatMoney(sel?.cents ?: total), style = MaterialTheme.typography.titleLarge)
                sel?.let { Text("${(it.share * 100).toInt()} %", style = MaterialTheme.typography.labelMedium, color = it.category.color) }
            }
        }
        Spacer(Modifier.height(16.dp))
        data.forEachIndexed { i, s ->
            Row(
                Modifier.fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { selected = if (selected == i) null else i }
                    .background(if (selected == i) s.category.color.copy(alpha = 0.10f) else androidx.compose.ui.graphics.Color.Transparent)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(s.category.color))
                Spacer(Modifier.width(10.dp))
                Text("${s.category.emoji}  ${s.category.label}", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text("${(s.share * 100).toInt()} %", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Text(formatMoney(s.cents), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Histogramme mensuel interactif : touchez une barre pour voir le détail. */
@Composable
fun MonthlyBarChart(data: List<MonthTotal>, budgetCents: Long, modifier: Modifier = Modifier) {
    var selected by remember(data) { mutableStateOf(data.lastIndex) }
    val grow = remember(data) { Animatable(0f) }
    LaunchedEffect(data) { grow.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
    val maxValue = (data.maxOfOrNull { it.cents } ?: 0L).coerceAtLeast(budgetCents).coerceAtLeast(1L)
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
    val budgetColor = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)

    Column(modifier) {
        data.getOrNull(selected)?.let {
            Text(it.month.labelLong(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatMoney(it.cents), style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(180.dp)) {
            Canvas(
                Modifier.fillMaxSize().pointerInput(data) {
                    detectTapGestures { pos ->
                        val slot = size.width / data.size
                        selected = (pos.x / slot).toInt().coerceIn(0, data.lastIndex)
                    }
                }
            ) {
                val slot = size.width / data.size
                val barW = slot * 0.5f
                // Ligne du budget
                if (budgetCents > 0) {
                    val y = size.height * (1 - budgetCents.toFloat() / maxValue)
                    drawLine(budgetColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
                }
                data.forEachIndexed { i, m ->
                    val h = size.height * (m.cents.toFloat() / maxValue) * grow.value
                    val x = slot * i + (slot - barW) / 2
                    drawRoundRect(
                        color = if (i == selected) primary else muted,
                        topLeft = Offset(x, size.height - h),
                        size = Size(barW, h.coerceAtLeast(2f)),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            data.forEachIndexed { i, m ->
                Text(
                    m.month.labelShort(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (i == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).clickable { selected = i },
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
        if (budgetCents > 0) {
            Spacer(Modifier.height(6.dp))
            Text(tr("- - -  Budget mensuel (${formatMoneyShort(budgetCents)})", "- - -  Monthly budget (${formatMoneyShort(budgetCents)})"), style = MaterialTheme.typography.labelMedium, color = budgetColor)
        }
    }
}

/** Barre de progression du budget, colorée selon le niveau atteint. */
@Composable
fun BudgetProgress(progress: Float, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900), label = "budget")
    val color = when {
        progress >= 1f -> MaterialTheme.colorScheme.error
        progress >= 0.75f -> com.budgetflow.app.ui.theme.Warning
        else -> androidx.compose.ui.graphics.Color.White
    }
    Box(modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.25f))) {
        Box(Modifier.fillMaxWidth(animated).height(10.dp).clip(CircleShape).background(color))
    }
}
