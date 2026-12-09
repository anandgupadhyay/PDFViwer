package com.example.digipdfviewer.presentation.ui.view

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

private const val PDF_BOOKMARKS_PREFS =
    "pdf_bookmarks_preferences"

private const val PDF_BOOKMARKS_KEY =
    "pdf_bookmarks"

private const val KEY_PDF_URI =
    "pdf_uri"

private const val KEY_PAGES =
    "pages"


/**
 * ------------------------------------------------------------
 * SAVE ALL PDF BOOKMARKS
 * ------------------------------------------------------------
 *
 * Stores bookmarks using the PDF URI as the unique key.
 *
 * Example:
 *
 * {
 *   "pdf_uri": "content://...",
 *   "pages": [0, 3, 7]
 * }
 */
fun savePdfBookmarks(
    context: Context,
    bookmarksByPdf: Map<String, Set<Int>>
) {

    val jsonArray = JSONArray()

    bookmarksByPdf.forEach { (pdfUri, pages) ->

        val jsonObject =
            JSONObject().apply {

                put(
                    KEY_PDF_URI,
                    pdfUri
                )

                put(
                    KEY_PAGES,
                    JSONArray(
                        pages.sorted()
                    )
                )
            }

        jsonArray.put(
            jsonObject
        )
    }

    context
        .getSharedPreferences(
            PDF_BOOKMARKS_PREFS,
            Context.MODE_PRIVATE
        )
        .edit()
        .putString(
            PDF_BOOKMARKS_KEY,
            jsonArray.toString()
        )
        .apply()
}


/**
 * ------------------------------------------------------------
 * LOAD ALL PDF BOOKMARKS
 * ------------------------------------------------------------
 */
fun loadPdfBookmarks(
    context: Context
): Map<String, Set<Int>> {

    val preferences =
        context.getSharedPreferences(
            PDF_BOOKMARKS_PREFS,
            Context.MODE_PRIVATE
        )

    val jsonString =
        preferences.getString(
            PDF_BOOKMARKS_KEY,
            null
        )
            ?: return emptyMap()

    return try {

        val jsonArray =
            JSONArray(
                jsonString
            )

        buildMap {

            for (
            index in 0 until jsonArray.length()
            ) {

                val jsonObject =
                    jsonArray.optJSONObject(
                        index
                    )
                        ?: continue

                val pdfUri =
                    jsonObject
                        .optString(
                            KEY_PDF_URI
                        )
                        .takeIf {
                            it.isNotBlank()
                        }
                        ?: continue

                val pagesArray =
                    jsonObject.optJSONArray(
                        KEY_PAGES
                    )
                        ?: continue

                val pages =
                    buildSet {

                        for (
                        pageIndex in
                        0 until pagesArray.length()
                        ) {

                            val page =
                                pagesArray.optInt(
                                    pageIndex,
                                    -1
                                )

                            if (page >= 0) {
                                add(page)
                            }
                        }
                    }

                put(
                    pdfUri,
                    pages
                )
            }
        }

    } catch (e: Exception) {

        e.printStackTrace()

        emptyMap()
    }
}


/**
 * ------------------------------------------------------------
 * CLEAR ALL PDF BOOKMARKS
 * ------------------------------------------------------------
 *
 * Use this only if you want to completely remove all
 * persisted bookmarks.
 */
fun clearPdfBookmarks(
    context: Context
) {

    context
        .getSharedPreferences(
            PDF_BOOKMARKS_PREFS,
            Context.MODE_PRIVATE
        )
        .edit()
        .remove(
            PDF_BOOKMARKS_KEY
        )
        .apply()
}