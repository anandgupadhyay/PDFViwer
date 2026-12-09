package com.example.digipdfviewer.presentation.ui.view

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

private const val OPEN_PDF_DOCUMENTS_PREFS =
    "open_pdf_documents_preferences"

private const val OPEN_PDF_DOCUMENTS_KEY =
    "open_pdf_documents"

private const val KEY_URI =
    "uri"

private const val KEY_TITLE =
    "title"


/**
 * ------------------------------------------------------------
 * SAVE OPEN PDF DOCUMENTS
 * ------------------------------------------------------------
 */
fun saveOpenPdfDocuments(
    context: Context,
    documents: List<OpenPdfDocument>
) {

    val jsonArray = JSONArray()

    documents.forEach { document ->

        val jsonObject = JSONObject().apply {

            put(
                KEY_URI,
                document.uri.toString()
            )

            put(
                KEY_TITLE,
                document.title
            )
        }

        jsonArray.put(jsonObject)
    }

    context
        .getSharedPreferences(
            OPEN_PDF_DOCUMENTS_PREFS,
            Context.MODE_PRIVATE
        )
        .edit()
        .putString(
            OPEN_PDF_DOCUMENTS_KEY,
            jsonArray.toString()
        )
        .apply()
}


/**
 * ------------------------------------------------------------
 * LOAD OPEN PDF DOCUMENTS
 * ------------------------------------------------------------
 */
fun loadOpenPdfDocuments(
    context: Context
): List<OpenPdfDocument> {

    val preferences =
        context.getSharedPreferences(
            OPEN_PDF_DOCUMENTS_PREFS,
            Context.MODE_PRIVATE
        )

    val jsonString =
        preferences.getString(
            OPEN_PDF_DOCUMENTS_KEY,
            null
        )
            ?: return emptyList()

    return try {

        val jsonArray =
            JSONArray(jsonString)

        val validDocuments =
            buildList {

                for (index in 0 until jsonArray.length()) {

                    val jsonObject =
                        jsonArray.optJSONObject(index)
                            ?: continue

                    val uriString =
                        jsonObject
                            .optString(KEY_URI)
                            .takeIf {
                                it.isNotBlank()
                            }
                            ?: continue

                    val title =
                        jsonObject
                            .optString(KEY_TITLE)
                            .takeIf {
                                it.isNotBlank()
                            }
                            ?: "Unknown PDF"

                    val uri =
                        Uri.parse(uriString)

                    /*
                     * Check whether the app can still read
                     * this persisted URI.
                     */
                    val isReadable =
                        try {

                            context.contentResolver
                                .openFileDescriptor(
                                    uri,
                                    "r"
                                )
                                ?.use {
                                    true
                                } ?: false

                        } catch (_: Exception) {

                            false
                        }

                    if (isReadable) {

                        add(
                            OpenPdfDocument(
                                uri = uri,
                                title = title
                            )
                        )
                    }
                }
            }

        /*
         * Clean persisted storage if some documents
         * are no longer accessible.
         */
        saveOpenPdfDocuments(
            context = context,
            documents = validDocuments
        )

        validDocuments

    } catch (e: Exception) {

        e.printStackTrace()

        emptyList()
    }
}


/**
 * ------------------------------------------------------------
 * CLEAR ALL OPEN PDF DOCUMENTS
 * ------------------------------------------------------------
 */
fun clearOpenPdfDocuments(
    context: Context
) {

    context
        .getSharedPreferences(
            OPEN_PDF_DOCUMENTS_PREFS,
            Context.MODE_PRIVATE
        )
        .edit()
        .remove(
            OPEN_PDF_DOCUMENTS_KEY
        )
        .apply()
}