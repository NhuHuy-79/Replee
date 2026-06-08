package com.nhuhuy.replee.feature_chat.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nhuhuy.replee.feature_chat.presentation.option.OptionScreen
import com.nhuhuy.replee.feature_chat.presentation.option.OptionViewModel

@Composable
fun OptionRoute(
    viewModel: OptionViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val themeColor by viewModel.themeColor.collectAsStateWithLifecycle()

    OptionScreen(
        color = themeColor,
        state = state,
        onAction = viewModel::onAction
    )
}
