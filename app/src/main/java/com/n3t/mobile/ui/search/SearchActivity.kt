package com.n3t.mobile.ui.search

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.n3t.mobile.databinding.ActivitySearchBinding

/** Mo ta vai tro cua SearchActivity trong module hien tai. */
class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding

    /** Xu ly nghiep vu cua ham onCreate. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
