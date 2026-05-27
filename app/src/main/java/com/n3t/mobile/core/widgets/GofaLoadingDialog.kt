package com.n3t.mobile.core.widgets

import android.app.Activity
import android.app.AlertDialog
import com.n3t.mobile.R

/** Mo ta vai tro cua GofaLoadingDialog trong module hien tai. */
class GofaLoadingDialog(
    private val activity: Activity
) {
    private var dialog: AlertDialog? = null

    /** Xu ly nghiep vu cua ham show. */
    fun show() {
        val builder = AlertDialog.Builder(activity, R.style.Gofa_Dialog)

        val inflater = activity.layoutInflater
        val view = inflater.inflate(R.layout.gofa_loading, null)

        builder.setView(view)
        builder.setCancelable(false)
        dialog = builder.create()

        dialog?.show()
    }

    /** Xu ly nghiep vu cua ham hide. */
    fun hide() {
        dialog?.dismiss()
    }
}

