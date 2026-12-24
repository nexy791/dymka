package com.ribsky.share.ui.nav

import androidx.fragment.app.FragmentManager
import com.ribsky.navigation.features.StreakCalendarNavigation
import com.ribsky.share.ui.calendar.StreakCalendarSheet

class StreakCalendarNavigationImpl : StreakCalendarNavigation {

    override fun navigate(navigation: FragmentManager) {
        if (navigation.isStateSaved || navigation.findFragmentByTag(StreakCalendarSheet.TAG) != null) return
        StreakCalendarSheet().show(navigation, StreakCalendarSheet.TAG)
    }
}
