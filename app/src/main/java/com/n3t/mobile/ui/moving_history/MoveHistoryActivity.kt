package com.n3t.mobile.ui.moving_history

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.n3t.mobile.databinding.ActivityMoveHistoryBinding
import com.n3t.mobile.view_model.setting.AppSettingViewModel
import org.koin.android.ext.android.inject

/** Mo ta vai tro cua MoveHistoryActivity trong module hien tai. */
class MoveHistoryActivity: AppCompatActivity() {
    private var _binding : ActivityMoveHistoryBinding? = null
    private val appSettingViewModel by inject<AppSettingViewModel>()

    /** Xu ly nghiep vu cua ham onCreate. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMoveHistoryBinding.inflate(layoutInflater)
        setContentView(_binding!!.root)
        listenLiveData()
    }

    /** Xu ly nghiep vu cua ham listenLiveData. */
    private fun listenLiveData() {

    }
}
