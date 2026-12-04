package com.basketbol.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.basketbol.app.ConferenceStandings
import com.basketbol.app.StandingsEntry
import com.basketbol.app.StandingsGroup
import com.basketbol.app.StandingsStat
import com.basketbol.app.StandingsTeam
import com.basketbol.app.sortStandingsEntries
import com.basketbol.app.ui.theme.BasketbolTheme

internal fun computeNbaCupSeeds(conference: ConferenceStandings?): List<StandingsEntry> {
    if (conference == null || conference.children.isEmpty()) return emptyList()

    fun StandingsEntry.statVal(name: String): Double {
        val s = stats.find { it.name == name } ?: return 0.0
        return s.value ?: s.displayValue.toDoubleOrNull() ?: 0.0
    }

    val sortedGroups = conference.children.map { sortStandingsEntries(it.standings?.entries.orEmpty()) }
    val groupWinners = sortedGroups.mapNotNull { it.firstOrNull() }
        .sortedWith(
            compareBy<StandingsEntry>(
                { -it.statVal("winPercent") },
                { -it.statVal("pointDifferential") },
                { -it.statVal("wins") }
            )
        )

    val wildCard = sortedGroups.mapNotNull { it.getOrNull(1) }
        .maxWithOrNull(
            compareBy<StandingsEntry>(
                { it.statVal("winPercent") },
                { it.statVal("pointDifferential") },
                { it.statVal("wins") }
            )
        )

    return (groupWinners + listOfNotNull(wildCard)).take(4)
}

