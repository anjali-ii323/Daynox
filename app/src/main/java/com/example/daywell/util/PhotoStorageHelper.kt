package com.example.daywell.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PhotoStorageHelper {

    suspend fun saveProofPhoto(
        context: Context,
        sourceUri: Uri,
        activityId: Int,
        dateStr: String
    ): String? = withContext(Dispatchers.IO + NonCancellable) {
        try {
            val proofsDir = File(context.filesDir, "proofs")
            if (!proofsDir.exists()) {
                proofsDir.mkdirs()
            }

            val filename = "proof_${activityId}_${dateStr}_${UUID.randomUUID().toString().take(8)}.jpg"
            val destFile = File(proofsDir, filename)

            val copiedBytes = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    val bytes = input.copyTo(output)
                    output.flush()
                    try {
                        output.fd.sync()
                    } catch (_: Exception) {
                    }
                    bytes
                }
            } ?: 0L

            if (copiedBytes <= 0L || !destFile.exists() || destFile.length() <= 0L) {
                if (destFile.exists()) destFile.delete()
                null
            } else {
                destFile.absolutePath
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteProofPhoto(filePath: String) {
        try {
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun findLatestProofPhoto(
        context: Context,
        activityId: Int,
        dateStr: String
    ): String? {
        return try {
            val proofsDir = File(context.filesDir, "proofs")
            if (!proofsDir.exists()) return null
            val prefix = "proof_${activityId}_${dateStr}_"
            proofsDir.listFiles { _, name ->
                name.startsWith(prefix) && name.endsWith(".jpg")
            }
                ?.filter { it.isFile && it.length() > 0L }
                ?.maxByOrNull { it.lastModified() }
                ?.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deleteAllProofPhotosForDate(
        context: Context,
        activityId: Int,
        dateStr: String
    ) {
        try {
            val proofsDir = File(context.filesDir, "proofs")
            if (!proofsDir.exists()) return
            val prefix = "proof_${activityId}_${dateStr}_"
            proofsDir.listFiles { _, name ->
                name.startsWith(prefix) && name.endsWith(".jpg")
            }?.forEach { file ->
                if (file.exists()) file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
