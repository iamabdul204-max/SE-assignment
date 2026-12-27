package com.example.genuinecheck

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.InputStream

object FileUtils {
    fun getFileName(context: Context, uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        result = it.getString(index)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if ((cut != -1) && (result != null)) {
                result = result.substring(cut + 1)
            }
        }
        return result ?: "document"
    }

    fun prepareFilePart(context: Context, partName: String, fileUri: Uri): MultipartBody.Part? {
        val contentResolver = context.contentResolver
        val fileName = getFileName(context, fileUri)
        val mimeType = contentResolver.getType(fileUri) ?: "application/octet-stream"

        val inputStream: InputStream? = contentResolver.openInputStream(fileUri)
        val bytes = inputStream?.readBytes() ?: return null
        inputStream.close()

        val requestFile = RequestBody.create(MediaType.parse(mimeType), bytes)
        return MultipartBody.Part.createFormData(partName, fileName, requestFile)
    }

    fun createPartFromString(value: String): RequestBody {
        return RequestBody.create(MediaType.parse("text/plain"), value)
    }
}
