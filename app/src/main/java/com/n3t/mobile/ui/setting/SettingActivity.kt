package com.n3t.mobile.ui.setting

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.n3t.mobile.R

/** Activity chua SettingFragment cho cac thao tac cai dat tai khoan. */
class SettingActivity : AppCompatActivity() {

    /** Nap layout cai dat va gan SettingFragment khi Activity duoc tao moi. */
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
