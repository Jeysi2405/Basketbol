package com.basketbol.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

/**
 * Interactive score margin & lead-change flow chart for live and completed games.
 * Above center line = Home team leading; below center line = Away team leading.
 */
@Composable
fun GameScoreFlowChartCard(
    awayAbbr: String,
    homeAbbr: String,
    plays: List<GamePlay>,
    modifier: Modifier = Modifier
) {
    val summary = remember(plays) { buildGameScoreFlow(plays) }
    if (!summary.isAvailable) return

    val (awayColor, homeColor) = remember(awayAbbr, homeAbbr) {
        resolveMatchupColors(awayAbbr, homeAbbr)
    }
    val cardShape = RoundedCornerShape(18.dp)
    val midlineColor = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GAME FLOW & LEAD CHANGES",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "${summary.leadChanges} LC • ${summary.ties} Ties",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Legend row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(homeColor)
                )
                Text(
                    text = "$homeAbbr (max +${summary.maxHomeLead})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(awayColor)
                )
                Text(
                    text = "$awayAbbr (max +${summary.maxAwayLead})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Canvas flow graph
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 6.dp, vertical = 10.dp)
        ) {
            val w = size.width
            val h = size.height
            val midY = h / 2f
            val pts = summary.points
            val maxMargin = summary.maxAbsMargin.toFloat().coerceAtLeast(6f)
            val stepX = if (pts.size > 1) w / (pts.size - 1).toFloat() else w

            // Dashed zero baseline
            drawLine(
                color = midlineColor,
                start = Offset(0f, midY),
                end = Offset(w, midY),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            // Draw per-segment colored fills & line
            for (i in 0 until pts.lastIndex) {
                val x1 = i * stepX
                val x2 = (i + 1) * stepX
                val m1 = pts[i].margin.toFloat()
                val m2 = pts[i + 1].margin.toFloat()
                val y1 = midY - (m1 / maxMargin) * (midY - 6f)
                val y2 = midY - (m2 / maxMargin) * (midY - 6f)

                val segColor = when {
                    m1 > 0f || m2 > 0f -> homeColor
                    m1 < 0f || m2 < 0f -> awayColor
                    else -> midlineColor
                }

                // Subtle filled trapezoid toward midline
                val area = Path().apply {
                    moveTo(x1, midY)
                    lineTo(x1, y1)
                    lineTo(x2, y2)
                    lineTo(x2, midY)
                    close()
                }
                drawPath(area, color = segColor.copy(alpha = 0.22f))
                drawLine(
                    color = segColor,
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }

            // Final point marker
            val last = pts.last()
            val lastY = midY - (last.margin.toFloat() / maxMargin) * (midY - 6f)
            val lastColor = if (last.margin >= 0) homeColor else awayColor
            drawCircle(
                color = lastColor,
                radius = 6f,
                center = Offset(w, lastY)
            )
        }

        // Quarter axis labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("Q1", "Q2", "Q3", "Q4").forEach { q ->
                Text(
                    text = q,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Historical Win-Rate Trend Chart across a franchise's entire NBA/BAA/ABA history (1946-2027).
 * Plots chronological Win % with a .500 midline and gold championship markers.
 */
@Composable
fun FranchiseWinTrendChartCard(
    seasons: List<HistoricalSeasonStats>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val chronological = remember(seasons) {
        seasons.filter { (it.wins + it.losses) > 0 }.sortedBy { it.season }
    }
    if (chronological.size < 3) return

    val cardShape = RoundedCornerShape(18.dp)
    val midlineColor = MaterialTheme.colorScheme.outlineVariant
    val goldColor = Color(0xFFD97706)
    val firstYr = chronological.first().season - 1
    val midYr = chronological[chronological.size / 2].season - 1
    val lastYr = chronological.last().season

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ALL-TIME WIN % TREND",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.5.sp
            )
            if (chronological.any { it.isChampion }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(goldColor)
                    )
                    Text(
                        text = "Championships",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = goldColor
                    )
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            val w = size.width
            val h = size.height
            val stepX = w / max(1, chronological.size - 1).toFloat()

            fun yForPct(pct: Float): Float {
                val clamped = pct.coerceIn(0.05f, 0.92f)
                return h - ((clamped - 0.05f) / 0.87f) * h
            }

            // .500 dashed reference line
            val halfY = yForPct(0.50f)
            drawLine(
                color = midlineColor,
                start = Offset(0f, halfY),
                end = Offset(w, halfY),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            val linePath = Path()
            val fillPath = Path()
            chronological.forEachIndexed { idx, season ->
                val pct = season.wins.toFloat() / max(1, season.wins + season.losses).toFloat()
                val x = idx * stepX
                val y = yForPct(pct)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(w, h)
            fillPath.close()

            drawPath(fillPath, color = accentColor.copy(alpha = 0.16f))
            drawPath(
                path = linePath,
                color = accentColor,
                style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Championship season gold dots
            chronological.forEachIndexed { idx, season ->
                if (season.isChampion) {
                    val pct = season.wins.toFloat() / max(1, season.wins + season.losses).toFloat()
                    val x = idx * stepX
                    val y = yForPct(pct)
                    drawCircle(color = Color.White, radius = 7f, center = Offset(x, y))
                    drawCircle(color = goldColor, radius = 5f, center = Offset(x, y))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$firstYr",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$midYr  •  .500 dashed line",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$lastYr",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
