package com.example.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object RecordCardSharer {
  fun shareRecordCard(
    context: Context,
    playerName: String,
    modeLabel: String,
    score: Int,
    bestScore: Int,
    linesCleared: Int,
    bestCombo: Int,
    isNewRecord: Boolean,
  ) {
    val bmp =
      createRecordBitmap(
        playerName = playerName,
        modeLabel = modeLabel,
        score = score,
        bestScore = bestScore,
        linesCleared = linesCleared,
        bestCombo = bestCombo,
        isNewRecord = isNewRecord,
      )
    val shareDir = File(context.cacheDir, "share").apply { mkdirs() }
    val outFile = File(shareDir, "block_blast_record.png")
    FileOutputStream(outFile).use { stream ->
      bmp.compress(Bitmap.CompressFormat.PNG, 95, stream)
    }
    bmp.recycle()

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val shareText =
      if (isNewRecord) {
        "¡Nuevo récord en Block Blast! $score pts en $modeLabel ($linesCleared líneas). ¿Puedes superarme?"
      } else {
        "Hice $score pts en Block Blast ($modeLabel). ¡Mi mejor récord es $bestScore!"
      }

    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, shareText)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(intent, "Compartir tarjeta de récord"))
  }

  private fun createRecordBitmap(
    playerName: String,
    modeLabel: String,
    score: Int,
    bestScore: Int,
    linesCleared: Int,
    bestCombo: Int,
    isNewRecord: Boolean,
  ): Bitmap {
    val w = 1080
    val h = 1350
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    // Night gradient background
    val bgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          LinearGradient(
            0f,
            0f,
            w.toFloat(),
            h.toFloat(),
            intArrayOf(
              Color.parseColor("#0B1026"),
              Color.parseColor("#18163A"),
              Color.parseColor("#0D1B2A"),
            ),
            null,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    // Decorative glowing block mosaic along the top
    val blockColors =
      intArrayOf(
        Color.parseColor("#00E5FF"),
        Color.parseColor("#FFB703"),
        Color.parseColor("#7B2CBF"),
        Color.parseColor("#2EC4B6"),
        Color.parseColor("#FF4D6D"),
      )
    val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    for (i in 0 until 8) {
      tilePaint.color = blockColors[i % blockColors.size]
      tilePaint.alpha = 180
      val left = 84f + i * 116f
      val rect = RectF(left, 82f, left + 96f, 178f)
      canvas.drawRoundRect(rect, 22f, 22f, tilePaint)
    }

    // Outer card frame
    val cardRect = RectF(64f, 220f, w - 64f, h - 120f)
    val cardPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#141B38")
      }
    canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

    val borderPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = if (isNewRecord) Color.parseColor("#FFB703") else Color.parseColor("#00E5FF")
      }
    canvas.drawRoundRect(cardRect, 48f, 48f, borderPaint)

    val titlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 72f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText("BLOCK BLAST", w / 2f, 345f, titlePaint)

    val subPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00E5FF")
        textSize = 40f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(modeLabel.uppercase(), w / 2f, 412f, subPaint)

    val playerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B8C5E8")
        textSize = 44f
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(playerName.take(26), w / 2f, 492f, playerPaint)

    if (isNewRecord) {
      val badgeRect = RectF(w / 2f - 240f, 534f, w / 2f + 240f, 610f)
      val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFB703") }
      canvas.drawRoundRect(badgeRect, 24f, 24f, badgePaint)
      val badgeText =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#0B1026")
          textSize = 36f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
          textAlign = Paint.Align.CENTER
        }
      canvas.drawText("¡NUEVO RÉCORD!", w / 2f, 585f, badgeText)
    }

    val scorePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFB703")
        textSize = 168f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(score.toString(), w / 2f, 795f, scorePaint)

    val ptsLabelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3C8")
        textSize = 34f
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText("PUNTOS", w / 2f, 845f, ptsLabelPaint)

    // Bottom 3 metric pills inside card
    val metrics =
      listOf(
        Triple("MEJOR", bestScore.toString(), "#00E5FF"),
        Triple("LÍNEAS", linesCleared.toString(), "#2EC4B6"),
        Triple("COMBO", "x$bestCombo", "#FF4D6D"),
      )
    val pillW = 264f
    val startX = 114f
    metrics.forEachIndexed { idx, (label, value, hex) ->
      val x = startX + idx * (pillW + 30f)
      val pillRect = RectF(x, 930f, x + pillW, 1110f)
      val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F1530") }
      canvas.drawRoundRect(pillRect, 28f, 28f, pillBg)

      val valPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor(hex)
          textSize = 54f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
          textAlign = Paint.Align.CENTER
        }
      canvas.drawText(value, x + pillW / 2f, 1020f, valPaint)

      val lblPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#94A3C8")
          textSize = 28f
          textAlign = Paint.Align.CENTER
        }
      canvas.drawText(label, x + pillW / 2f, 1072f, lblPaint)
    }

    val footerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6D7CA8")
        textSize = 30f
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText("¿Puedes superar esta puntuación?", w / 2f, h - 52f, footerPaint)

    return bmp
  }
}
