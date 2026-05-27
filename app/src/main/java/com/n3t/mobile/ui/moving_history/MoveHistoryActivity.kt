package com.n3t.mobile.ui.moving_history

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.n3t.mobile.databinding.ActivityMoveHistoryBinding
import com.n3t.mobile.view_model.setting.AppSettingViewModel
import org.koin.android.ext.android.inject

class MoveHistoryActivity: AppCompatActivity() {
    private var _binding : ActivityMoveHistoryBinding? = null
    private val appSettingViewModel by inject<AppSettingViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMoveHistoryBinding.inflate(layoutInflater)
        setContentView(_binding!!.root)
        listenLiveData()
    }

    private fun listenLiveData() {

    }
}
