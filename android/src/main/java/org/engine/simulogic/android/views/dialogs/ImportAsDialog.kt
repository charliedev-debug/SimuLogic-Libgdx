package org.engine.simulogic.android.views.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import org.engine.simulogic.R

class ImportAsDialog(context: Context,private val listener: ImportModeListener) : Dialog(context) {

    companion object{
        const val MASKED_IC = 0
        const val UNMASKED_IC = 1
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.custom_import_as_dialog_layout)
        val maskIcView = findViewById<View>(R.id.mask_ic)
        val unMaskIcView = findViewById<View>(R.id.unmask_ic)
        maskIcView.setOnClickListener {
            listener.mode(MASKED_IC)
            dismiss()
        }
        unMaskIcView.setOnClickListener {
            listener.mode(UNMASKED_IC)
            dismiss()
        }
    }

    override fun onStart() {
        super.onStart()
        val width: Int = context.resources.getDimensionPixelSize(R.dimen.popup_width)
        window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        window?.setBackgroundDrawableResource(R.color.transparent)
    }
    interface ImportModeListener{
        fun mode(id: Int)
    }
}
