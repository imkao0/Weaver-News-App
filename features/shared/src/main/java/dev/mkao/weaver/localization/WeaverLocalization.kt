package dev.mkao.weaver.localization

import android.content.Context
import com.localization.sdk.generated.BundledCatalog
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccore.LocalePreferenceStore
import com.localization.sdk.loccore.LocalizationInjection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists the manual in-app locale override across process restarts.
 * The SDK's built-in [com.localization.sdk.loccore.AndroidLocalePreferenceStore]
 * is memory-only, so Weaver keeps its own SharedPreferences-backed store.
 */
private class WeaverLocalePreferenceStore(context: Context) : LocalePreferenceStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _override = MutableStateFlow(
        prefs.getString(KEY_OVERRIDE, null)?.let { LocaleTag.parseOrNull(it) },
    )
    val overrideFlow: StateFlow<LocaleTag?> = _override.asStateFlow()

    override fun getOverride(): LocaleTag? = _override.value

    override fun setOverride(locale: LocaleTag?) {
        _override.value = locale
        prefs.edit().apply {
            if (locale == null) {
                remove(KEY_OVERRIDE)
            } else {
                putString(KEY_OVERRIDE, locale.tag)
            }
        }.apply()
    }

    private companion object {
        const val PREFS_NAME = "weaver_localization"
        const val KEY_OVERRIDE = "locale_override"
    }
}

/**
 * Bootstrap for the Localization SDK (`com.github.imkao0.multiplatform-Localization`).
 *
 * The string catalogs are generated at build time by `compileCatalogs`
 * (loc-gradle-plugin) from `:resources` `values/strings.xml` into
 * [BundledCatalog]. Call [initialize] once from `Application.onCreate`,
 * before any composable reads [com.localization.sdk.loccompose.LocalLocalization].
 */
object WeaverLocalization {

    private lateinit var store: WeaverLocalePreferenceStore

    /** Effective UI locale (override if set, otherwise system locale). */
    val localeFlow: StateFlow<LocaleTag>
        get() = LocalizationInjection.instance.localeManager.localeFlow

    /** Manual in-app override, or `null` when following the system locale. */
    val localeOverride: StateFlow<LocaleTag?>
        get() = store.overrideFlow

    /** Locales that ship a string catalog, excluding pseudo-variants like `night`. */
    val supportedLocales: Set<LocaleTag>
        get() = LocalizationInjection.instance.localeManager.supportedLocales
            .filter { it.language != "night" }
            .toSet()

    fun initialize(context: Context) {
        store = WeaverLocalePreferenceStore(context.applicationContext)
        LocalizationInjection.initialize(
            catalogSet = BundledCatalog.INSTANCE,
            defaultLocale = LocaleTag.parse("en"),
            preferenceStore = store,
        )
    }

    /** Sets a manual UI-locale override, or `null` to follow the system locale. */
    fun setLocale(locale: LocaleTag?) {
        LocalizationInjection.instance.localeManager.setOverride(locale)
    }

    /** Native display name for picker UI; falls back to the BCP-47 tag. */
    fun displayName(tag: LocaleTag): String = when (tag.language) {
        "en" -> "English"
        "de" -> "Deutsch"
        "es" -> "Español"
        "fr" -> "Français"
        "hi" -> "हिन्दी"
        else -> tag.tag
    }
}
