package com.example.services

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object MediaAndExportHelper {

  fun copyPhotoToPrivateStorage(context: Context, sourceUri: Uri): String? {
    return runCatching {
        val dir = File(context.filesDir, "progress_photos").apply { mkdirs() }
        val target = File(dir, "kinetic_progress_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
          FileOutputStream(target).use { output -> input.copyTo(output) }
        }
        if (target.exists() && target.length() > 0) target.absolutePath else null
      }
      .getOrNull()
  }

  fun writeCsvToUri(context: Context, uri: Uri, csvContent: String): Boolean {
    return runCatching {
        context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
          writer.write(csvContent)
        }
        true
      }
      .getOrDefault(false)
  }
}
