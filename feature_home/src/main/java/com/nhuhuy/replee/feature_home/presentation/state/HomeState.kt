package com.nhuhuy.replee.feature_home.presentation.state

import androidx.compose.runtime.Immutable
import com.nhuhuy.replee.core.common.base.ScreenState
import com.nhuhuy.replee.core.common.base.UiState
import com.nhuhuy.replee.core.model.account.Account
import com.nhuhuy.replee.core.model.chat.Conversation
import com.nhuhuy.replee.core.model.chat.SearchHistoryResult
import com.nhuhuy.replee.core.network.manager.NetworkStatus

@Immutable
data class HomeState(
    val searchState: ScreenState<List<Account>> = ScreenState.Idle,
    val searchHistory: List<SearchHistoryResult> = emptyList(),
    val currentUser: Account = Account(),
    val synchronizingState: SynchronizingState = SynchronizingState.NONE,
    val expandSearchBar: Boolean = false,
    val searchQuery: String = "",
    val dialog: Dialog = Dialog.NONE,
    val bottomSheet: BottomSheet = BottomSheet.CLOSE,
) : UiState

@Immutable
data class HomeCombineState(
    val searchHistoryResult: List<SearchHistoryResult> = emptyList(),
    val conversationListState: ScreenState<List<Conversation>> = ScreenState.Loading,
    val networkStatus: NetworkStatus = NetworkStatus.Online
)

enum class SynchronizingState{
    NONE,
    SYNC,
    FAILURE
}

enum class Dialog {
    NONE,
    FULL_IMAGE,
    MESSAGE
}

enum class BottomSheet{
    CLOSE,
    OPEN,
}
