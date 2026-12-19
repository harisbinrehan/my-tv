package com.shoqremote.app

import android.app.Application
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/** Holds the single TvLink, so the screens and the notification share one connection to the box. */
class MyTvApp : Application() {
    lateinit var link: TvLink
        private set
    lateinit var updater: Updater
        private set
    val logos: ChannelLogos by lazy { ChannelLogos(this) }

    override fun onCreate() {
        super.onCreate()
        link = TvLink(this)
        updater = Updater(this, link::notify)
        // Placed widgets follow the TV whenever this process runs (with the notification off too), so a power tap
        // in the app shows its spinner on them as well. Widgets.refresh skips redraws when nothing they show changed.
        MainScope().launch { link.state.collect { Widgets.refresh(this@MyTvApp, it) } }
    }
}
