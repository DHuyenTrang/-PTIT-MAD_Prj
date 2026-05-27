package com.n3t.mobile.view_model.moving_history

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow

/** Mo ta vai tro cua MoveHistoryListenViewModel trong module hien tai. */
class MoveHistoryListenViewModel : ViewModel() {
    val isClick = MutableStateFlow(false)
}
