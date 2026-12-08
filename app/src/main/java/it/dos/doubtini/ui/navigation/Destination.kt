package it.dos.doubtini.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import it.dos.doubtini.R

enum class Destination(
    val route: String,
    @param:StringRes @get:StringRes val title: Int,
    @param:DrawableRes @get:DrawableRes val icon: Int,
) {
    HOME("home", R.string.nav_home, R.drawable.ic_home),
    PRODUCTS("products", R.string.nav_products, R.drawable.ic_products),
    VENUES("venues", R.string.nav_venues, R.drawable.ic_venues),
    DIARY("diary", R.string.nav_diary, R.drawable.ic_diary),
    SETTINGS("settings", R.string.settings_title, R.drawable.ic_settings),
    NEW_EXPERIENCE("new_experience", R.string.new_experience, R.drawable.ic_add);

    companion object {
        val main = listOf(HOME, PRODUCTS, VENUES, DIARY)
    }
}
