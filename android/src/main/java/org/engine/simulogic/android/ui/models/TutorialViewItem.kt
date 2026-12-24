package org.engine.simulogic.android.ui.models

data class TutorialViewItem(val type: Int, var title: String, var text: String, var src:String){

    companion object{
        const val TYPE_TITLE = 0
        const val TYPE_HEADING = 1
        const val TYPE_PARAGRAPH = 2
        const val TYPE_IMAGE = 3
    }
}
