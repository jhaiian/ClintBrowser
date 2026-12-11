package com.jhaiian.clint.browser

import com.jhaiian.clint.browser.delegates.applyBackgroundPlaybackSetting
import com.jhaiian.clint.browser.delegates.refreshDataSaverSiteState
import com.jhaiian.clint.browser.media.BackgroundPlayback
import com.jhaiian.clint.quiver.engine.QuiverGuardWebIntegration
import com.jhaiian.clint.settings.datasaver.DataSaverSiteException
import com.jhaiian.clint.shortcuts.ShortcutOverrides
import java.lang.ref.WeakReference

internal object ShortcutRuntime {

    private var owner: WeakReference<MainActivity>? = null
    private var applied: ShortcutOverrides? = null
    private var appliedSite: String? = null

    fun activate(activity: MainActivity, overrides: ShortcutOverrides?, site: String?) {
        owner = WeakReference(activity)
        if (overrides == applied && site == appliedSite) return
        val previous = applied
        applied = overrides
        appliedSite = site
        if (previous?.backgroundPlayback != overrides?.backgroundPlayback) {
            BackgroundPlayback.override = overrides?.backgroundPlayback
            activity.applyBackgroundPlaybackSetting()
        }
        val dataSaverSite = site?.takeIf { overrides?.dataSaverOff == true }
        if (dataSaverSite != DataSaverSiteException.overrideSite) {
            DataSaverSiteException.setOverrideSite(dataSaverSite)
            activity.refreshDataSaverSiteState()
        }
        QuiverGuardWebIntegration.overrideSite = site?.takeIf { overrides?.quiverGuardOff == true }
    }

    fun release(activity: MainActivity) {
        if (owner?.get() !== activity) return
        activate(activity, null, null)
        owner = null
    }
}
