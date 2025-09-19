package com.alqiran.pdfdemo

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import androidx.core.graphics.scale
import androidx.core.graphics.withTranslation
import java.lang.Exception

fun generatePDf(
    userName: String,
    age: String,
    universityName: String,
    yearOfStudy: String,
    context: Context,
    uri: Uri
): Boolean {
    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(600, 600, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas = page.canvas

    val image = BitmapFactory.decodeResource(context.resources, R.drawable.id_card)
    val scaledImage = image.scale(240, 120, false)
    canvas.drawBitmap(scaledImage, (pageInfo.pageWidth - 240) / 2f, 80f, null)


    var yPos = 260f
    val textPaint = TextPaint().apply {
        textSize = 16f
        color = Color.BLACK
    }

//    canvas.drawText("Name: $userName", 80f, yPos, textPaint)
//    yPos += 30f
//    canvas.drawText("Age: $age", 80f, yPos, textPaint)
//    yPos += 30f
//    canvas.drawText("University Name: $universityName", 80f, yPos, textPaint)
//    yPos += 30f
//    canvas.drawText("Year of Study: $yearOfStudy", 80f, yPos, textPaint)

    yPos += drawMultiLineText(canvas, "Name $userName", 30f, yPos, textPaint)
    yPos += 30
    yPos += drawMultiLineText(canvas, "Age $age", 30f, yPos, textPaint)
    yPos += 30
    yPos += drawMultiLineText(canvas, "University Name $universityName", 30f, yPos, textPaint)
    yPos += 30
    drawMultiLineText(canvas, "Year of Study $yearOfStudy", 30f, yPos, textPaint)

    canvas.drawRoundRect(
        20f,
        20f,
        pageInfo.pageWidth - 20f,
        pageInfo.pageHeight - 20f,
        25f,
        25f,
        Paint().apply {
            style = Paint.Style.STROKE
            color = Color.BLACK
            strokeWidth = 4f
        }
    )

    pdfDocument.finishPage(page)

    return try {
        context.contentResolver.openOutputStream(uri)?.use {
            pdfDocument.writeTo(it)
        }
        true
    } catch (e: Exception) {
        Log.e("Error", e.toString())
        false
    }
}

fun drawMultiLineText(canvas: Canvas, text: String, x: Float, y: Float, textPaint: TextPaint): Int {
    val maxWidth = 440
    val staticLayout = StaticLayout.Builder
        .obtain(text, 0, text.length, textPaint, maxWidth)
        .build()

    canvas.withTranslation(x, y) {
        staticLayout.draw(this)
    }
    return staticLayout.height

}