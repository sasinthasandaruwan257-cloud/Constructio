package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.ExpenseCategory
import com.example.data.ProjectStatus
import com.example.ui.state.ProjectSummary
import com.example.ui.strings.LocalStrings
import com.example.ui.theme.constructionColors
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun formatCurrency(amount: Double, prefix: String): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }
    return if (amount < 0) "-$prefix ${nf.format(abs(amount))}" else "$prefix ${nf.format(amount)}"
}

fun formatCompactCurrency(amount: Double, prefix: String): String {
    val a = abs(amount)
    val sign = if (amount < 0) "-" else ""
    return when {
        a >= 1_000_000.0 -> "${sign}$prefix ${String.format(Locale.US, "%.2f", a / 1_000_000.0)}M"
        a >= 1_000.0 -> "${sign}$prefix ${String.format(Locale.US, "%.1f", a / 1_000.0)}K"
        else -> formatCurrency(amount, prefix)
    }
}

fun formatQuantity(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString()
    else String.format(Locale.US, "%.1f", value)

fun formatDate(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(millis))

@Composable
fun categoryColor(category: ExpenseCategory): Color {
    val extended = MaterialTheme.constructionColors
    return when (category) {
        ExpenseCategory.MATERIALS -> extended.chartMaterials
        ExpenseCategory.LABOR -> extended.chartLabor
        ExpenseCategory.TRANSPORT -> extended.chartTransport
        ExpenseCategory.EQUIPMENT -> extended.chartEquipment
        ExpenseCategory.PERMITS -> extended.chartPermits
        ExpenseCategory.OTHER -> extended.chartOther
    }
}

@Composable
fun StatusPill(status: ProjectStatus, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val (bg, fg) = when (status) {
        ProjectStatus.ACTIVE -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        ProjectStatus.COMPLETED -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        ProjectStatus.ON_HOLD -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = s.statusName(status),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ProgressRing(
    progress: Int,
    size: Dp = 56.dp,
    strokeWidth: Dp = 6.dp,
    activeColor: Color = MaterialTheme.colorScheme.secondary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    modifier: Modifier = Modifier
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (progress.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "progress_ring"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "$progress%",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun AnimatedBudgetBar(
    ratio: Float,
    isOverBudget: Boolean,
    height: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "budget_bar"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val barColor = when {
        isOverBudget -> MaterialTheme.colorScheme.error
        ratio >= 0.85f -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.tertiary
    }
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
    ) {
        drawRoundRect(
            color = trackColor,
            size = size
        )
        if (animatedRatio > 0f) {
            drawRoundRect(
                color = barColor,
                size = Size(size.width * animatedRatio, size.height)
            )
        }
    }
}

@Composable
fun CategoryDonutChart(
    breakdown: Map<ExpenseCategory, Double>,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val total = breakdown.values.sum()
    if (total <= 0.0) return

    val entries = breakdown.entries.sortedByDescending { it.value }
    val extended = MaterialTheme.constructionColors
    val chartPalette = mapOf(
        ExpenseCategory.MATERIALS to extended.chartMaterials,
        ExpenseCategory.LABOR to extended.chartLabor,
        ExpenseCategory.TRANSPORT to extended.chartTransport,
        ExpenseCategory.EQUIPMENT to extended.chartEquipment,
        ExpenseCategory.PERMITS to extended.chartPermits,
        ExpenseCategory.OTHER to extended.chartOther
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(124.dp)
        ) {
            Canvas(modifier = Modifier.size(124.dp)) {
                val strokePx = 20.dp.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                var startAngle = -90f
                entries.forEach { (category, amount) ->
                    val sweep = ((amount / total) * 360.0).toFloat()
                    drawArc(
                        color = chartPalette[category] ?: extended.chartOther,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = s.expensesTotal,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Text(
                    text = formatCompactCurrency(total, s.currencyPrefix),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            entries.forEach { (category, amount) ->
                val pct = ((amount / total) * 100.0).toInt()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(categoryColor(category))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = s.categoryName(category),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectBudgetBarChart(
    summaries: List<ProjectSummary>,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    if (summaries.isEmpty()) return
    val maxValue = summaries.maxOf { maxOf(it.project.budget, it.totalSpent) }.coerceAtLeast(1.0)
    val budgetColor = MaterialTheme.colorScheme.primaryContainer
    val spentColor = MaterialTheme.colorScheme.secondary
    val overColor = MaterialTheme.colorScheme.error

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        summaries.take(6).forEach { item ->
            val budgetFrac = (item.project.budget / maxValue).toFloat().coerceIn(0f, 1f)
            val spentFrac = (item.totalSpent / maxValue).toFloat().coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.project.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${formatCompactCurrency(item.totalSpent, s.currencyPrefix)} / ${formatCompactCurrency(item.project.budget, s.currencyPrefix)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.isOverBudget) overColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                ) {
                    drawRoundRect(
                        color = budgetColor,
                        size = Size(size.width * budgetFrac, size.height)
                    )
                    if (spentFrac > 0f) {
                        drawRoundRect(
                            color = if (item.isOverBudget) overColor else spentColor,
                            size = Size(size.width * spentFrac, size.height * 0.62f),
                            topLeft = Offset(0f, size.height * 0.19f)
                        )
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = budgetColor, label = s.totalBudget)
            LegendDot(color = spentColor, label = s.totalSpent)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EmptyStatePanel(
    title: String,
    subtitle: String,
    primaryButtonLabel: String? = null,
    onPrimaryClick: (() -> Unit)? = null,
    secondaryButtonLabel: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    illustrationRes: Int? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (illustrationRes != null) {
            Image(
                painter = painterResource(id = illustrationRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(170.dp)
                    .clip(RoundedCornerShape(20.dp))
            )
            Spacer(Modifier.height(18.dp))
        } else if (icon != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (primaryButtonLabel != null && onPrimaryClick != null) {
            Spacer(Modifier.height(18.dp))
            Button(onClick = onPrimaryClick) {
                Text(primaryButtonLabel)
            }
        }
        if (secondaryButtonLabel != null && onSecondaryClick != null) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onSecondaryClick) {
                Text(secondaryButtonLabel)
            }
        }
    }
}
