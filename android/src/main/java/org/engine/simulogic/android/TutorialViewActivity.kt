package org.engine.simulogic.android

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import io.noties.markwon.Markwon
import io.noties.markwon.core.CorePlugin
import io.noties.markwon.ext.tables.TablePlugin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.engine.simulogic.R
import kotlin.math.abs
import androidx.core.view.isVisible
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.image.ImagesPlugin
import io.noties.markwon.image.file.FileSchemeHandler
import io.noties.markwon.image.glide.GlideImagesPlugin
import io.noties.markwon.image.network.NetworkSchemeHandler
import io.noties.markwon.image.network.OkHttpNetworkSchemeHandler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.engine.simulogic.android.circuits.storage.UserSettings
import org.engine.simulogic.android.helpers.ActivityHelpers

class TutorialViewActivity:AppCompatActivity() {
    private var isPremiumUser = false
    private val userSettings = UserSettings()
    override fun onCreate(savedInstanceState: Bundle?) {
        runBlocking {
            ActivityHelpers.getTheme(userSettings, this@TutorialViewActivity)
            isPremiumUser = userSettings.getDataBoolean(this@TutorialViewActivity, UserSettings.PREMIUM_USER,false).first()
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutorial_view)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT))
        ActivityHelpers.setStatusBarColor(window, ActivityHelpers.getThemeResourceID(this, com.google.android.material.R.attr.backgroundColor))
        val markdownTextView = findViewById<TextView>(R.id.tutorial_view)
        val bottomNavigationOptions = findViewById<View>(R.id.bottom_navigation_options)
        val slideOutAnim = AnimationUtils.loadAnimation(this, R.anim.slide_out)
        val slideInAnim = AnimationUtils.loadAnimation(this, R.anim.slide_in)
        val tutorialTitle = intent.getStringExtra("title").toString()
        val tutorialDescription = intent.getStringExtra("description").toString()
        val tutorialPath = intent.getStringExtra("path").toString()
        findViewById<Toolbar>(R.id.toolbar).also {
            it.title = tutorialTitle
            it.setNavigationOnClickListener {
                finish()
            }
        }

        Markwon.builder(this)
            .usePlugin(CorePlugin.create())
            .usePlugin(TablePlugin.create(this))
            .usePlugin(ImagesPlugin.create { it.addSchemeHandler(FileSchemeHandler.createWithAssets(this)) }).build().also { markwon ->
            lifecycleScope.launch {
                val content = withContext(Dispatchers.IO){
                    assets.open(tutorialPath).bufferedReader().use { it.readText() }
                }
                markwon.setMarkdown(markdownTextView,content)
            }
        }
        slideOutAnim.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {
                bottomNavigationOptions.visibility = View.VISIBLE
            }
            override fun onAnimationEnd(animation: Animation?) {
                bottomNavigationOptions.clearAnimation()
                bottomNavigationOptions.visibility = View.GONE
            }
            override fun onAnimationRepeat(animation: Animation?) {}
        })

        slideInAnim.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {
                bottomNavigationOptions.visibility = View.VISIBLE
            }
            override fun onAnimationEnd(animation: Animation?) {
                bottomNavigationOptions.clearAnimation()
                bottomNavigationOptions.visibility = View.VISIBLE
            }
            override fun onAnimationRepeat(animation: Animation?) {}
        })


        findViewById<NestedScrollView>(R.id.scrollView).also { scrollView ->
            scrollView.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, newScrollY, _, oldScrollY ->
                val diff = newScrollY - oldScrollY
                if (diff > 0 && abs(diff) > 10 && bottomNavigationOptions.isVisible) {
                    if (bottomNavigationOptions.animation != null && bottomNavigationOptions.animation.hasEnded()) {
                        bottomNavigationOptions.startAnimation(slideOutAnim)
                    } else if (bottomNavigationOptions.animation == null) {
                        bottomNavigationOptions.startAnimation(slideOutAnim)
                    }

                } else if (diff < 0 && abs(diff) > 10 && !bottomNavigationOptions.isVisible) {
                    if (bottomNavigationOptions.animation != null && bottomNavigationOptions.animation.hasEnded()) {
                        bottomNavigationOptions.startAnimation(slideInAnim)
                    } else if (bottomNavigationOptions.animation == null) {
                        bottomNavigationOptions.startAnimation(slideInAnim)
                    }
                }
            })
        }
    }
}
