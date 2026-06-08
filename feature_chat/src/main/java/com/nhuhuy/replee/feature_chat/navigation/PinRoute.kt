package com.nhuhuy.replee.feature_chat.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.nhuhuy.replee.core.presentation.ObserveEffect
import com.nhuhuy.replee.feature_chat.presentation.pin.PinViewModel
import com.nhuhuy.replee.feature_chat.presentation.pin.PinnedMessagesScreen

@Composable
fun PinRoute(
    viewModel: PinViewModel,
) {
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
