package org.engine.simulogic.android
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.engine.simulogic.R
import org.engine.simulogic.android.circuits.storage.UserSettings
import org.engine.simulogic.android.helpers.ActivityHelpers
import org.engine.simulogic.android.tutorials.AppWalkthroughManager
import org.engine.simulogic.android.ui.adapters.TutorialListAdapter

class TutorialListActivity :AppCompatActivity(){
    private var isPremiumUser = false
    private val userSettings = UserSettings()
    override fun onCreate(savedInstanceState: Bundle?) {
        runBlocking {
            ActivityHelpers.getTheme(userSettings, this@TutorialListActivity)
            isPremiumUser = userSettings.getDataBoolean(this@TutorialListActivity, UserSettings.PREMIUM_USER,false).first()
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutorial_list)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT))
        ActivityHelpers.setStatusBarColor(window, ActivityHelpers.getThemeResourceID(this, com.google.android.material.R.attr.backgroundColor))
        findViewById<Toolbar>(R.id.toolbar).setNavigationOnClickListener {
            finish()
        }
         AppWalkthroughManager().also { appWalkthroughManager ->
             val tutorialListRecyclerView = findViewById<RecyclerView>(R.id.tutorial_list)
             val tutorialListAdapter = TutorialListAdapter()
             tutorialListRecyclerView.layoutManager = LinearLayoutManager(this)
             appWalkthroughManager.load(this@TutorialListActivity)
             appWalkthroughManager.tutorialList.onEach {
                 tutorialListAdapter.insert(it)
             }
             tutorialListRecyclerView.adapter = tutorialListAdapter
        }

    }
}
