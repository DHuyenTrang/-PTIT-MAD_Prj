package com.n3t.mobile.core.widgets.pin_view

import android.text.Selection
import android.text.Spannable
import android.text.method.MovementMethod
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.TextView

/** Mo ta vai tro cua DefaultMovementMethod trong module hien tai. */
internal class DefaultMovementMethod private constructor() : MovementMethod {
	/** Xu ly nghiep vu cua ham initialize. */
	override fun initialize(widget: TextView, text: Spannable) {
		// It will mark the IMM as openable
		Selection.setSelection(text, 0)
	}

	/** Xu ly nghiep vu cua ham onKeyDown. */
	override fun onKeyDown(
		widget: TextView,
		text: Spannable,
		keyCode: Int,
		event: KeyEvent,
	): Boolean {
		return false
	}

	/** Xu ly nghiep vu cua ham onKeyUp. */
	override fun onKeyUp(
		widget: TextView,
		text: Spannable,
		keyCode: Int,
		event: KeyEvent,
	): Boolean {
		return false
	}

	/** Xu ly nghiep vu cua ham onKeyOther. */
	override fun onKeyOther(view: TextView, text: Spannable, event: KeyEvent): Boolean {
		return false
	}

	/** Xu ly nghiep vu cua ham onTakeFocus. */
	override fun onTakeFocus(widget: TextView, text: Spannable, direction: Int) {}
	/** Xu ly nghiep vu cua ham onTrackballEvent. */
	override fun onTrackballEvent(widget: TextView, text: Spannable, event: MotionEvent): Boolean {
		return false
	}

	/** Xu ly nghiep vu cua ham onTouchEvent. */
	override fun onTouchEvent(widget: TextView, text: Spannable, event: MotionEvent): Boolean {
		return false
	}

	/** Xu ly nghiep vu cua ham onGenericMotionEvent. */
	override fun onGenericMotionEvent(
		widget: TextView,
		text: Spannable,
		event: MotionEvent,
	): Boolean {
		return false
	}

	/** Xu ly nghiep vu cua ham canSelectArbitrarily. */
	override fun canSelectArbitrarily(): Boolean {
		return false
	}

	companion object {
		private var sInstance: DefaultMovementMethod? = null
		val instance: MovementMethod?
			get() {
				if (sInstance == null) {
					sInstance = DefaultMovementMethod()
				}
				return sInstance
			}
	}
}
