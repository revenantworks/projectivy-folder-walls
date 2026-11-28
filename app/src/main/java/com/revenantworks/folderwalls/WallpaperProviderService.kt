package com.revenantworks.folderwalls

import android.app.Service
import android.content.Intent
import android.os.IBinder
import tv.projectivy.plugin.wallpaperprovider.api.Event
import tv.projectivy.plugin.wallpaperprovider.api.IWallpaperProviderService
import tv.projectivy.plugin.wallpaperprovider.api.Wallpaper
import tv.projectivy.plugin.wallpaperprovider.api.WallpaperType

/** Hands Projectivy every picture in Pictures/Wallpapers; Projectivy shows one every N minutes. */
class WallpaperProviderService : Service() {

    override fun onBind(intent: Intent): IBinder = binder

    private val binder = object : IWallpaperProviderService.Stub() {
        override fun getWallpapers(event: Event?): List<Wallpaper> = when (event) {
            is Event.TimeElapsed -> Walls.list(this@WallpaperProviderService).map { file ->
                Wallpaper(
                    WallsProvider.uriFor(packageName, file.name).toString(),
                    WallpaperType.IMAGE,
                    title = file.nameWithoutExtension,
                )
            }
            else -> emptyList() // keep the current wallpaper
        }

        override fun getPreferences(): String = ""

        override fun setPreferences(params: String) = Unit
    }
}
