package com.revenantworks.folderwalls

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import java.io.File

/** Where the pictures live and which files count as pictures. */
object Walls {
    const val FOLDER_NAME = "Wallpapers"
    private val EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif")

    val folder: File
        get() = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), FOLDER_NAME)

    val readPermission: String
        get() = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE

    fun hasAccess(context: Context): Boolean =
        context.checkSelfPermission(readPermission) == PackageManager.PERMISSION_GRANTED

    /** Pictures in the folder, sorted by name. Empty when access is missing or the folder is empty. */
    fun list(context: Context): List<File> {
        if (!hasAccess(context)) return emptyList()
        return folder.listFiles()
            ?.filter { it.isFile && !it.name.startsWith(".") && it.extension.lowercase() in EXTENSIONS }
            ?.sortedBy { it.name.lowercase() }
            .orEmpty()
    }

    /** Finds a picture by name inside the folder only; refuses anything that would leave it. */
    fun resolve(context: Context, name: String): File? {
        if (name.contains('/') || name.contains('\\') || name.startsWith(".")) return null
        return list(context).firstOrNull { it.name == name }
    }
}
