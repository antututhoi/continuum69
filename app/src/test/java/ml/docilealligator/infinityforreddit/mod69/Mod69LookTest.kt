package ml.docilealligator.infinityforreddit.mod69

import android.app.Activity
import android.app.Application
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.preference.PreferenceGroupAdapter
import androidx.preference.PreferenceManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.tabs.TabLayout
import com.libRG.CustomTextView
import java.io.File
import ml.docilealligator.infinityforreddit.CustomFontReceiver
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.customtheme.CustomThemeWrapper
import ml.docilealligator.infinityforreddit.customtheme.CustomThemeWrapperReceiver
import ml.docilealligator.infinityforreddit.font.ContentFontFamily
import ml.docilealligator.infinityforreddit.font.ContentFontStyle
import ml.docilealligator.infinityforreddit.font.FontFamily
import ml.docilealligator.infinityforreddit.font.FontStyle
import ml.docilealligator.infinityforreddit.font.TitleFontFamily
import ml.docilealligator.infinityforreddit.font.TitleFontStyle
import ml.docilealligator.infinityforreddit.utils.CustomThemeSharedPreferencesUtils
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Mod69LookTest {
    private lateinit var theme: CustomThemeWrapper
    private lateinit var activity: Activity
    private var width = 0

    private fun start(type: Int, sw: Int = 411) {
        RuntimeEnvironment.setQualifiers("+sw${sw}dp-w${sw}dp-h1600dp-port-xhdpi")
        val app = RuntimeEnvironment.getApplication()
        theme = CustomThemeWrapper(app.getSharedPreferences("l", 0), app.getSharedPreferences("d", 0), app.getSharedPreferences("a", 0))
        theme.setThemeType(type)
        val c = Robolectric.buildActivity(Activity::class.java)
        activity = c.get()
        activity.setTheme(R.style.AppTheme)
        for (s in intArrayOf(
            when (type) {
                CustomThemeSharedPreferencesUtils.AMOLED -> R.style.Theme_Normal_AmoledDark
                CustomThemeSharedPreferencesUtils.DARK -> R.style.Theme_Normal_NormalDark
                else -> R.style.Theme_Normal
            },
            FontStyle.Normal.resId, TitleFontStyle.Normal.resId, ContentFontStyle.Normal.resId,
            FontFamily.Default.resId, TitleFontFamily.Default.resId, ContentFontFamily.Default.resId,
        )) activity.theme.applyStyle(s, true)
        c.create().start().resume().visible()
        width = activity.resources.displayMetrics.widthPixels
    }

    private fun photo(w: Int, h: Int): BitmapDrawable {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), intArrayOf(0xFF3F51B5.toInt(), 0xFF00BCD4.toInt(), 0xFFFF9800.toInt()), null, Shader.TileMode.CLAMP)
        Canvas(b).drawPaint(p)
        return BitmapDrawable(activity.resources, b)
    }

    private fun all(v: View): List<View> = if (v is ViewGroup) listOf(v) + (0 until v.childCount).flatMap { all(v.getChildAt(it)) } else listOf(v)

    private fun id(root: View, start: String): View? = all(root).firstOrNull {
        it.id != View.NO_ID && runCatching { activity.resources.getResourceEntryName(it.id) }.getOrDefault("").startsWith(start)
    }

    private fun post(parent: ViewGroup, layout: Int, sub: String, title: String, image: Boolean, downloaded: Boolean, modern: Boolean, swipe: Boolean = false): View {
        val v = LayoutInflater.from(activity).inflate(layout, parent, false)
        parent.addView(v)
        v.backgroundTintList = ColorStateList.valueOf(theme.cardViewBackgroundColor)
        (id(v, "icon_gif_image_view") as? ImageView)?.setImageDrawable(android.graphics.drawable.GradientDrawable().apply { shape = 1; setColor(0xFF00AA8C.toInt()); setSize(99, 99) })
        (id(v, "subreddit_name_text_view") as? TextView)?.apply { text = sub; setTextColor(theme.subreddit) }
        (id(v, "user_text_view") as? TextView)?.apply { text = "u/someone"; setTextColor(theme.username) }
        (id(v, "post_time_text_view") as? TextView)?.apply { text = "3h"; setTextColor(theme.secondaryTextColor) }
        (id(v, "title_text_view") as? TextView)?.apply { text = title; setTextColor(theme.postTitleColor) }
        (id(v, "content_text_view") as? TextView)?.apply { if (!image) { visibility = View.VISIBLE; text = "The first lines of a text post are shown here so you can see what it is about before you open it. Then it goes on for a while."; setTextColor(theme.postContentColor) } }
        (id(v, "type_text_view") as? CustomTextView)?.apply { text = if (image) "IMAGE" else "TEXT"; setBackgroundColor(if (image) theme.imageTypeBackgroundColor else theme.textTypeBackgroundColor); setBorderColor(Color.TRANSPARENT); setTextColor(theme.postTypeTextColor) }
        (id(v, "flair_custom_text_view") as? CustomTextView)?.apply { visibility = View.VISIBLE; text = "Discussion"; setBackgroundColor(theme.flairBackgroundColor); setBorderColor(Color.TRANSPARENT); setTextColor(theme.flairTextColor) }
        id(v, "progress_bar")?.visibility = View.GONE
        if (image) {
            id(v, "image_wrapper")?.visibility = View.VISIBLE
            (id(v, "image_view_item") as? ImageView)?.apply { visibility = View.VISIBLE; setImageDrawable(photo(800, 420)) }
        }
        val icon = theme.postIconAndInfoColor
        val up = id(v, "upvote_button") as? MaterialButton
        val down = id(v, "downvote_button") as? MaterialButton
        val comments = id(v, "comments_count_button") as? MaterialButton
        val save = id(v, "save_button") as? MaterialButton
        val share = id(v, "share_button") as? MaterialButton
        val score = id(v, "score_text_view") as? TextView
        for (b in listOf(up, down, comments, save, share)) b?.iconTint = ColorStateList.valueOf(icon)
        up?.iconTint = ColorStateList.valueOf(theme.upvoted)
        save?.setIconResource(R.drawable.ic_bookmark_border_grey_24dp)
        comments?.apply { text = "248"; setTextColor(icon) }
        score?.apply { text = "12.4k"; setTextColor(theme.upvoted) }
        if (modern) {
            Mod69Modern.styleFeedItem(v, theme.cardViewBackgroundColor, theme.backgroundColor, theme.primaryTextColor,
                id(v, "icon_gif_image_view") as? ImageView, id(v, "subreddit_name_text_view") as? TextView, id(v, "title_text_view") as? TextView)
        }
        val row = Mod69Ui.attachRow(share ?: up, theme.primaryTextColor)
        if (swipe) { up?.visibility = View.GONE; down?.visibility = View.GONE }
        Mod69Ui.arrangeToolbar(up, score, down, comments)
        row?.setDownloaded(downloaded)
        if (!image) row?.download?.visibility = View.GONE
        if (modern) Mod69Modern.stylePostButtons(up, score, down, comments, save, share, row, icon)
        return v
    }

    private fun save(v: View, name: String) {
        activity.setContentView(v, ViewGroup.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT))
        shadowOf(Looper.getMainLooper()).idle()
        repeat(2) {
            v.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
            v.layout(0, 0, v.measuredWidth, v.measuredHeight)
            shadowOf(Looper.getMainLooper()).idle()
        }
        val b = Bitmap.createBitmap(v.width, minOf(v.height, 3400), Bitmap.Config.ARGB_8888)
        b.eraseColor(theme.backgroundColor)
        v.draw(Canvas(b))
        File("/tmp/shots").mkdirs()
        File("/tmp/shots/$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun feed(modern: Boolean): LinearLayout {
        val l = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        val tabs = TabLayout(activity)
        tabs.setBackgroundColor(theme.colorPrimary)
        if (modern) Mod69Modern.styleTabs(tabs)
        tabs.setSelectedTabIndicatorColor(theme.tabLayoutWithCollapsedCollapsingToolbarTabIndicator)
        tabs.setTabTextColors(theme.tabLayoutWithCollapsedCollapsingToolbarTextColor, theme.tabLayoutWithCollapsedCollapsingToolbarTextColor)
        for (t in listOf("Home", "Popular", "All")) tabs.addTab(tabs.newTab().setText(t))
        l.addView(tabs, LinearLayout.LayoutParams(-1, -2))
        post(l, R.layout.item_post_with_preview, "r/pics", "A long title for a picture post that wraps over two lines on a phone", true, true, modern)
        post(l, R.layout.item_post_text, "r/AskReddit", "What small habit made your day much better?", false, false, modern)
        post(l, R.layout.item_post_with_preview, "r/EarthPorn", "Swipe voting on, arrows hidden", true, false, modern, swipe = true)
        return l
    }

    @Test
    fun feeds() {
        for ((n, t) in listOf("light" to CustomThemeSharedPreferencesUtils.LIGHT, "dark" to CustomThemeSharedPreferencesUtils.DARK, "amoled" to CustomThemeSharedPreferencesUtils.AMOLED)) {
            start(t)
            save(feed(true), "feed_$n")
        }
        start(CustomThemeSharedPreferencesUtils.DARK)
        save(feed(false), "feed_dark_before")
        start(CustomThemeSharedPreferencesUtils.DARK, 340)
        save(feed(true), "feed_dark_small")
    }

    @Test
    fun otherLayouts() {
        start(CustomThemeSharedPreferencesUtils.DARK)
        val l = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        for (x in listOf(R.layout.item_post_card_2_with_preview, R.layout.item_post_card_3_with_preview, R.layout.item_post_compact, R.layout.item_post_compact_2, R.layout.item_post_detail_text)) {
            post(l, x, "r/pics", "A title for this kind of list", x != R.layout.item_post_detail_text, false, true)
        }
        save(l, "layouts_dark")
    }

    @Test
    fun settings() {
        for ((n, t) in listOf("light" to CustomThemeSharedPreferencesUtils.LIGHT, "amoled" to CustomThemeSharedPreferencesUtils.AMOLED)) {
            start(t)
            val screen = PreferenceManager(activity).inflateFromResource(activity, R.xml.mod69_preferences, null)
            for (i in 0 until screen.preferenceCount) (screen.getPreference(i) as? CustomThemeWrapperReceiver)?.setCustomThemeWrapper(theme)
            val r = RecyclerView(activity)
            r.layoutManager = LinearLayoutManager(activity)
            r.adapter = PreferenceGroupAdapter(screen)
            r.addItemDecoration(Mod69SettingsLook(theme))
            r.layoutParams = FrameLayout.LayoutParams(width, 2400)
            val f = FrameLayout(activity)
            f.addView(r)
            save(f, "settings_$n")
        }
    }

    @Test
    fun sheets() {
        for ((n, t) in listOf("light" to CustomThemeSharedPreferencesUtils.LIGHT, "amoled" to CustomThemeSharedPreferencesUtils.AMOLED)) {
            start(t)
            val f = FrameLayout(activity)
            f.background = MaterialShapeDrawable.createWithElevationOverlay(activity)
            val c = LayoutInflater.from(activity).inflate(R.layout.fragment_post_options_bottom_sheet, f, false)
            f.addView(c)
            Mod69Modern.styleSheet(f, c, theme.backgroundColor)
            save(f, "sheet_$n")
        }
    }
}
