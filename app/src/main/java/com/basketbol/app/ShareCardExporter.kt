package com.basketbol.app

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ShareCardExporter {

    fun shareGameScoreCard(
        context: Context,
        awayAbbr: String,
        homeAbbr: String,
        awayScore: String,
        homeScore: String,
        statusLabel: String,
        quarterScores: TeamQuarterScores,
        awayLeaderLine: String = "",
        homeLeaderLine: String = ""
    ) {
        val width = 1080
        val height = 740
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val (awayColorCompose, homeColorCompose) = resolveMatchupColors(awayAbbr, homeAbbr)
        val awayColor = awayColorCompose.toArgb()
        val homeColor = homeColorCompose.toArgb()

        // Rich dark gradient backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFF0E1015.toInt(), 0xFF171A22.toInt(), 0xFF0E1015.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Top dual team accent strip
        val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        stripPaint.color = awayColor
        canvas.drawRect(0f, 0f, width / 2f, 14f, stripPaint)
        stripPaint.color = homeColor
        canvas.drawRect(width / 2f, 0f, width.toFloat(), 14f, stripPaint)

        // Inner card container
        val cardRect = RectF(48f, 48f, width - 48f, height - 48f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1A1D26.toInt() }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2D313F.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(cardRect, 40f, 40f, cardPaint)
        canvas.drawRoundRect(cardRect, 40f, 40f, borderPaint)

        // Status pill
        val pillText = statusLabel.ifBlank { "FINAL" }.uppercase()
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA5ACB9.toInt()
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(pillText, width / 2f, 126f, labelPaint)

        // Team abbreviations & scores
        val awayNum = awayScore.toIntOrNull() ?: 0
        val homeNum = homeScore.toIntOrNull() ?: 0

        val teamAbbrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 120f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        // Away side
        teamAbbrPaint.color = awayColor
        canvas.drawText(awayAbbr.ifBlank { "AWY" }, 280f, 224f, teamAbbrPaint)
        scorePaint.color = if (awayNum >= homeNum) 0xFFFFFFFF.toInt() else 0xFF8C93A3.toInt()
        canvas.drawText(awayScore, 280f, 355f, scorePaint)

        // Dash
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF565D6E.toInt()
            textSize = 68f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("–", width / 2f, 336f, dashPaint)

        // Home side
        teamAbbrPaint.color = homeColor
        canvas.drawText(homeAbbr.ifBlank { "HME" }, width - 280f, 224f, teamAbbrPaint)
        scorePaint.color = if (homeNum >= awayNum) 0xFFFFFFFF.toInt() else 0xFF8C93A3.toInt()
        canvas.drawText(homeScore, width - 280f, 355f, scorePaint)

        // Quarter breakdown bar if available
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD0D5DF.toInt()
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        var nextY = 435f
        if (quarterScores.isAvailable) {
            val awayLine = "$awayAbbr: " + quarterScores.awayPeriods.joinToString("  •  ")
            val homeLine = "$homeAbbr: " + quarterScores.homePeriods.joinToString("  •  ")
            canvas.drawText(awayLine, width / 2f, nextY, subPaint)
            canvas.drawText(homeLine, width / 2f, nextY + 42f, subPaint)
            nextY += 105f
        }

        // Top performers if provided
        val leaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9AA2B2.toInt()
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }
        if (awayLeaderLine.isNotBlank()) {
            canvas.drawText(awayLeaderLine, width / 2f, nextY, leaderPaint)
            nextY += 38f
        }
        if (homeLeaderLine.isNotBlank()) {
            canvas.drawText(homeLeaderLine, width / 2f, nextY, leaderPaint)
        }

        // Branding footer
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF6B7280.toInt()
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("HOOPLIVE • NBA LIVE SCORES & STATS", width / 2f, height - 84f, brandPaint)

        shareBitmap(
            context = context,
            bitmap = bitmap,
            fileName = "hooplive_game_${awayAbbr}_${homeAbbr}.png",
            shareText = "$awayAbbr $awayScore - $homeScore $homeAbbr ($pillText) • Shared via HoopLive"
        )
    }

    fun sharePlayerStatCard(
        context: Context,
        details: PlayerProfileDetails
    ) {
        val width = 1080
        val height = 740
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val accentColor = if (details.teamAbbr.isNotBlank()) {
            getTeamColorPalette(details.teamAbbr).primary.toArgb()
        } else {
            0xFFFF6B00.toInt()
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFF0E1015.toInt(), 0xFF181C26.toInt(), 0xFF0E1015.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawRect(0f, 0f, width.toFloat(), 14f, stripPaint)

        val cardRect = RectF(48f, 48f, width - 48f, height - 48f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1A1D26.toInt() }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2D313F.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(cardRect, 40f, 40f, cardPaint)
        canvas.drawRoundRect(cardRect, 40f, 40f, borderPaint)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 62f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA5ACB9.toInt()
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(details.displayName, width / 2f, 160f, namePaint)
        val meta = listOfNotNull(
            details.teamName.ifBlank { details.teamAbbr }.takeIf { it.isNotBlank() },
            details.jersey.takeIf { it.isNotBlank() }?.let { "#$it" },
            details.positionDisplay.ifBlank { details.positionAbbr }.takeIf { it.isNotBlank() }
        ).joinToString("  •  ")
        canvas.drawText(meta, width / 2f, 212f, metaPaint)

        val seasonHdr = details.seasonLabel.ifBlank { "2026–27 NBA Season Stats" }
        canvas.drawText(seasonHdr.uppercase(), width / 2f, 272f, subPaint)

        // Headline stats tiles (4 boxes)
        val tiles = details.headlineStats.take(4).ifEmpty {
            details.seasonVsCareer.filter { it.label in setOf("PTS", "REB", "AST", "FG%") }.map {
                PlayerHeadlineStat(it.label, it.seasonValue)
            }
        }
        if (tiles.isNotEmpty()) {
            val boxW = 210f
            val gap = 22f
            val totalW = tiles.size * boxW + (tiles.size - 1) * gap
            var startX = (width - totalW) / 2f
            val boxTop = 310f
            val boxBottom = 470f

            val tileBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF11141B.toInt() }
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 54f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF9AA2B2.toInt()
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val rankPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }

            tiles.forEach { st ->
                val rect = RectF(startX, boxTop, startX + boxW, boxBottom)
                canvas.drawRoundRect(rect, 24f, 24f, tileBg)
                canvas.drawRoundRect(rect, 24f, 24f, borderPaint)
                val cx = startX + boxW / 2f
                canvas.drawText(st.label, cx, boxTop + 44f, lblPaint)
                canvas.drawText(st.value, cx, boxTop + 110f, valPaint)
                if (st.rank.isNotBlank()) {
                    canvas.drawText(st.rank, cx, boxTop + 144f, rankPaint)
                }
                startX += boxW + gap
            }
        }

        // Career milestones line
        val milestoneText = details.careerMilestones.take(4).joinToString("  •  ") { "${it.first}: ${it.second}" }
        if (milestoneText.isNotBlank()) {
            canvas.drawText(milestoneText, width / 2f, 555f, subPaint)
        }

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF6B7280.toInt()
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("HOOPLIVE • NBA PLAYER STATS & PROFILES", width / 2f, height - 84f, brandPaint)

        val summaryStats = tiles.joinToString(" • ") { "${it.value} ${it.label}" }
        shareBitmap(
            context = context,
            bitmap = bitmap,
            fileName = "hooplive_player_${details.id.ifBlank { "card" }}.png",
            shareText = "${details.displayName} ($summaryStats) • Shared via HoopLive"
        )
    }

    private fun shareBitmap(
        context: Context,
        bitmap: Bitmap,
        fileName: String,
        shareText: String
    ) {
        runCatching {
            val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share HoopLive Card"))
        }
    }
}
