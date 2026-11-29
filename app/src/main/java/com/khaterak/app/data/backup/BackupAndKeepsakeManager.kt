package com.khaterak.app.data.backup

import android.content.Context
import android.content.Intent
import android.graphics.*
import androidx.core.content.FileProvider
import com.khaterak.app.core.calendar.JalaliDate
import com.khaterak.app.data.local.entity.JournalEntryEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object BackupAndKeepsakeManager {

    /**
     * خروجی گرفتن از کل خاطرات به صورت فایل JSON آفلاین و اشتراک‌گذاری
     */
    fun exportBackupJson(context: Context, entries: List<JournalEntryEntity>): File {
        val jsonArray = JSONArray()
        entries.forEach { entry ->
            val obj = JSONObject().apply {
                put("title", entry.title)
                put("content", entry.content)
                put("timestamp", entry.timestamp)
                put("jalaliYear", entry.jalaliYear)
                put("jalaliMonth", entry.jalaliMonth)
                put("jalaliDay", entry.jalaliDay)
                put("mood", entry.mood)
                put("tagsCsv", entry.tagsCsv)
                put("photoUrisCsv", entry.photoUrisCsv)
                put("locationLabel", entry.locationLabel ?: "")
            }
            jsonArray.put(obj)
        }
        val root = JSONObject().apply {
            put("app", "Khaterak")
            put("version", 2)
            put("exportedAt", System.currentTimeMillis())
            put("entries", jsonArray)
        }

        val backupDir = File(context.filesDir, "backups").apply { mkdirs() }
        val file = File(backupDir, "khaterak_backup_${System.currentTimeMillis()}.json")
        file.writeText(root.toString(2), Charsets.UTF_8)
        return file
    }

    fun parseBackupJson(jsonString: String): List<JournalEntryEntity> {
        val root = JSONObject(jsonString)
        val arr = root.getJSONArray("entries")
        val list = mutableListOf<JournalEntryEntity>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                JournalEntryEntity(
                    title = obj.optString("title", ""),
                    content = obj.optString("content", ""),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                    jalaliYear = obj.optInt("jalaliYear", 1405),
                    jalaliMonth = obj.optInt("jalaliMonth", 1),
                    jalaliDay = obj.optInt("jalaliDay", 1),
                    mood = obj.optString("mood", "آرام"),
                    tagsCsv = obj.optString("tagsCsv", ""),
                    photoUrisCsv = obj.optString("photoUrisCsv", ""),
                    locationLabel = obj.optString("locationLabel", "").takeIf { it.isNotEmpty() }
                )
            )
        }
        return list
    }

    /**
     * تبدیل یک خاطره به کارت پوستر یادگاری (تصویر PNG) و باز کردن پنجره اشتراک‌گذاری
     */
    fun shareEntryAsKeepsakeImage(context: Context, entry: JournalEntryEntity) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // پس‌زمینه کاهی گرم با گرادیان لطیف
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#F6EBDD"), Color.parseColor("#E5D1B3")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // کادر شیشه‌ای داخلی
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E6FFFDF9")
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = Color.parseColor("#9C5A25")
        }
        val rect = RectF(70f, 90f, width - 70f, height - 90f)
        canvas.drawRoundRect(rect, 48f, 48f, cardPaint)
        canvas.drawRoundRect(rect, 48f, 48f, borderPaint)

        // تاریخ شمسی
        val dateText = "${JalaliDate.toPersianDigits(entry.jalaliDay)} ${JalaliDate.getMonthName(entry.jalaliMonth)} ${JalaliDate.toPersianDigits(entry.jalaliYear)}"
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9C5A25")
            textSize = 40f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(dateText, width - 130f, 190f, datePaint)

        // عنوان
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#241E1A")
            textSize = 52f
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
        }
        var currentY = 290f
        if (entry.title.isNotBlank()) {
            canvas.drawText(entry.title.take(36), width - 130f, currentY, titlePaint)
            currentY += 90f
        }

        // متن خاطره (خط‌بندی ساده)
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#382F29")
            textSize = 42f
            textAlign = Paint.Align.RIGHT
        }
        val words = entry.content.split(" ")
        var line = ""
        for (word in words) {
            val testLine = if (line.isEmpty()) word else "$line $word"
            if (bodyPaint.measureText(testLine) > (width - 260f)) {
                canvas.drawText(line, width - 130f, currentY, bodyPaint)
                currentY += 68f
                line = word
                if (currentY > height - 240f) break
            } else {
                line = testLine
            }
        }
        if (line.isNotEmpty() && currentY <= height - 220f) {
            canvas.drawText(line, width - 130f, currentY, bodyPaint)
        }

        // امضای پایین کارت
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7A685A")
            textSize = 34f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ثبت‌شده در دفترچه خاطرک • حس و حال: ${entry.mood}", width / 2f, height - 140f, footerPaint)

        val dir = File(context.cacheDir, "keepsakes").apply { mkdirs() }
        val file = File(dir, "khaterak_card_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری کارت یادگاری"))
    }
}
