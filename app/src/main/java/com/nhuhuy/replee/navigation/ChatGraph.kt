package com.nhuhuy.replee.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.nhuhuy.replee.LocalNetworkStatus
import com.nhuhuy.replee.core.common.di.ScopeHolder
import com.nhuhuy.replee.core.common.di.ScopeId
import com.nhuhuy.replee.core.presentation.navigator.Chat
import com.nhuhuy.replee.core.presentation.navigator.Home
import com.nhuhuy.replee.di.HiltScopedComposable
import com.nhuhuy.replee.feature_chat.navigation.ChatRoute
import com.nhuhuy.replee.feature_chat.navigation.OptionRoute
import com.nhuhuy.replee.feature_chat.navigation.PinRoute
import com.nhuhuy.replee.feature_chat.navigation.SearchRoute
import com.nhuhuy.replee.feature_home.navigation.ConversationRoute

fun EntryProviderScope<NavKey>.chatGraph(
    scopeHolder: ScopeHolder,
) {
    entry<Home> { screen ->
        val networkStatus = LocalNetworkStatus.current
        ConversationRoute(
            uid = screen.uid,
            networkStatus = networkStatus
        )
    }

    entry<Chat.ChatRoom> { screen ->
        HiltScopedComposable(
            scopeName = ScopeId.CHAT.name,
            scopeHolder = scopeHolder
        ) {
            ChatRoute(
                context = screen.conversationContext,
                anchorMessageId = screen.anchorMessageId
            )
        }
    }

    entry<Chat.ChatSetting> { screen ->
        OptionRoute(context = screen.context)
    }

    entry<Chat.SearchMessage> { screen ->
        SearchRoute(conversationContext = screen.context)
    }

    entry<Chat.PinMessage> { screen ->
        PinRoute(conversationContext = screen.context)
    }
}
