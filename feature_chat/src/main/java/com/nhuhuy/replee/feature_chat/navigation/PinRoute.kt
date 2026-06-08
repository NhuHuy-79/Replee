package com.nhuhuy.replee.feature_chat.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.nhuhuy.replee.core.presentation.ObserveEffect
import com.nhuhuy.replee.core.presentation.navigator.ConversationContext
import com.nhuhuy.replee.feature_chat.presentation.pin.PinViewModel
import com.nhuhuy.replee.feature_chat.presentation.pin.PinnedMessagesScreen

@Composable
fun PinRoute(
    conversationContext: ConversationContext,
) {
    val viewModel: PinViewModel = hiltViewModel(
        creationCallback = { factory: PinViewModel.Factory ->
            factory.create(context = conversationContext)
        }
    )

    val state by viewModel.state.collectAsStateWithLifecycle()
    val pinnedMessages = viewModel.pinnedMessages.collectAsLazyPagingItems()

    ObserveEffect(viewModel.event) { _ ->
    }

    PinnedMessagesScreen(
        state = state,
        pinnedMessages = pinnedMessages,
        onAction = viewModel::onAction
    )
}
