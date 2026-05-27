package com.n3t.mobile.ui.save_place

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.n3t.mobile.R
import com.n3t.mobile.databinding.ActivitySavePlaceBinding

/** Mo ta vai tro cua SavePlaceActivity trong module hien tai. */
class SavePlaceActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySavePlaceBinding

    /** Xu ly nghiep vu cua ham onCreate. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavePlaceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SavedLocationFragment())
                .commit()
        }
    }

    /** Xu ly nghiep vu cua ham openSearchToSave. */
    fun openSearchToSave() {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_right,
                R.anim.slide_out_left,
                R.anim.slide_in_left,
                R.anim.slide_out_right
            )
            .replace(R.id.fragment_container, SearchToSavedLocationFragment())
            .addToBackStack(null)
            .commit()
    }
}
