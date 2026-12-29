package org.engine.simulogic.android.tutorials

import android.content.Context
import okio.IOException
import org.engine.simulogic.android.ui.models.TutorialListItem
import org.json.JSONArray

class AppWalkthroughManager {

  companion object{
      const val SOURCE_FOLDER = "tutorials/app_walkthrough"
      const val IMAGES_FOLDER = "${SOURCE_FOLDER}/images"
      const val DATA_FILE = "${SOURCE_FOLDER}/data.json"
  }
   val tutorialList = mutableListOf<TutorialListItem>()
    fun load(context: Context){

        var tutorialJSONText: String
        try {
            context.assets.open(DATA_FILE).bufferedReader().readText().also { text->
                tutorialJSONText = text
            }
            JSONArray(tutorialJSONText).also { jSONArray ->
                for (i in 0 until jSONArray.length()){
                    jSONArray.getJSONObject(i).also { obj->
                    tutorialList.add(TutorialListItem(obj.get("title").toString(),obj.get("description").toString(), obj.get("path").toString()))
                    }
                }
            }
        }catch (io: IOException){
            io.printStackTrace()
        }
    }
}
