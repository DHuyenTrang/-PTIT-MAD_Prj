package com.n3t.mobile.utils.extensions

import android.view.View

/** Xu ly nghiep vu cua ham View. */
fun View.visibleWithFadeAnimation(isVisible: Boolean, duration: Long = 300) {
    if (isVisible) {
        if (this.visibility != View.VISIBLE) {
            this.alpha = 0f
            this.visibility = View.VISIBLE
            this.animate()
                .alpha(1f)
                .setDuration(duration)
                .setListener(null)
        }
    } else {
        if (this.visibility == View.VISIBLE) {
            this.animate()
                .alpha(0f)
                .setDuration(duration)
                .setListener(object : android.animation.AnimatorListenerAdapter() {
                    /** Xu ly nghiep vu cua ham onAnimationEnd. */
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        this@visibleWithFadeAnimation.visibility = View.GONE
                    }
                })
        }
    }
}

/** Xu ly nghiep vu cua ham View. */
fun View.visibleWithScaleAnimation(isVisible: Boolean, duration: Long = 300) {
    if (isVisible) {
        if (this.visibility != View.VISIBLE) {
            this.scaleX = 0f
            this.scaleY = 0f
            this.visibility = View.VISIBLE
            this.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(duration)
                .setListener(null)
        }
    } else {
        if (this.visibility == View.VISIBLE) {
            this.animate()
                .scaleX(0f)
                .scaleY(0f)
                .setDuration(duration)
                .setListener(object : android.animation.AnimatorListenerAdapter() {
                    /** Xu ly nghiep vu cua ham onAnimationEnd. */
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        this@visibleWithScaleAnimation.visibility = View.GONE
                    }
                })
        }
    }
}
