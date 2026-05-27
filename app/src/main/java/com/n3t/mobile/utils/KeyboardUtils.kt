package com.n3t.mobile.utils

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat

/** Mo ta vai tro cua KeyboardUtils trong module hien tai. */
object KeyboardUtils {
    /** Xu ly nghiep vu cua ham hideKeyboard. */
    fun hideKeyboard(context: Context, view: View) {
        val imm = ContextCompat.getSystemService(context, InputMethodManager::class.java)
        imm!!.hideSoftInputFromWindow(view.windowToken, 0)
    }

    /** Xu ly nghiep vu cua ham hideKeyboard. */
    fun hideKeyboard(context: Context) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0)
    }

    /** Xu ly nghiep vu cua ham showKeyboard. */
    fun showKeyboard(view: View) {
        val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
    }

    /** Xu ly nghiep vu cua ham showKeyboard. */
    fun showKeyboard(context: Context) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0)
    }
}

