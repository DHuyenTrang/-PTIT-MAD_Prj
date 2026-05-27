package com.n3t.mobile.ui.register

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.n3t.mobile.databinding.ActivityRegisterBinding
import com.n3t.mobile.ui.verify_otp.VerifyOtpActivity
import com.n3t.mobile.view_model.authen.register.RegisterUIState
import com.n3t.mobile.view_model.authen.register.RegisterViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Mo ta vai tro cua RegisterActivity trong module hien tai. */
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: RegisterViewModel by viewModel()

    private var email: String = ""

    /** Xu ly nghiep vu cua ham onCreate. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Email is pre-filled from AuthEntryActivity
        email = intent.getStringExtra("EMAIL") ?: ""
        if (email.isNotEmpty()) {
            binding.etEmail.setText(email)
            binding.etEmail.isEnabled = false // Email already validated, don't allow editing
        }

        setupListeners()
        observeViewModel()
    }

    /** Xu ly nghiep vu cua ham setupListeners. */
    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val password = binding.etCurrentPassword.text.toString().trim()

            var isValid = true

            // Email was already validated in AuthEntryActivity
            if (email.isEmpty()) {
                binding.txtEmailError.text = "Email không hợp lệ"
                binding.txtEmailError.visibility = View.VISIBLE
                isValid = false
            } else {
                binding.txtEmailError.visibility = View.GONE
            }

            if (password.isEmpty() || password.length < 6) {
                binding.txtPassError.visibility = View.VISIBLE
                binding.txtPassError.text = "Mật khẩu tối thiểu 6 ký tự"
                isValid = false
            } else {
                binding.txtPassError.visibility = View.GONE
            }

            if (isValid) {
                viewModel.sendOtp(email)
            }
        }
    }

    /** Xu ly nghiep vu cua ham observeViewModel. */
    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is RegisterUIState.Loading -> {
                            binding.btnRegister.isEnabled = false
                        }
                        is RegisterUIState.Error -> {
                            binding.btnRegister.isEnabled = true
                            binding.txtEmailError.text = state.message
                            binding.txtEmailError.visibility = View.VISIBLE
                        }
                        is RegisterUIState.OtpSent -> {
                            binding.btnRegister.isEnabled = true
                            // Navigate to OTP screen in REGISTER mode
                            val intent = Intent(this@RegisterActivity, VerifyOtpActivity::class.java).apply {
                                putExtra("EMAIL", state.email)
                                putExtra("PASSWORD", binding.etCurrentPassword.text.toString().trim())
                                putExtra("MODE", VerifyOtpActivity.MODE_REGISTER)
                            }
                            startActivity(intent)
                            viewModel.resetState()
                        }
                        RegisterUIState.Idle -> {
                            binding.btnRegister.isEnabled = true
                        }
                    }
                }
            }
        }
    }
}
