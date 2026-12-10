package org.engine.simulogic.android.views.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import org.engine.simulogic.R
import org.engine.simulogic.android.circuits.storage.DataTransferObject
import org.engine.simulogic.android.ui.adapters.RecentAdapter
import org.engine.simulogic.android.ui.models.RecentItem

class ProjectListDialog(context: Context,private val listener:RecentAdapter.OnItemClickListener): Dialog(context)  {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val view = layoutInflater.inflate(R.layout.cusom_project_list_dialog_layout,null)
        val projectList = view.findViewById<RecyclerView>(R.id.projectList)
        val dismissButton = view.findViewById<MaterialButton>(R.id.dismiss)
        val projectListAdapter = RecentAdapter().apply {
            shareEnabled = false
            DataTransferObject().listProjects(context).forEach {
                add(it.title,it.path, it.description, it.lastModified, canDelete = false)
            }
        }
        projectListAdapter.addListener(listener)
        projectListAdapter.addListener(object : RecentAdapter.OnItemClickListener{
            override fun onClick(item: RecentItem) {
                dismiss()
            }

            override fun onDelete(item: RecentItem, index: Int) {

            }
        })

        projectList.apply {
            layoutManager = LinearLayoutManager(this.context, LinearLayoutManager.VERTICAL,false)
            adapter = projectListAdapter
        }
        dismissButton.setOnClickListener {
            dismiss()
        }
        this.setContentView(view)
    }

    override fun onStart() {
        super.onStart()
        val width: Int = context.resources.getDimensionPixelSize(R.dimen.popup_width)
        window?.setLayout(width, ViewGroup.LayoutParams.MATCH_PARENT)
        window?.setBackgroundDrawableResource(R.color.transparent)
    }
}
