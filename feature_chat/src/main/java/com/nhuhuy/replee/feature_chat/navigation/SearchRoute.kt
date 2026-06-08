package com.nhuhuy.replee.feature_chat.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.nhuhuy.replee.core.presentation.ObserveEffect
import com.nhuhuy.replee.feature_chat.presentation.search.SearchScreen
import com.nhuhuy.replee.feature_chat.presentation.search.SearchViewModel

@Composable
fun SearchRoute(
    viewModel: SearchViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val searchResults = viewModel.pagingMessages.collectAsLazyPagingItems()

    ObserveEffect(viewModel.event) { _ ->
    }

    SearchScreen(
        state = state,
        searchResults = searchResults,
        onAction = viewModel::onAction
    )
}
