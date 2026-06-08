package com.nhuhuy.replee.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.nhuhuy.replee.LocalNetworkStatus
import com.nhuhuy.replee.core.common.di.ScopeHolder
import com.nhuhuy.replee.core.common.di.ScopeId
import com.nhuhuy.replee.core.common.utils.ChatIdGenerator
import com.nhuhuy.replee.di.HiltScopedComposable
import com.nhuhuy.replee.feature_chat.navigation.ChatRoute
import com.nhuhuy.replee.feature_chat.navigation.OptionRoute
import com.nhuhuy.replee.feature_chat.navigation.PinRoute
import com.nhuhuy.replee.feature_chat.navigation.SearchRoute
import com.nhuhuy.replee.feature_chat.presentation.chat.viewmodel.background.ChatBackgroundViewModel
import com.nhuhuy.replee.feature_chat.presentation.chat.viewmodel.content.MessageContentViewModel
import com.nhuhuy.replee.feature_chat.presentation.chat.viewmodel.main.ChatViewModel
import com.nhuhuy.replee.feature_chat.presentation.option.OptionViewModel
import com.nhuhuy.replee.feature_chat.presentation.pin.PinViewModel
import com.nhuhuy.replee.feature_chat.presentation.search.SearchViewModel
import com.nhuhuy.replee.feature_home.navigation.ConversationRoute
import com.nhuhuy.replee.feature_home.presentation.HomeViewModel
import com.nhuhuy.replee.navigation.HomeDestination.Information
import com.nhuhuy.replee.navigation.HomeDestination.Pin
import com.nhuhuy.replee.navigation.HomeDestination.Search
import kotlinx.serialization.Serializable

@Serializable
sealed interface HomeDestination : NavKey {
    @Serializable
    data class ConversationList(val currentUserId: String) : HomeDestination

    @Serializable
    data class Chat(
        val currentUserId: String,
        val otherUserId: String,
        val anchorSendAt: Long? = null,
        val anchorMessageId: String? = null
    ) : HomeDestination

    @Serializable
    data class Information(
        val currentUserId: String,
        val conversationId: String,
        val otherUserId: String,
    ) : HomeDestination

    @Serializable
    data class Search(
        val currentUserId: String,
        val conversationId: String,
        val otherUserId: String
    ) : HomeDestination

    @Serializable
    data class Pin(
        val conversationId: String,
        val otherUserId: String,
        val currentUserId: String,
    ) : HomeDestination
}

fun EntryProviderScope<NavKey>.chatGraph(
    scopeHolder: ScopeHolder,
    backstack: NavBackStack<NavKey>,
) {
    entry<HomeDestination.ConversationList> { screen ->
        val networkStatus = LocalNetworkStatus.current
        val viewModel: HomeViewModel = hiltViewModel(
            creationCallback = { factory: HomeViewModel.Factory ->
                factory.create(
                    currentUserId = screen.currentUserId
                )
            }
        )

        ConversationRoute(
            viewModel = viewModel,
            networkStatus = networkStatus
        )
    }

    entry<HomeDestination.Chat> { screen ->
        val viewModel: ChatViewModel = hiltViewModel(
            creationCallback = { factory: ChatViewModel.Factory ->
                factory.create(
                    currentUserId = screen.currentUserId,
                    otherUserId = screen.otherUserId,
                    anchorMessageId = screen.anchorMessageId
                )
            }
        )


        HiltScopedComposable(
            scopeName = ScopeId.CHAT.name,
            scopeHolder = scopeHolder
        ) {
            ChatRoute(
                chatViewModel = viewModel,
                chatBackgroundViewModel = hiltViewModel(
                    creationCallback = { factory: ChatBackgroundViewModel.Factory ->
                        factory.create(
                            otherUserId = screen.otherUserId,
                            currentUserId = screen.currentUserId,
                            anchorMessageId = screen.anchorMessageId
                        )
                    }
                ),
                messageContentViewModel = hiltViewModel(
                    creationCallback = { factory: MessageContentViewModel.Factory ->
                        factory.create(
                            conversationId = ChatIdGenerator.generate(
                                uid1 = screen.currentUserId,
                                uid2 = screen.otherUserId,
                            ),
                            anchorMessageId = screen.anchorMessageId
                        )
                    }
                ),
                messageInputViewModel = hiltViewModel()
            )
        }
    }

    entry<Information> { screen ->
        val viewModel: OptionViewModel = hiltViewModel(
            creationCallback = { factory: OptionViewModel.Factory ->
                factory.create(
                    otherUserId = screen.otherUserId,
                    currentUserId = screen.currentUserId,
                    conversationId = screen.conversationId,
                )
            }
        )

        OptionRoute(
            viewModel = viewModel
        )
    }

    entry<Search> { screen ->
        val searchViewModel: SearchViewModel = hiltViewModel(
            creationCallback = { factory: SearchViewModel.Factory ->
                factory.create(
                    conversationId = screen.conversationId,
                    otherUserId = screen.otherUserId,
                    currentUserId = screen.currentUserId
                )
            }
        )

        SearchRoute(
            viewModel = searchViewModel
        )
    }

    entry<Pin> { screen ->
        val viewModel: PinViewModel = hiltViewModel(
            creationCallback = { factory: PinViewModel.Factory ->
                factory.create(
                    conversationId = screen.conversationId,
                    otherUserId = screen.otherUserId,
                    currentUserId = screen.currentUserId
                )
            }
        )

        PinRoute(
            viewModel = viewModel
        )
    }
}
