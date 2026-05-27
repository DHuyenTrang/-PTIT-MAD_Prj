package com.n3t.mobile.ui.verify_otp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.n3t.mobile.databinding.ActivityVerifyOtpBinding
import com.n3t.mobile.data.model.authen.verify_otp.VerifyOTPRequest
import com.n3t.mobile.ui.dashboard.DashboardActivity
import com.n3t.mobile.view_model.authen.verify_otp.VerifyOtpUIState
import com.n3t.mobile.view_model.authen.verify_otp.VerifyOtpViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Man hinh nhap OTP dung chung cho dang ky tai khoan va dang nhap bang OTP. */
class VerifyOtpActivity : AppCompatActivity() {

    companion object {
        const val MODE_REGISTER = "REGISTER"
        const val MODE_LOGIN_OTP = "LOGIN_OTP"
    }

    private lateinit var binding: ActivityVerifyOtpBinding
    private val viewModel: VerifyOtpViewModel by viewModel()

    private var email: String = ""
    private var passwordStr: String = ""
    private var mode: String = MODE_REGISTER

    /** Lay du lieu tu Intent, hien email nhan OTP va khoi tao listener/state observer. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerifyOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        email = intent.getStringExtra("EMAIL") ?: ""
        passwordStr = intent.getStringExtra("PASSWORD") ?: ""
        mode = intent.getStringExtra("MODE") ?: MODE_REGISTER

        binding.textViewPhoneNumber.text = email

        setupListeners()
        observeViewModel()
    }

    /** Gan su kien quay lai, gui lai OTP va tu dong xac thuc khi nhap du 6 ky tu. */
    private fun setupListeners() {
        binding.buttonBack.setOnClickListener { finish() }

        binding.btnResendOtp.setOnClickListener {
            viewModel.resendOtp(email)
        }

        binding.otpPinView.addTextChangedListener(object : TextWatcher {
            /** Khong can xu ly truoc khi noi dung OTP thay doi. */
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            /** Khong can xu ly trong luc noi dung OTP dang thay doi. */
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            /** Khi du 6 ky tu OTP thi tao request va goi dung luong dang ky/dang nhap. */
            override fun afterTextChanged(s: Editable?) {
                val otpCode = s.toString()
                if (otpCode.length == 6) {
                    binding.otpPinView.isEnabled = false
                    val request = VerifyOTPRequest(
                        email = email,
                        otpCode = otpCode,
                        password = if (mode == MODE_REGISTER) passwordStr else null,
                        displayName = if (mode == MODE_REGISTER) email.substringBefore("@") else null,
                    )

                    when (mode) {
                        MODE_REGISTER -> viewModel.registerWithOtp(request)
                        MODE_LOGIN_OTP -> viewModel.verifyLoginOtp(request)
                    }
                }
            }
        })
    }

    /** Lang nghe state de mo/khoa o OTP, hien loi, gui lai OTP hoac vao Dashboard. */
    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is VerifyOtpUIState.Idle -> {
                            binding.otpPinView.isEnabled = true
                        }
                        is VerifyOtpUIState.Loading -> {
                            binding.textViewErrorOtp.visibility = View.GONE
                        }
                        is VerifyOtpUIState.Error -> {
                            binding.otpPinView.isEnabled = true
                            binding.textViewErrorOtp.visibility = View.VISIBLE
                            binding.textViewErrorOtp.text = state.message
                            binding.otpPinView.setText("")
                        }
                        is VerifyOtpUIState.Success -> {
                            // Token da duoc ViewModel luu, Activity chi can mo Dashboard.
                            val intent = Intent(
                                this@VerifyOtpActivity,
                                DashboardActivity::class.java
                            ).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(intent)
                            finish()
                        }
                        is VerifyOtpUIState.OtpResent -> {
                            binding.otpPinView.isEnabled = true
                            Toast.makeText(
                                this@VerifyOtpActivity,
                                "Đã gửi lại mã OTP",
                                Toast.LENGTH_SHORT
                            ).show()
                            viewModel.resetState()
                        }
                    }
                }
            }
        }
    }
}
