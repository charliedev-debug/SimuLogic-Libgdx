package org.engine.simulogic.android.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textview.MaterialTextView
import org.engine.simulogic.R
import org.engine.simulogic.android.TutorialViewActivity
import org.engine.simulogic.android.ui.models.TutorialListItem

class TutorialListAdapter : RecyclerView.Adapter<TutorialListAdapter.TutorialListViewHolder>(){

    private val data = mutableListOf<TutorialListItem>()
    inner class TutorialListViewHolder(view: View): RecyclerView.ViewHolder(view){
        fun initView(position:Int){
            data[position].also { item->
                itemView.findViewById<MaterialTextView>(R.id.title).text = item.title
                itemView.findViewById<MaterialTextView>(R.id.description).text = item.description
                itemView.findViewById<MaterialCardView>(R.id.cardView).setOnClickListener {
                    Intent(itemView.context, TutorialViewActivity::class.java).also { intent->
                        intent.putExtra("title",item.title)
                        intent.putExtra("description",item.description)
                        intent.putExtra("path",item.path)
                        itemView.context.startActivity(intent)
                    }
                }
            }
        }
    }

    fun insert(item: TutorialListItem){
        data.add(item)
    }

    fun insert(title:String, description:String){
        insert(TutorialListItem(title,description))
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TutorialListViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.tutorial_list_layout,parent,false)
        return TutorialListViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TutorialListViewHolder,
        position: Int
    ) {
         holder.initView(position)
    }

    override fun getItemCount(): Int {
        return data.size
    }


}
