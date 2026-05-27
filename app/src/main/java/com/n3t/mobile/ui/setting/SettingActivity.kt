package com.n3t.mobile.ui.setting

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.n3t.mobile.R

/** Mo ta vai tro cua SettingActivity trong module hien tai. */
class SettingActivity : AppCompatActivity() {

    /** Xu ly nghiep vu cua ham onCreate. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setting)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.setting_fragment_container, SettingFragment())
                .commit()
        }
    }
}
