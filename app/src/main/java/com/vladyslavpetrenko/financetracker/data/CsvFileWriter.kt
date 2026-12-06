package com.vladyslavpetrenko.financetracker.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class CsvFileWriter(private val context: Context) {

    suspend fun write(uri: Uri, content: String) {
        withContext(Dispatchers.IO) {
            val stream = context.contentResolver.openOutputStream(uri)
                ?: throw IOException("Cannot open file")
            stream.use {
                it.write(("\uFEFF" + content).toByteArray())
            }
        }
    }
}