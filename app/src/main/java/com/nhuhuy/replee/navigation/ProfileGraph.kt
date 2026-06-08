package com.nhuhuy.replee.navigation

import android.annotation.SuppressLint
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.nhuhuy.replee.core.presentation.navigator.Profile
import com.nhuhuy.replee.feature_profile.navigation.ProfileRoute

@SuppressLint("ShowToast")
fun EntryProviderScope<NavKey>.profileGraph() {
    entry<Profile> {
        ProfileRoute(
        )
    }
}
