package com.nhuhuy.replee.core.presentation.navigator

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Destination : NavKey

@Serializable
data class Home(val uid: String) : Destination

@Serializable
sealed interface Chat : Destination {
    @Serializable
    data class ChatRoom(
        val uid: String,
        val anchorMessageId: String? = null,
        val anchorSendAt: Long? = null,
    ) : Chat

    @Serializable
    data class PinMessage(val uid: String) : Chat

    @Serializable
    data class SearchMessage(val uid: String) : Chat

    @Serializable
    data class ChatSetting(val uid: String) : Chat
}

@Serializable
sealed interface Authentication : Destination {
    @Serializable
    data object Login : Authentication

    @Serializable
    data object SignUp : Authentication

    @Serializable
    data object ForgotPassword : Authentication
}

@Serializable
data object Profile : Destination