package com.n3t.mobile.core.widgets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Bitmap.createBitmap
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View.MeasureSpec
import androidx.constraintlayout.widget.ConstraintLayout
import com.n3t.mobile.R
import com.n3t.mobile.databinding.VoiceOverlayWidgetBinding

/** Mo ta vai tro cua VoiceAssistantOverlayWidget trong module hien tai. */
class VoiceAssistantOverlayWidget(
    context: Context,
    attrs: AttributeSet?
) : ConstraintLayout(context, attrs) {
    var binding: VoiceOverlayWidgetBinding? = null
    var onCloseClick: (() -> Unit)? = null

    init {
        binding =
            VoiceOverlayWidgetBinding.inflate(LayoutInflater.from(context), this, true)
        val attributes =
            context.obtainStyledAttributes(attrs, R.styleable.VoiceAssistantOverlayWidget)
        try {
            updateUI()
        } finally {
            attributes.recycle()
        }
    }

    /** Xu ly nghiep vu cua ham updateUI. */
    private fun updateUI() {
        binding?.let {
            it.ivStopGoGpt.setOnClickListener {
                onCloseClick?.invoke()
            }
        }
    }

    /** Xu ly nghiep vu cua ham changeRecongizedText. */
    fun changeRecongizedText(text: String) {
        binding?.tvStateGoGpt?.text = text
    }

    /** Xu ly nghiep vu cua ham onChangebotInteractionState. */
    fun onChangebotInteractionState(state: InteractionState) {
        when (state) {
            InteractionState.NONE -> {
                binding?.tvStateGoGpt?.text =
                    context?.getString(R.string.listening) ?: "Đang lắng nghe"
                binding?.animationView?.apply {
                    setAnimation(R.raw.voice_wave)
                    playAnimation()
                }
            }
            InteractionState.LISTENING -> {
                binding?.tvStateGoGpt?.text = context?.getString(R.string.listening) ?: "Đang lắng nghe"
                binding?.animationView?.apply {
                    setAnimation(R.raw.voice_wave)
                    playAnimation()
                }
            }
            InteractionState.PROCESSING -> {
                binding?.animationView?.apply {
                    setAnimation(R.raw.loading_ai)
                    playAnimation()
                }
            }
            InteractionState.RESPONDING -> {
                binding?.tvStateGoGpt?.text =
                    context?.getString(R.string.responding) ?: "Đang phản hồi"
                binding?.animationView?.apply {
                    setAnimation(R.raw.voice_wave)
                    playAnimation()
                }
            }
        }
    }

    /** Xu ly nghiep vu cua ham renderFrame. */
    fun renderFrame(progress: Float) {
        binding?.animationView?.setProgress(progress.coerceIn(0f, 1f))
    }

    /** Xu ly nghiep vu cua ham toBitmap. */
    fun toBitmap(): Bitmap {
        if (width == 0 || height == 0) {
            // Nếu view chưa được layout thì cần đo và layout trước
            measure(
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            )
            layout(0, 0, measuredWidth, measuredHeight)
        }

        val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        draw(canvas)
        return bitmap
    }
}