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

/** Man hinh tao mat khau cho email chua dang ky va gui OTP xac thuc. */
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: RegisterViewModel by viewModel()

    private var email: String = ""

    /** Khoi tao binding, nhan email tu AuthEntryActivity va thiet lap listener/state observer. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Email da duoc kiem tra o AuthEntryActivity nen chi hien thi va khoa sua.
        email = intent.getStringExtra("EMAIL") ?: ""
        if (email.isNotEmpty()) {
            binding.etEmail.setText(email)
            binding.etEmail.isEnabled = false // Khong cho sua email de giu dung luong da validate.
        }

        setupListeners()
        observeViewModel()
    }

    /** Validate mat khau dang ky va gui OTP khi thong tin hop le. */
    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val password = binding.etCurrentPassword.text.toString().trim()

            var isValid = true

            // Email da duoc validate o man hinh truoc, o day chi chan truong hop bi thieu.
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

    /** Lang nghe ket qua gui OTP de hien loi hoac chuyen sang man hinh VerifyOtpActivity. */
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
                            // Chuyen sang man hinh OTP voi che do dang ky de tao tai khoan moi.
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