@Composable
fun NbaCupBracketSection(
    cupConferences: List<ConferenceStandings>,
    modifier: Modifier = Modifier
) {
    val westConf = cupConferences.find { it.name.contains("West", ignoreCase = true) }
        ?: cupConferences.getOrNull(1)
    val eastConf = cupConferences.find { it.name.contains("East", ignoreCase = true) }
        ?: cupConferences.getOrNull(0)

    val westSeeds = computeNbaCupSeeds(westConf)
    val eastSeeds = computeNbaCupSeeds(eastConf)
    val lineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "NBA CUP BRACKET",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Top: WEST Quarterfinals -> West Semifinal
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WestConferenceIcon(modifier = Modifier.size(18.dp))
            Text(
                text = "WEST",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CupQuarterfinalCard(
                topTeam = westSeeds.getOrNull(0),
                topSeed = 1,
                bottomTeam = westSeeds.getOrNull(3),
                bottomSeed = 4,
                modifier = Modifier.weight(1f)
            )
            CupQuarterfinalCard(
                topTeam = westSeeds.getOrNull(1),
                topSeed = 2,
                bottomTeam = westSeeds.getOrNull(2),
                bottomSeed = 3,
                modifier = Modifier.weight(1f)
            )
        }

        VerticalBracketConnector(
            pointDown = true,
            lineColor = lineColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        )

        BracketStageNode(
            label = "WEST SEMIFINAL",
            subtitle = "QF 1 vs QF 2"
        )

        VerticalStemConnector(
            lineColor = lineColor,
            modifier = Modifier.height(16.dp)
        )

        // Center: Championship + Custom NBA Cup Trophy
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = Color(0xFFC9A46B).copy(alpha = 0.6f),
                    shape = MaterialTheme.shapes.medium
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "NBA CUP CHAMPIONSHIP",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BracketEmptyNode(label = "WEST\nCHAMP")
                NbaCupTrophyIcon(
                    modifier = Modifier.size(width = 50.dp, height = 78.dp)
                )
                BracketEmptyNode(label = "EAST\nCHAMP")
            }
        }

        VerticalStemConnector(
            lineColor = lineColor,
            modifier = Modifier.height(16.dp)
        )

        // Bottom: East Semifinal <- EAST Quarterfinals (mirrored upward)
        BracketStageNode(
            label = "EAST SEMIFINAL",
            subtitle = "QF 1 vs QF 2"
        )

        VerticalBracketConnector(
            pointDown = false,
            lineColor = lineColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CupQuarterfinalCard(
                topTeam = eastSeeds.getOrNull(0),
                topSeed = 1,
                bottomTeam = eastSeeds.getOrNull(3),
                bottomSeed = 4,
                modifier = Modifier.weight(1f)
            )
            CupQuarterfinalCard(
                topTeam = eastSeeds.getOrNull(1),
                topSeed = 2,
                bottomTeam = eastSeeds.getOrNull(2),
                bottomSeed = 3,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EastConferenceIcon(modifier = Modifier.size(18.dp))
            Text(
                text = "EAST",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CupQuarterfinalCard(
    topTeam: StandingsEntry?,
    topSeed: Int,
    bottomTeam: StandingsEntry?,
    bottomSeed: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CupQuarterfinalTeamColumn(
            entry = topTeam,
            seed = topSeed,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(38.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
        CupQuarterfinalTeamColumn(
            entry = bottomTeam,
            seed = bottomSeed,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CupQuarterfinalTeamColumn(
    entry: StandingsEntry?,
    seed: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        val logo = entry?.team?.logos?.firstOrNull()?.href.orEmpty()
        if (logo.isNotEmpty()) {
            AsyncImage(
                model = logo,
                contentDescription = entry?.team?.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = entry?.team?.abbreviation?.ifEmpty { "TBD" } ?: "TBD",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "#$seed",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BracketStageNode(
    label: String,
    subtitle: String,
    modifier: Modifier = Modifier.width(164.dp)
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun VerticalBracketConnector(
    pointDown: Boolean,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val leftX = w * 0.25f
        val rightX = w * 0.75f
        val midX = w * 0.5f
        val midY = h * 0.5f
        val stroke = 1.25.dp.toPx()

        if (pointDown) {
            drawLine(lineColor, Offset(leftX, 0f), Offset(leftX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(rightX, 0f), Offset(rightX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(leftX, midY), Offset(rightX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(midX, midY), Offset(midX, h), strokeWidth = stroke)
        } else {
            drawLine(lineColor, Offset(midX, 0f), Offset(midX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(leftX, midY), Offset(rightX, midY), strokeWidth = stroke)
            drawLine(lineColor, Offset(leftX, midY), Offset(leftX, h), strokeWidth = stroke)
            drawLine(lineColor, Offset(rightX, midY), Offset(rightX, h), strokeWidth = stroke)
        }
    }
}

@Composable
private fun VerticalStemConnector(
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.width(2.dp)) {
        val midX = size.width * 0.5f
        drawLine(
            color = lineColor,
            start = Offset(midX, 0f),
            end = Offset(midX, size.height),
            strokeWidth = 1.25.dp.toPx()
        )
    }
}

@Composable
fun NbaCupTrophyIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val goldLight = Color(0xFFDFC08E)
        val goldMid = Color(0xFFC9A46B)
        val goldDark = Color(0xFFAD874E)
        val cupBlack = Color(0xFF0D0D0D)

        // 1. Black hemispherical cup bowl at the top
        val bowlLeft = w * 0.14f
        val bowlRight = w * 0.86f
        val bowlTop = h * 0.03f
        val bowlHeight = h * 0.30f
        drawArc(
            color = cupBlack,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(bowlLeft, bowlTop - bowlHeight * 0.30f),
            size = Size(bowlRight - bowlLeft, bowlHeight * 1.48f)
        )

        // Subtle curved gold top rim of the cup
        drawArc(
            color = goldMid,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.11f, h * 0.02f),
            size = Size(w * 0.78f, h * 0.06f),
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
        )

        // 2. Left outer/inner gold prong assembly (tapering down to base)
        val leftWing = Path().apply {
            moveTo(w * 0.11f, h * 0.06f)
            lineTo(w * 0.23f, h * 0.04f)
            lineTo(w * 0.43f, h * 0.75f)
            lineTo(w * 0.28f, h * 0.75f)
            close()
        }
        drawPath(leftWing, color = goldMid)

        val leftWingShadow = Path().apply {
            moveTo(w * 0.23f, h * 0.04f)
            lineTo(w * 0.36f, h * 0.26f)
            lineTo(w * 0.45f, h * 0.75f)
            lineTo(w * 0.36f, h * 0.75f)
            close()
        }
        drawPath(leftWingShadow, color = goldDark)

        // 3. Right outer/inner gold prong assembly (mirrored)
        val rightWing = Path().apply {
            moveTo(w * 0.89f, h * 0.06f)
            lineTo(w * 0.77f, h * 0.04f)
            lineTo(w * 0.57f, h * 0.75f)
            lineTo(w * 0.72f, h * 0.75f)
            close()
        }
        drawPath(rightWing, color = goldMid)

        val rightWingHighlight = Path().apply {
            moveTo(w * 0.77f, h * 0.04f)
            lineTo(w * 0.64f, h * 0.26f)
            lineTo(w * 0.55f, h * 0.75f)
            lineTo(w * 0.64f, h * 0.75f)
            close()
        }
        drawPath(rightWingHighlight, color = goldLight)

        // 4. Center vertical tapered gold spine
        val centerSpineLeft = Path().apply {
            moveTo(w * 0.475f, h * 0.03f)
            lineTo(w * 0.50f, h * 0.03f)
            lineTo(w * 0.50f, h * 0.76f)
            lineTo(w * 0.465f, h * 0.76f)
            close()
        }
        drawPath(centerSpineLeft, color = goldLight)

        val centerSpineRight = Path().apply {
            moveTo(w * 0.50f, h * 0.03f)
            lineTo(w * 0.525f, h * 0.03f)
            lineTo(w * 0.535f, h * 0.76f)
            lineTo(w * 0.50f, h * 0.76f)
            close()
        }
        drawPath(centerSpineRight, color = goldDark)

        // 5. Tiered black & gold base
        // Top gold collar under prongs
        drawRoundRect(
            color = goldMid,
            topLeft = Offset(w * 0.24f, h * 0.745f),
            size = Size(w * 0.52f, h * 0.035f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        // Upper black tier
        drawRoundRect(
            color = cupBlack,
            topLeft = Offset(w * 0.19f, h * 0.775f),
            size = Size(w * 0.62f, h * 0.045f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        // Middle gold ring band
        drawRoundRect(
            color = goldLight,
            topLeft = Offset(w * 0.14f, h * 0.815f),
            size = Size(w * 0.72f, h * 0.024f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        // Main lower black pedestal
        drawRoundRect(
            color = cupBlack,
            topLeft = Offset(w * 0.12f, h * 0.835f),
            size = Size(w * 0.76f, h * 0.105f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        // Lower gold rim stripe
        drawRoundRect(
            color = goldMid,
            topLeft = Offset(w * 0.11f, h * 0.925f),
            size = Size(w * 0.78f, h * 0.025f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        // Bottom black footing
        drawRoundRect(
            color = cupBlack,
            topLeft = Offset(w * 0.11f, h * 0.945f),
            size = Size(w * 0.78f, h * 0.035f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
    }
}

@Composable
fun EastConferenceIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.46f

        val eastBlue = Color(0xFF1D428A)
        val silver = Color(0xFF9EA3AA)
        val ballOrange = Color(0xFFD45B22)
        val outlineDark = Color(0xFF111111)

        // Outer royal blue ring
        drawCircle(color = eastBlue, radius = r, center = Offset(cx, cy))
        drawCircle(
            color = outlineDark,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.09f)
        )
        // Silver accent ring + orange basketball center
        drawCircle(color = silver, radius = r * 0.84f, center = Offset(cx, cy))
        drawCircle(color = ballOrange, radius = r * 0.64f, center = Offset(cx, cy))

        // Basketball seam arcs
        drawArc(
            color = outlineDark,
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.82f, cy - r * 0.48f),
            size = Size(r * 0.65f, r * 0.96f),
            style = Stroke(width = r * 0.07f)
        )
        drawArc(
            color = outlineDark,
            startAngle = 125f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(cx + r * 0.17f, cy - r * 0.48f),
            size = Size(r * 0.65f, r * 0.96f),
            style = Stroke(width = r * 0.07f)
        )

        // Curved horizontal East blue banner across the middle
        val banner = Path().apply {
            moveTo(cx - r * 1.02f, cy - r * 0.24f)
            quadraticTo(cx, cy - r * 0.36f, cx + r * 1.02f, cy - r * 0.24f)
            lineTo(cx + r * 1.02f, cy + r * 0.24f)
            quadraticTo(cx, cy + r * 0.12f, cx - r * 1.02f, cy + r * 0.24f)
            close()
        }
        drawPath(banner, color = eastBlue)
        drawPath(banner, color = outlineDark, style = Stroke(width = r * 0.07f))

        // Bold white "E" glyph inside banner
        val exLeft = cx - r * 0.22f
        val exRight = cx + r * 0.22f
        val eyTop = cy - r * 0.18f
        val eyBot = cy + r * 0.10f
        val stroke = r * 0.10f
        drawLine(Color.White, Offset(exLeft, eyTop), Offset(exLeft, eyBot), strokeWidth = stroke, cap = StrokeCap.Square)
        drawLine(Color.White, Offset(exLeft, eyTop), Offset(exRight, eyTop), strokeWidth = stroke, cap = StrokeCap.Square)
        drawLine(Color.White, Offset(exLeft, (eyTop + eyBot) * 0.5f), Offset(exRight * 0.96f, (eyTop + eyBot) * 0.5f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Square)
        drawLine(Color.White, Offset(exLeft, eyBot), Offset(exRight, eyBot), strokeWidth = stroke, cap = StrokeCap.Square)
    }
}

@Composable
fun WestConferenceIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.46f

        val westRed = Color(0xFFC8102E)
        val goldTan = Color(0xFFC2A378)
        val ballOrange = Color(0xFFD45B22)
        val outlineDark = Color(0xFF111111)

        // Outer crimson ring
        drawCircle(color = westRed, radius = r, center = Offset(cx, cy))
        drawCircle(
            color = outlineDark,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.09f)
        )
        // Warm tan ring + orange basketball center
        drawCircle(color = goldTan, radius = r * 0.84f, center = Offset(cx, cy))
        drawCircle(color = ballOrange, radius = r * 0.64f, center = Offset(cx, cy))

        // Basketball seam arcs
        drawArc(
            color = outlineDark,
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.82f, cy - r * 0.48f),
            size = Size(r * 0.65f, r * 0.96f),
            style = Stroke(width = r * 0.07f)
        )
        drawArc(
            color = outlineDark,
            startAngle = 125f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(cx + r * 0.17f, cy - r * 0.48f),
            size = Size(r * 0.65f, r * 0.96f),
            style = Stroke(width = r * 0.07f)
        )

        // Hexagonal/diamond crimson West banner
        val banner = Path().apply {
            moveTo(cx - r * 1.02f, cy - r * 0.16f)
            lineTo(cx, cy - r * 0.36f)
            lineTo(cx + r * 1.02f, cy - r * 0.16f)
            lineTo(cx + r * 1.02f, cy + r * 0.16f)
            lineTo(cx, cy + r * 0.36f)
            lineTo(cx - r * 1.02f, cy + r * 0.16f)
            close()
        }
        drawPath(banner, color = westRed)
        drawPath(banner, color = outlineDark, style = Stroke(width = r * 0.07f))

        // Bold white "W" chevron inside banner
        val wPath = Path().apply {
            moveTo(cx - r * 0.32f, cy - r * 0.14f)
            lineTo(cx - r * 0.16f, cy + r * 0.14f)
            lineTo(cx, cy - r * 0.05f)
            lineTo(cx + r * 0.16f, cy + r * 0.14f)
            lineTo(cx + r * 0.32f, cy - r * 0.14f)
        }
        drawPath(
            path = wPath,
            color = Color.White,
            style = Stroke(width = r * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun PlayoffsBadgeIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val nbaBlue = Color(0xFF1D428A)
        val nbaRed = Color(0xFFC8102E)

        val clipShape = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, 0f, w, h),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
                )
            )
        }

        clipPath(clipShape) {
            // Left royal blue half
            drawRect(
                color = nbaBlue,
                topLeft = Offset.Zero,
                size = Size(w * 0.56f, h)
            )
            // Right crimson red half
            drawRect(
                color = nbaRed,
                topLeft = Offset(w * 0.52f, 0f),
                size = Size(w * 0.48f, h)
            )

            // Stylized white player silhouette + basketball
            drawCircle(
                color = Color.White,
                radius = w * 0.13f,
                center = Offset(w * 0.52f, h * 0.18f)
            )
            val bodyPath = Path().apply {
                moveTo(w * 0.32f, h * 0.34f)
                quadraticTo(w * 0.50f, h * 0.27f, w * 0.64f, h * 0.36f)
                lineTo(w * 0.62f, h * 0.56f)
                lineTo(w * 0.72f, h * 0.90f)
                lineTo(w * 0.57f, h * 0.92f)
                lineTo(w * 0.50f, h * 0.66f)
                lineTo(w * 0.34f, h * 0.92f)
                lineTo(w * 0.22f, h * 0.88f)
                lineTo(w * 0.36f, h * 0.56f)
                close()
            }
            drawPath(bodyPath, color = Color.White)

            // Basketball in player's hand
            drawCircle(
                color = Color.White,
                radius = w * 0.13f,
                center = Offset(w * 0.72f, h * 0.54f)
            )
        }
    }
}

@Composable
fun NbaChampionshipTrophyIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val goldBright = Color(0xFFF6E394)
        val goldMid = Color(0xFFD5A843)
        val goldDark = Color(0xFF8C671C)
        val goldDeep = Color(0xFF6B4D10)
        val silverLight = Color(0xFFE7EBEF)
        val silverDark = Color(0xFFB5BDC5)

        val baseBrush = Brush.horizontalGradient(
            colors = listOf(goldDark, goldBright, goldMid, goldDark),
            startX = w * 0.05f,
            endX = w * 0.95f
        )

        // 1. Tiered circular gold base (bottom)
        drawOval(
            brush = baseBrush,
            topLeft = Offset(w * 0.04f, h * 0.875f),
            size = Size(w * 0.92f, h * 0.115f)
        )
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(goldDeep, goldMid, goldBright, goldMid, goldDeep),
                startX = w * 0.04f,
                endX = w * 0.96f
            ),
            topLeft = Offset(w * 0.06f, h * 0.86f),
            size = Size(w * 0.88f, h * 0.095f)
        )
        drawOval(
            brush = baseBrush,
            topLeft = Offset(w * 0.12f, h * 0.83f),
            size = Size(w * 0.76f, h * 0.085f)
        )
        drawOval(
            color = goldBright.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.12f, h * 0.83f),
            size = Size(w * 0.76f, h * 0.042f),
            style = Stroke(width = w * 0.015f)
        )

        // 2. Slightly slanted tapered gold net column
        val colPath = Path().apply {
            moveTo(w * 0.28f, h * 0.36f)
            lineTo(w * 0.74f, h * 0.36f)
            lineTo(w * 0.56f, h * 0.86f)
            lineTo(w * 0.28f, h * 0.86f)
            close()
        }
        drawPath(
            path = colPath,
            brush = Brush.horizontalGradient(
                colors = listOf(goldDark, goldBright, goldMid, goldDark),
                startX = w * 0.28f,
                endX = w * 0.74f
            )
        )

        // Silver diamond net-mesh lines clipped inside the column
        clipPath(colPath) {
            val meshBrush = Brush.linearGradient(
                colors = listOf(silverDark, silverLight, silverDark)
            )
            val meshStroke = w * 0.018f
            val leftStart = w * 0.28f
            val rightEnd = w * 0.74f
            val topY = h * 0.38f
            val botY = h * 0.85f
            val cols = 4
            val rows = 4
            val stepX = (rightEnd - leftStart) / cols
            val stepY = (botY - topY) / rows
            for (r in 0 until rows) {
                val y0 = topY + r * stepY
                val y1 = y0 + stepY
                for (c in 0 until cols) {
                    val x0 = leftStart + c * stepX
                    val x1 = x0 + stepX
                    drawLine(meshBrush, Offset(x0, y0), Offset(x1, y1), strokeWidth = meshStroke)
                    drawLine(meshBrush, Offset(x1, y0), Offset(x0, y1), strokeWidth = meshStroke)
                }
            }
        }

        // Top elliptical gold rim of the net hoop
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(goldDark, goldBright, goldMid, goldDark),
                startX = w * 0.26f,
                endX = w * 0.76f
            ),
            topLeft = Offset(w * 0.26f, h * 0.34f),
            size = Size(w * 0.50f, h * 0.048f)
        )
        drawOval(
            color = goldDeep,
            topLeft = Offset(w * 0.26f, h * 0.34f),
            size = Size(w * 0.50f, h * 0.048f),
            style = Stroke(width = w * 0.012f)
        )

        // Short neck connecting column rim to basketball
        drawRoundRect(
            brush = baseBrush,
            topLeft = Offset(w * 0.52f, h * 0.315f),
            size = Size(w * 0.14f, h * 0.035f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )

        // 3. Golden basketball perched on top-right
        val ballRadius = w * 0.26f
        val ballCenter = Offset(w * 0.62f, h * 0.185f)
        val ballRect = Rect(
            left = ballCenter.x - ballRadius,
            top = ballCenter.y - ballRadius,
            right = ballCenter.x + ballRadius,
            bottom = ballCenter.y + ballRadius
        )
        val ballClip = Path().apply { addOval(ballRect) }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(goldBright, goldMid, goldDark),
                center = Offset(ballCenter.x - ballRadius * 0.25f, ballCenter.y - ballRadius * 0.25f),
                radius = ballRadius * 1.35f
            ),
            radius = ballRadius,
            center = ballCenter
        )

        // Crisp silver basketball seams clipped inside the ball
        clipPath(ballClip) {
            val seamStroke = w * 0.024f
            // Horizontal-ish equator arc
            drawArc(
                color = silverLight,
                startAngle = 160f,
                sweepAngle = 195f,
                useCenter = false,
                topLeft = Offset(ballCenter.x - ballRadius * 1.15f, ballCenter.y - ballRadius * 0.42f),
                size = Size(ballRadius * 2.2f, ballRadius * 0.92f),
                style = Stroke(width = seamStroke, cap = StrokeCap.Round)
            )
            // Vertical-ish meridian arc
            drawArc(
                color = silverLight,
                startAngle = -65f,
                sweepAngle = 155f,
                useCenter = false,
                topLeft = Offset(ballCenter.x - ballRadius * 0.20f, ballCenter.y - ballRadius * 1.05f),
                size = Size(ballRadius * 1.15f, ballRadius * 2.15f),
                style = Stroke(width = seamStroke, cap = StrokeCap.Round)
            )
            // Left curved panel seam
            drawArc(
                color = silverDark,
                startAngle = -55f,
                sweepAngle = 115f,
                useCenter = false,
                topLeft = Offset(ballCenter.x - ballRadius * 1.38f, ballCenter.y - ballRadius * 0.78f),
                size = Size(ballRadius * 1.15f, ballRadius * 1.56f),
                style = Stroke(width = seamStroke, cap = StrokeCap.Round)
            )
            // Right curved panel seam
            drawArc(
                color = silverLight,
                startAngle = 115f,
                sweepAngle = 125f,
                useCenter = false,
                topLeft = Offset(ballCenter.x + ballRadius * 0.28f, ballCenter.y - ballRadius * 0.85f),
                size = Size(ballRadius * 1.15f, ballRadius * 1.68f),
                style = Stroke(width = seamStroke, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun PlayoffBracketSection(
    conferences: List<ConferenceStandings>,
    modifier: Modifier = Modifier
) {
    val eastConf = conferences.find { it.name.contains("East", ignoreCase = true) }
        ?: conferences.getOrNull(0)
    val westConf = conferences.find { it.name.contains("West", ignoreCase = true) }
        ?: conferences.getOrNull(1)

    val westSeeds = sortStandingsEntries(westConf?.standings?.entries.orEmpty()).take(8)
    val eastSeeds = sortStandingsEntries(eastConf?.standings?.entries.orEmpty()).take(8)
    val lineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "PROJECTED FROM CURRENT STANDINGS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Top: WEST 1st Round -> Conf Semis -> West Finals
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WestConferenceIcon(modifier = Modifier.size(18.dp))
            Text(
                text = "WEST",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CupQuarterfinalCard(
                    topTeam = westSeeds.getOrNull(0),
                    topSeed = 1,
                    bottomTeam = westSeeds.getOrNull(7),
                    bottomSeed = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                CupQuarterfinalCard(
                    topTeam = westSeeds.getOrNull(3),
                    topSeed = 4,
                    bottomTeam = westSeeds.getOrNull(4),
                    bottomSeed = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                VerticalStemConnector(
                    lineColor = lineColor,
                    modifier = Modifier.height(14.dp)
                )
                BracketStageNode(
                    label = "WCSF 1",
                    subtitle = "1/8 vs 4/5",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CupQuarterfinalCard(
                    topTeam = westSeeds.getOrNull(2),
                    topSeed = 3,
                    bottomTeam = westSeeds.getOrNull(5),
                    bottomSeed = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                CupQuarterfinalCard(
                    topTeam = westSeeds.getOrNull(1),
                    topSeed = 2,
                    bottomTeam = westSeeds.getOrNull(6),
                    bottomSeed = 7,
                    modifier = Modifier.fillMaxWidth()
                )
                VerticalStemConnector(
                    lineColor = lineColor,
                    modifier = Modifier.height(14.dp)
                )
                BracketStageNode(
                    label = "WCSF 2",
                    subtitle = "3/6 vs 2/7",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        VerticalBracketConnector(
            pointDown = true,
            lineColor = lineColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        )

        BracketStageNode(
            label = "WEST FINALS",
            subtitle = "WCSF 1 vs WCSF 2"
        )

        VerticalStemConnector(
            lineColor = lineColor,
            modifier = Modifier.height(16.dp)
        )

        // Center: NBA Finals + Custom Larry O'Brien Championship Trophy
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = Color(0xFFD5A843).copy(alpha = 0.65f),
                    shape = MaterialTheme.shapes.medium
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "NBA FINALS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BracketEmptyNode(label = "WEST\nCHAMP")
                NbaChampionshipTrophyIcon(
                    modifier = Modifier.size(width = 52.dp, height = 80.dp)
                )
                BracketEmptyNode(label = "EAST\nCHAMP")
            }
        }

        VerticalStemConnector(
            lineColor = lineColor,
            modifier = Modifier.height(16.dp)
        )

        // Bottom: East Finals <- Conf Semis <- EAST 1st Round (mirrored upward)
        BracketStageNode(
            label = "EAST FINALS",
            subtitle = "ECSF 1 vs ECSF 2"
        )

        VerticalBracketConnector(
            pointDown = false,
            lineColor = lineColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BracketStageNode(
                    label = "ECSF 1",
                    subtitle = "1/8 vs 4/5",
                    modifier = Modifier.fillMaxWidth()
                )
                VerticalStemConnector(
                    lineColor = lineColor,
                    modifier = Modifier.height(14.dp)
                )
                CupQuarterfinalCard(
                    topTeam = eastSeeds.getOrNull(0),
                    topSeed = 1,
                    bottomTeam = eastSeeds.getOrNull(7),
                    bottomSeed = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                CupQuarterfinalCard(
                    topTeam = eastSeeds.getOrNull(3),
                    topSeed = 4,
                    bottomTeam = eastSeeds.getOrNull(4),
                    bottomSeed = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BracketStageNode(
                    label = "ECSF 2",
                    subtitle = "3/6 vs 2/7",
                    modifier = Modifier.fillMaxWidth()
                )
                VerticalStemConnector(
                    lineColor = lineColor,
                    modifier = Modifier.height(14.dp)
                )
                CupQuarterfinalCard(
                    topTeam = eastSeeds.getOrNull(2),
                    topSeed = 3,
                    bottomTeam = eastSeeds.getOrNull(5),
                    bottomSeed = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                CupQuarterfinalCard(
                    topTeam = eastSeeds.getOrNull(1),
                    topSeed = 2,
                    bottomTeam = eastSeeds.getOrNull(6),
                    bottomSeed = 7,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EastConferenceIcon(modifier = Modifier.size(18.dp))
            Text(
                text = "EAST",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BracketEmptyNode(label: String) {
    Box(
        modifier = Modifier
            .width(60.dp)
            .height(48.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.small
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BracketsPreview() {
    fun entry(abbr: String, seed: Int, winPct: Double) = StandingsEntry(
        team = StandingsTeam(id = "$abbr$seed", displayName = abbr, abbreviation = abbr),
        stats = listOf(
            StandingsStat("playoffSeed", "$seed", seed.toDouble()),
            StandingsStat("winPercent", "$winPct", winPct),
            StandingsStat("pointDifferential", "+12", 12.0),
            StandingsStat("wins", "3", 3.0)
        )
    )

    val east = ConferenceStandings(
        name = "Eastern Conference",
        standings = StandingsGroup(
            entries = listOf(
                entry("DET", 1, 0.75), entry("ATL", 2, 0.70), entry("PHI", 3, 0.68), entry("BOS", 4, 0.65),
                entry("NYK", 5, 0.60), entry("CLE", 6, 0.58), entry("ORL", 7, 0.55), entry("MIA", 8, 0.52)
            )
        ),
        children = listOf(
            ConferenceStandings("Group A", StandingsGroup(listOf(entry("DET", 1, 0.75), entry("BOS", 2, 0.75)))),
            ConferenceStandings("Group B", StandingsGroup(listOf(entry("ATL", 1, 0.75)))),
            ConferenceStandings("Group C", StandingsGroup(listOf(entry("PHI", 1, 0.75))))
        )
    )
    val west = ConferenceStandings(
        name = "Western Conference",
        standings = StandingsGroup(
            entries = listOf(
                entry("DAL", 1, 0.78), entry("POR", 2, 0.72), entry("MEM", 3, 0.69), entry("SAS", 4, 0.66),
                entry("OKC", 5, 0.62), entry("DEN", 6, 0.59), entry("LAL", 7, 0.56), entry("GSW", 8, 0.53)
            )
        ),
        children = listOf(
            ConferenceStandings("Group A", StandingsGroup(listOf(entry("DAL", 1, 0.75), entry("SAS", 2, 0.75)))),
            ConferenceStandings("Group B", StandingsGroup(listOf(entry("POR", 1, 0.75)))),
            ConferenceStandings("Group C", StandingsGroup(listOf(entry("MEM", 1, 0.75))))
        )
    )

    BasketbolTheme {
        Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            NbaCupBracketSection(cupConferences = listOf(east, west))
            PlayoffBracketSection(conferences = listOf(east, west))
        }
    }
}
