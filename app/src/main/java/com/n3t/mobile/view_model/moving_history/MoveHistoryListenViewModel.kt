package com.n3t.mobile.view_model.moving_history

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class MoveHistoryListenViewModel : ViewModel() {
    val isClick = MutableStateFlow(false)
}
