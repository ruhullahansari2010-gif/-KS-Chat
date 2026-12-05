/* SPDX-License-Identifier: GPL-3.0-or-later */
package d.d.meshenger

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object KsLanguage {
    fun get(context: Context): String = context.getSharedPreferences("ks_ui", Context.MODE_PRIVATE)
        .getString("language", "fa") ?: "fa"
    fun set(context: Context, language: String) {
        context.getSharedPreferences("ks_ui", Context.MODE_PRIVATE).edit().putString("language", language).apply()
    }
    fun wrap(context: Context): Context {
        val locale = Locale.forLanguageTag(get(context))
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}
