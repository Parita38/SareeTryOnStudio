package com.example.sareesstudio.utils

import android.app.Activity
import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

class FileUtils {
    companion object{

        fun getFileFromUri(activity: Activity,uri: Uri): File? {
            val context = activity
            val contentResolver: ContentResolver = context.contentResolver

            // Check if URI is a document URI (Android 4.4+)
            if (DocumentsContract.isDocumentUri(context, uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                val split = docId.split(":")
                val type = split[0]

                // Check for "primary" (external storage)
                if ("primary" == type) {
                    val filePath = Environment.getExternalStorageDirectory().toString() + "/" + split[1]
                    return File(filePath)
                }
                // Handle non-primary URIs here (e.g., for cloud providers)
                return null
            } else if ("content" == uri.scheme) {
                // For content URIs (e.g., MediaStore or FileProvider URIs)
                return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // On Android 10 and above (Scoped Storage)
                    getFileFromContentUri(context, uri)
                } else {
                    // For Android 9 and below, you can directly query the file path from content provider
                    getRealPathFromURI(context, uri)
                }
            } else if ("file" == uri.scheme) {
                // For file URIs (direct file paths)
                return File(uri.path)
            }
            return null
        }

        // For Android 10 (API 29) and above, use ContentResolver to open an InputStream
        fun getFileFromContentUri(context: Activity, uri: Uri): File? {
            val contentResolver = context.contentResolver
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val file = File(context.cacheDir, "temp_file")

            try {
                val outputStream: OutputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }

            return file
        }

        // For Android 9 and below, you can directly access the file path using the MediaStore
        fun getRealPathFromURI(context: Activity, uri: Uri): File? {
            val projection = arrayOf(MediaStore.Images.Media.DATA)
            val cursor: Cursor? = context.contentResolver.query(uri, projection, null, null, null)

            cursor?.use {
                val columnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                if (it.moveToFirst()) {
                    val filePath = it.getString(columnIndex)
                    return File(filePath)
                }
            }
            return null
        }
    }
}