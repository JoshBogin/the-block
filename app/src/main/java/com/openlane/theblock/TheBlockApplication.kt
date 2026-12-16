package com.openlane.theblock

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import com.openlane.theblock.app.AppEventHandlers
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TheBlockApplication : Application(), SingletonImageLoader.Factory {
    @Inject lateinit var eventHandlers: AppEventHandlers

    override fun onCreate() {
        super.onCreate()
        eventHandlers.start()
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .crossfade(true)
            .build()
}
