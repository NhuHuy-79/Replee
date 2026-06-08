package com.nhuhuy.replee.feature_chat.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nhuhuy.replee.core.presentation.navigator.ConversationContext
import com.nhuhuy.replee.feature_chat.presentation.option.OptionScreen
import com.nhuhuy.replee.feature_chat.presentation.option.OptionViewModel

@Composable
fun OptionRoute(
    context: ConversationContext
) {
    val viewModel: OptionViewModel = hiltViewModel(
        creationCallback = { factory: OptionViewModel.Factory ->
            factory.create(conversationContext = context)
        }
    )

    val state by viewModel.state.collectAsStateWithLifecycle()
    val themeColor by viewModel.themeColor.collectAsStateWithLifecycle()

    OptionScreen(
        color = themeColor,
        state = state,
        onAction = viewModel::onAction
    )
}
