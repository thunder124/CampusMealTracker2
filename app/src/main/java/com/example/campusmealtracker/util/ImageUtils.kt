package com.example.campusmealtracker.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object ImageUtils {
    fun copyUriToInternal(context: Context, uri: Uri): String? {
        return try {
            val fileName = "meal_photo_${UUID.randomUUID()}.jpg"
            val file = File(context.filesDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
