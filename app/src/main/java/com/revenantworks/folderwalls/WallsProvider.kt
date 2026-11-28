package com.revenantworks.folderwalls

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.webkit.MimeTypeMap
import java.io.FileNotFoundException

/**
 * Streams the pictures to Projectivy, read-only. Projectivy may lack storage access of its own on
 * Fire OS, so it reads each picture through this provider instead of from the file path.
 * Only files directly inside Pictures/Wallpapers are served, and only to Projectivy.
 */
class WallsProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        if (mode != "r") throw SecurityException("read-only")
        val ctx = context ?: throw FileNotFoundException(uri.toString())
        val caller = callingPackage
        if (caller != PROJECTIVY && caller != ctx.packageName) throw SecurityException("Projectivy only")
        val name = uri.lastPathSegment ?: throw FileNotFoundException(uri.toString())
        val file = Walls.resolve(ctx, name) ?: throw FileNotFoundException(name)
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String? {
        val ext = uri.lastPathSegment?.substringAfterLast('.', "")?.lowercase() ?: return null
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?,
                        selectionArgs: Array<out String>?): Int = 0

    companion object {
        private const val PROJECTIVY = "com.spocky.projengmenu"

        fun uriFor(packageName: String, fileName: String): Uri =
            Uri.Builder().scheme("content").authority("$packageName.walls").appendPath(fileName).build()
    }
}
