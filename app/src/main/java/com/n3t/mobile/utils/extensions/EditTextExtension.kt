package com.n3t.mobile.utils.extensions

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

/** Xu ly nghiep vu cua ham EditText. */
fun EditText.afterTextChanged(afterTextChanged: (String) -> Unit) {
    this.addTextChangedListener(object : TextWatcher {
        /** Xu ly nghiep vu cua ham afterTextChanged. */
        override fun afterTextChanged(editable: Editable?) {
            afterTextChanged.invoke(editable.toString())
        }

        /** Xu ly nghiep vu cua ham beforeTextChanged. */
        override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

        /** Xu ly nghiep vu cua ham onTextChanged. */
        override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
    })
}

/** Xu ly nghiep vu cua ham EditText. */
fun EditText.onTextChanged(onTextChanged: (String) -> Unit) {
    this.addTextChangedListener(object : TextWatcher {
        /** Xu ly nghiep vu cua ham afterTextChanged. */
        override fun afterTextChanged(editable: Editable?) {}

        /** Xu ly nghiep vu cua ham beforeTextChanged. */
        override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

        /** Xu ly nghiep vu cua ham onTextChanged. */
        override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
            onTextChanged.invoke(s.toString())
        }
    })
}

