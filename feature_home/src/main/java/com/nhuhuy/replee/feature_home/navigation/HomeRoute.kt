package com.nhuhuy.replee.feature_home.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nhuhuy.replee.core.presentation.ObserveEffect
import com.nhuhuy.replee.core.presentation.component.BoxContainer
import com.nhuhuy.replee.feature_home.presentation.HomeScreen
import com.nhuhuy.replee.feature_home.presentation.HomeViewModel
import com.nhuhuy.replee.feature_home.presentation.state.HomeEvent

@Composable
fun HomeRoute(uid: String) {
    val viewModel: HomeViewModel = hiltViewModel(
        creationCallback = { factory: HomeViewModel.Factory ->
            factory.create(currentUserId = uid)
        }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val combineState by viewModel.combineState.collectAsStateWithLifecycle()

    ObserveEffect(viewModel.event) { event ->
        when (event) {
            is HomeEvent.Error -> {
                // Handle error
            }
        }
    }

    BoxContainer {
        HomeScreen(
            combineState = combineState,
            state = state,
            onAction = viewModel::onAction
        )
    }
}
