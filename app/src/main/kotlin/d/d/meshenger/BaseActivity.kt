/*
* Copyright (C) 2025 Meshenger Contributors
* SPDX-License-Identifier: GPL-3.0-or-later
*/

package d.d.meshenger

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

/*
 * Base class for every Activity
*/
open class BaseActivity : AppCompatActivity() {
    private var currentTheme = R.style.AppTheme_SkyBlue
    private var ksLanguage = "fa"

    override fun attachBaseContext(newBase: Context) {
        ksLanguage = KsLanguage.get(newBase)
        super.attachBaseContext(KsLanguage.wrap(newBase))
    }

    fun setDefaultNightMode(nightMode: String) {
        defaultNightMode = when (nightMode) {
            "on" -> AppCompatDelegate.MODE_NIGHT_YES
            "off" -> AppCompatDelegate.MODE_NIGHT_NO
            "auto" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                } else {
                    AppCompatDelegate.MODE_NIGHT_AUTO_BATTERY
                }
            else -> {
                Log.e(this, "Unknown night mode setting: $nightMode")
                return
            }
        }
    }

    fun setDefaultThemeName(themeName: String) {
        defaultThemeName = when (themeName) {
            "fire_red" -> R.style.AppTheme_FireRed
            "grass_green" -> R.style.AppTheme_GrassGreen
            "sky_blue" -> R.style.AppTheme_SkyBlue
            "night_grey" -> R.style.AppTheme_NightGrey
            else -> {
                Log.e(this, "Unknown theme name: $themeName")
                R.style.AppTheme_SkyBlue
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (javaClass.simpleName == "MainActivity") {
            window.decorView.post {
                val host = findViewById<android.view.ViewGroup>(android.R.id.content)
                if (host is android.widget.FrameLayout && host.findViewWithTag<android.view.View>("ks_chat_shortcut") == null) {
                    val density = resources.displayMetrics.density
                    val shortcut = android.widget.TextView(this).apply {
                        tag = "ks_chat_shortcut"
                        text = if (KsLanguage.get(this@BaseActivity) == "en") "Chats" else "گفتگوها"
                        textSize = 15f
                        gravity = android.view.Gravity.CENTER
                        setTextColor(android.graphics.Color.WHITE)
                        setBackgroundResource(R.drawable.ks_button)
                        elevation = 6f * density
                        setOnClickListener { startActivity(android.content.Intent(this@BaseActivity, KsLocalChatActivity::class.java)) }
                    }
                    val lp = android.widget.FrameLayout.LayoutParams((106*density).toInt(), (52*density).toInt(), android.view.Gravity.BOTTOM or android.view.Gravity.LEFT)
                    lp.leftMargin = (18*density).toInt()
                    lp.bottomMargin = (20*density).toInt()
                    host.addView(shortcut,lp)
                }
            }
        }

        if (ksLanguage != KsLanguage.get(this)) {
            recreate()
            return
        }
        if (currentTheme != defaultThemeName) {
            currentTheme = defaultThemeName
            recreate()
        }
    }

    // set theme and night mode
    override fun onCreate(savedInstanceState: Bundle?) {
        if (currentTheme != defaultThemeName) {
            currentTheme = defaultThemeName
            setTheme(defaultThemeName)
        }

        if (defaultNightMode != AppCompatDelegate.getDefaultNightMode()) {
            Log.d(this, "Change night mode to $defaultNightMode")
            AppCompatDelegate.setDefaultNightMode(defaultNightMode)
        }

        super.onCreate(savedInstanceState)
    }

    companion object {
        private var defaultNightMode = AppCompatDelegate.getDefaultNightMode()
        private var defaultThemeName = R.style.AppTheme_SkyBlue

        fun isNightmodeEnabled(context: Context): Boolean {
            val mode = context.resources?.configuration?.uiMode?.and(Configuration.UI_MODE_NIGHT_MASK)
            return (mode == Configuration.UI_MODE_NIGHT_YES)
        }
    }
}
