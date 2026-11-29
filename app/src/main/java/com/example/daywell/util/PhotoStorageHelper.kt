package com.example.daywell.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PhotoStorageHelper {

    fun saveProofPhoto(context: Context, sourceUri: Uri, activityId: Int, dateStr: String): String? {
        return try {
            val proofsDir = File(context.filesDir, "proofs")
            if (!proofsDir.exists()) {
                proofsDir.mkdirs()
            }

            val filename = "proof_${activityId}_${dateStr}_${UUID.randomUUID().toString().take(8)}.jpg"
            val destFile = File(proofsDir, filename)

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }

            destFile.absolutePath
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
}

