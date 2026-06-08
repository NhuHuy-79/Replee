package com.nhuhuy.replee.feature_profile.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.nhuhuy.replee.core.common.base.BaseViewModel
import com.nhuhuy.replee.core.common.base.ScreenState
import com.nhuhuy.replee.core.common.base.reduce
import com.nhuhuy.replee.core.common.utils.InputValidator
import com.nhuhuy.replee.core.data.mapper.toRemoteFailure
import com.nhuhuy.replee.core.data.mapper.toScreenState
import com.nhuhuy.replee.core.database.data_store.AppDataStore
import com.nhuhuy.replee.core.design_system.component.ValidatableInput
import com.nhuhuy.replee.core.domain.usecase.GetCurrentAccountUseCase
import com.nhuhuy.replee.core.model.account.Account
import com.nhuhuy.replee.core.model.error_handling.onFailure
import com.nhuhuy.replee.core.model.error_handling.onSuccess
import com.nhuhuy.replee.core.presentation.navigator.Authentication
import com.nhuhuy.replee.core.presentation.navigator.Navigator
import com.nhuhuy.replee.core.presentation.navigator.NavigatorEvent
import com.nhuhuy.replee.feature_profile.domain.usecase.LogOutUseCase
import com.nhuhuy.replee.feature_profile.domain.usecase.ObserveUploadAvatarUseCase
import com.nhuhuy.replee.feature_profile.domain.usecase.UpdatePasswordUseCase
import com.nhuhuy.replee.feature_profile.domain.usecase.UploadAvatarUseCase
import com.nhuhuy.replee.feature_profile.presentation.profile.state.Overlay
import com.nhuhuy.replee.feature_profile.presentation.profile.state.ProfileAction
import com.nhuhuy.replee.feature_profile.presentation.profile.state.ProfileActionResult
import com.nhuhuy.replee.feature_profile.presentation.profile.state.ProfileEvent
import com.nhuhuy.replee.feature_profile.presentation.profile.state.ProfileEvent.UpdatePassword.Failure
import com.nhuhuy.replee.feature_profile.presentation.profile.state.ProfileState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val navigator: Navigator,
    private val inputValidator: InputValidator,
    private val updatePasswordUseCase: UpdatePasswordUseCase,
    private val logOutUseCase: LogOutUseCase,
    private val getCurrentAccountUseCase: GetCurrentAccountUseCase,
    private val uploadAvatarUseCase: UploadAvatarUseCase,
    private val observeUploadAvatarUseCase: ObserveUploadAvatarUseCase,
    private val dataStore: AppDataStore,
) : BaseViewModel<ProfileAction, ProfileEvent, ProfileState>() {
    private val _profileActionResult = MutableStateFlow(ProfileActionResult())
    val profileActionResult = _profileActionResult.asStateFlow()
    private val _inputState = MutableStateFlow(InputState())
    private val inputState : StateFlow<InputState> = _inputState.asStateFlow()

    private val _overlayState = MutableStateFlow(Overlay.NONE)
    private val dialogState = _overlayState.asStateFlow()

    private val account = flow {
        emit(getCurrentAccountUseCase())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Account())


    override val state: StateFlow<ProfileState> = combine(
        inputState,
        account,
        dataStore.observeTheme(),
        dataStore.observeNotification(),
        dialogState,
    ) { input, account, theme, notification, overlay ->
        ProfileState(
            account = account,
            notification = notification,
            darkMode = theme,
            oldPassword = input.oldPassword,
            newPassword = input.newPassword,
            overlay = overlay,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileState())

    override fun onAction(action: ProfileAction) {
        viewModelScope.launch {
            when (action) {
                ProfileAction.OnAboutClick -> {
                    onEvent(ProfileEvent.GoToAbout)
                }

                ProfileAction.OnDarkModeClick.Dialog -> {
                    _overlayState.update { Overlay.THEME }
                }
                is ProfileAction.OnDarkModeClick.Select -> {
                    dataStore.saveThemeMode(action.option)
                    _overlayState.update { Overlay.NONE }
                }
                ProfileAction.OnNotificationClick.Dialog -> {
                    _overlayState.update { Overlay.NOTIFICATION }
                }
                is ProfileAction.OnNotificationClick.Select -> {
                    dataStore.saveNotificationMode(action.option)
                    _overlayState.update { Overlay.NONE }
                }

                is ProfileAction.OnOldPasswordChange -> {
                    _inputState.reduce {
                        copy(
                            oldPassword = ValidatableInput(
                                text = action.password,
                                validateResult = inputValidator.validatePassword(action.password)
                            )
                        )
                    }
                }
                is ProfileAction.OnNewPasswordChange -> {
                    _inputState.reduce {
                        val old = oldPassword.text
                        copy(
                            newPassword = ValidatableInput(
                                text = action.password,
                                validateResult = inputValidator.validateNewPassword(
                                    old = old,
                                    new = action.password
                                )
                            )
                        )
                    }
                }

                ProfileAction.OnNavigateBack -> {
                    navigator.sendEvent(NavigatorEvent.NavigateBack)
                }

                ProfileAction.OnDismiss -> {
                    _profileActionResult.reduce { copy(updatePassword = ScreenState.Idle) }
                    _overlayState.update { Overlay.NONE }
                }
                ProfileAction.OnLogOut -> {
                    logOutUseCase()
                    navigator.sendEvent(
                        NavigatorEvent.NavigateTo(
                            destination = Authentication.Login,
                            clearBackStack = true
                        )
                    )
                }

                ProfileAction.OnUpdatePassword.BottomSheet -> {
                    _overlayState.update { Overlay.UPDATE_PASSWORD }
                }
                ProfileAction.OnUpdatePassword.Confirm -> {
                    val old = inputState.value.oldPassword.text
                    val new = inputState.value.newPassword.text
                    _profileActionResult.reduce { copy(updatePassword = ScreenState.Loading) }
                    val screenState = updatePasswordUseCase(oldPassword = old, newPassword = new)
                        .onSuccess {
                            onEvent(ProfileEvent.UpdatePassword.Success)
                            _overlayState.update { Overlay.NONE }
                        }
                        .onFailure { throwable ->
                            _inputState.reduce {
                                copy(
                                    oldPassword = ValidatableInput(),
                                    newPassword = ValidatableInput()

                                )
                            }
                            onEvent(Failure(throwable.toRemoteFailure()))
                        }
                        .toScreenState()
                    _profileActionResult.reduce { copy(updatePassword = screenState) }
                }

                is ProfileAction.OnPhotoPicker.Launcher -> {
                    _overlayState.update { Overlay.IMAGE_PICKER }
                }

                is ProfileAction.OnPhotoPicker.Select -> {
                    _profileActionResult.reduce { copy(updateAvatarLoading = true) }
                    val uid = uploadAvatarUseCase(
                        uid = state.value.account.id,
                        uriPath = action.uri.toString()
                    )
                    observeUploadAvatarUseCase(uid).collect { info ->
                        when (info?.state) {
                            WorkInfo.State.RUNNING -> {
                                _profileActionResult.reduce { copy(updateAvatarLoading = true) }
                            }

                            WorkInfo.State.SUCCEEDED -> {
                                _profileActionResult.reduce { copy(updateAvatarLoading = false) }
                                onEvent(ProfileEvent.UpdateAvatar.Success)
                            }

                            WorkInfo.State.FAILED -> {
                                _profileActionResult.reduce { copy(updateAvatarLoading = false) }
                                onEvent(ProfileEvent.UpdateAvatar.Failure)
                            }

                            WorkInfo.State.CANCELLED -> {
                                _profileActionResult.reduce { copy(updateAvatarLoading = true) }
                            }

                            else -> {}
                        }
                    }
                }

                ProfileAction.OnEditDialogOpen -> {
                    _overlayState.update { Overlay.OPTIONS }
                }
            }
        }
    }

    @Immutable
    data class InputState(
        val newPassword: ValidatableInput = ValidatableInput(),
        val oldPassword: ValidatableInput = ValidatableInput(),
    )
}
