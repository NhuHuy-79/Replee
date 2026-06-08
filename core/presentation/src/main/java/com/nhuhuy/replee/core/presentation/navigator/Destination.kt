package com.nhuhuy.replee.core.presentation.navigator

import androidx.compose.runtime.Stable
import androidx.navigation3.runtime.NavKey
import com.nhuhuy.replee.core.common.utils.ChatIdGenerator
import kotlinx.serialization.Serializable

@Serializable
sealed interface Destination : NavKey

@Serializable
data class Home(val uid: String) : Destination

@Serializable
sealed interface Chat : Destination {
    @Serializable
    data class ChatRoom(
        val conversationContext: ConversationContext,
        val anchorMessageId: String? = null,
        val anchorSendAt: Long? = null,
    ) : Chat

    @Serializable
    data class PinMessage(val context: ConversationContext) : Chat

    @Serializable
    data class SearchMessage(val context: ConversationContext) : Chat

    @Serializable
    data class ChatSetting(val context: ConversationContext) : Chat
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

@Stable
@Serializable
data class ConversationContext(
    val owner: String,
    val otherUser: String,
) {
    val conversationId: String get() = ChatIdGenerator.generate(owner, otherUser)
}