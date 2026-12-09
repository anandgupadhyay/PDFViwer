package com.example.digipdfviewer.presentation.ui.common

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

fun getFileSize(
    context: Context,
    uri: Uri
): Long {

    var size = 0L

    context.contentResolver
        .query(
            uri,
            arrayOf(
                OpenableColumns.SIZE
            ),
            null,
            null,
            null
        )
        ?.use { cursor ->

            if (cursor.moveToFirst()) {

                val index =
                    cursor.getColumnIndex(
                        OpenableColumns.SIZE
                    )

                if (index >= 0 && !cursor.isNull(index)) {
                    size =
                        cursor.getLong(index)
                }
            }
        }

    return size
}