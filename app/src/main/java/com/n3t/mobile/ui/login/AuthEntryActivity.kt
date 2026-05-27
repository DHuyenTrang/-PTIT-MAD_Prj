package com.n3t.mobile.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.n3t.mobile.databinding.ActivityAuthEntryBinding
import com.n3t.mobile.ui.register.RegisterActivity
import com.n3t.mobile.ui.verify_otp.VerifyOtpActivity
import com.n3t.mobile.view_model.authen.auth_entry.AuthEntryUIState
import com.n3t.mobile.view_model.authen.auth_entry.AuthEntryViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Mo ta vai tro cua AuthEntryActivity trong module hien tai. */
class AuthEntryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuthEntryBinding
    private val viewModel: AuthEntryViewModel by viewModel()

    /** Xu ly nghiep vu cua ham onCreate. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeViewModel()
    }

    /** Xu ly nghiep vu cua ham setupListeners. */
    private fun setupListeners() {
        binding.btnContinue.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()

            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.txtError.text = "Email không hợp lệ"
                binding.txtError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            binding.txtError.visibility = View.GONE
            viewModel.checkAccountStatus(email)
        }
    }

    /** Xu ly nghiep vu cua ham observeViewModel. */
    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is AuthEntryUIState.Idle -> {
                            binding.btnContinue.isEnabled = true
                            binding.progressBar.visibility = View.GONE
                        }
                        is AuthEntryUIState.Loading -> {
                            binding.btnContinue.isEnabled = false
                            binding.progressBar.visibility = View.VISIBLE
                            binding.txtError.visibility = View.GONE
                        }
                        is AuthEntryUIState.Error -> {
                            binding.btnContinue.isEnabled = true
                            binding.progressBar.visibility = View.GONE
                            binding.txtError.text = state.message
                            binding.txtError.visibility = View.VISIBLE
                        }
                        is AuthEntryUIState.NavigateToRegister -> {
                            binding.btnContinue.isEnabled = true
                            binding.progressBar.visibility = View.GONE
                            val intent = Intent(this@AuthEntryActivity, RegisterActivity::class.java).apply {
                                putExtra("EMAIL", state.email)
                            }
                            startActivity(intent)
                            viewModel.resetState()
                        }
                        is AuthEntryUIState.NavigateToLoginPassword -> {
                            binding.btnContinue.isEnabled = true
                            binding.progressBar.visibility = View.GONE
                            val intent = Intent(this@AuthEntryActivity, LoginWithPasswordActivity::class.java).apply {
                                putExtra("EMAIL", state.email)
                            }
                            startActivity(intent)
                            viewModel.resetState()
                        }
                        is AuthEntryUIState.NavigateToLoginOtp -> {
                            binding.btnContinue.isEnabled = true
                            binding.progressBar.visibility = View.GONE
                            val intent = Intent(this@AuthEntryActivity, VerifyOtpActivity::class.java).apply {
                                putExtra("EMAIL", state.email)
                                putExtra("MODE", VerifyOtpActivity.MODE_LOGIN_OTP)
                            }
                            startActivity(intent)
                            viewModel.resetState()
                        }
                    }
                }
            }
        }
    }
}
