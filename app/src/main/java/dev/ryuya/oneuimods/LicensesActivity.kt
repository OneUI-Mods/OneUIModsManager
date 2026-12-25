package dev.ryuya.oneuimods

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.R as M
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.DynamicColors
import com.google.android.material.color.MaterialColors
import com.google.android.material.divider.MaterialDivider
import com.google.android.material.snackbar.Snackbar
import java.io.IOException
import org.json.JSONArray
import org.json.JSONException

internal fun licenseText(item: org.json.JSONObject, read: (String) -> String): String {
    val body = read(item.getString("asset"))
    val common = item.optString("commonAsset")
    return if (common.isBlank()) body else body.trimEnd() + "\n\n" + read(common)
}

class LicensesActivity : AppCompatActivity() {
    private lateinit var toolbar: MaterialToolbar
    private lateinit var content: LinearLayout
    private lateinit var scroll: ScrollView
    private var query = ""
    private var showingNotice = false

    override fun onCreate(state: Bundle?) {
        if (isMaterialYouEnabled(this)) DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(state)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.license_screen)
        toolbar = requireViewById(R.id.catalog_toolbar)
        content = requireViewById(R.id.catalog_content)
        scroll = requireViewById(R.id.catalog_scroll)
        toolbar.setNavigationOnClickListener { finish() }
        toolbar.setTitle(R.string.legal_title)
        val root = toolbar.parent as View
        val darkIcons = ColorUtils.calculateLuminance(color(M.attr.colorSurface)) > 0.5
        WindowCompat.getInsetsController(window, root).apply {
            isAppearanceLightStatusBars = darkIcons
            isAppearanceLightNavigationBars = darkIcons
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val safe = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            val margin = ((view.width - safe.left - safe.right - dp(704)) / 2).coerceAtLeast(0)
            view.setPadding(safe.left + margin, safe.top, safe.right + margin, safe.bottom)
            insets
        }
        root.addOnLayoutChangeListener { view, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (right - left != oldRight - oldLeft) ViewCompat.requestApplyInsets(view)
        }
        ViewCompat.requestApplyInsets(root)
        query = state?.getString("query").orEmpty()
        showingNotice = state?.getBoolean("notice") == true
        val entries = try {
            catalog()
        } catch (_: IOException) {
            emptyList()
        } catch (_: JSONException) {
            emptyList()
        }
        val selected = intent.getStringExtra("library")
        val item = entries.find { it.id == selected }
        when {
            item != null -> reader(item)
            entries.isEmpty() || selected != null -> content.addView(label(getString(R.string.legal_load_error)))
            else -> index(entries)
        }
        if (state != null) scroll.post { scroll.scrollTo(0, state.getInt("offset")) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("query", query)
        outState.putBoolean("notice", showingNotice)
        outState.putInt("offset", scroll.scrollY)
        super.onSaveInstanceState(outState)
    }

    private fun index(entries: List<LicenseEntry>) {
        content.addView(label(getString(R.string.catalog_summary, entries.size)))
        val results = column().apply { id = R.id.license_list }
        val empty = label(getString(R.string.catalog_empty)).apply {
            gravity = Gravity.CENTER
            minimumHeight = dp(120)
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        val (app, libraries) = entries.partition { it.project }
        val filterApp = section(results, R.string.catalog_app, app)
        val filterLibraries = section(results, R.string.catalog_libraries, libraries)
        fun filter() {
            val term = query.trim()
            val hasApp = filterApp(term)
            val hasLibraries = filterLibraries(term)
            empty.isVisible = !hasApp && !hasLibraries
        }
        if (entries.size >= 4) {
            layoutInflater.inflate(R.layout.license_search, content, true)
            val search = content.requireViewById<EditText>(R.id.license_search)
            search.setText(query)
            search.doAfterTextChanged {
                query = it.toString()
                scroll.scrollTo(0, 0)
                filter()
            }
        }
        content.addView(results)
        content.addView(empty, LinearLayout.LayoutParams(-1, -2, 1f))
        filter()
    }

    // 入力のたびにカードを作り直さず、該当行と区切り線の表示だけを更新する。
    private fun section(
        parent: LinearLayout,
        heading: Int,
        items: List<LicenseEntry>,
    ): (String) -> Boolean {
        val section = column()
        parent.addView(section)
        section.addView(label(getString(heading)).apply {
            setTextAppearance(M.style.TextAppearance_Material3_TitleSmall)
            setTextColor(color(androidx.appcompat.R.attr.colorPrimary))
            isAccessibilityHeading = true
            setPadding(dp(8), dp(20), dp(8), dp(8))
        })
        val group = card(section)
        val rows = items.map { item ->
            val divider = MaterialDivider(this).apply {
                dividerInsetStart = dp(16)
                dividerInsetEnd = dp(16)
            }
            group.addView(divider)
            val view = row(group, item, false)
            view.setOnClickListener {
                WindowCompat.getInsetsController(window, content).hide(WindowInsetsCompat.Type.ime())
                startActivity(Intent(this, LicensesActivity::class.java).putExtra("library", item.id))
            }
            Triple(item, divider, view)
        }
        return { term ->
            var visible = false
            for ((item, divider, view) in rows) {
                val matches = item.title.contains(term, true) || item.id.contains(term, true) ||
                    item.license.contains(term, true) || item.version.contains(term, true)
                divider.isVisible = matches && visible
                view.isVisible = matches
                visible = visible || matches
            }
            section.isVisible = visible
            visible
        }
    }

    private fun card(parent: LinearLayout): LinearLayout {
        val card = MaterialCardView(this).apply {
            radius = dp(20).toFloat()
            strokeWidth = 0
            cardElevation = 0f
            clipToOutline = true
            setCardBackgroundColor(color(M.attr.colorSurfaceContainerLow))
        }
        parent.addView(card, -1, -2)
        return column().also { card.addView(it, -1, -2) }
    }

    private fun row(parent: LinearLayout, item: LicenseEntry, detail: Boolean): View {
        val row = layoutInflater.inflate(R.layout.license_row, parent, false)
        val title = row.requireViewById<TextView>(R.id.catalog_name)
        title.text = item.title
        val badge = row.requireViewById<TextView>(R.id.catalog_badge)
        badge.text = item.license
        val version = row.requireViewById<TextView>(R.id.catalog_version)
        version.text = item.version
        version.isVisible = item.version.isNotBlank()
        val note = row.requireViewById<TextView>(R.id.catalog_note)
        note.text = listOfNotNull(
            item.id.takeIf { detail && !item.project && it != item.title },
            item.note.takeIf { it.isNotBlank() },
        ).joinToString("\n")
        note.isVisible = note.text.isNotEmpty()
        if (detail) {
            row.background = null
            row.setPadding(dp(16), dp(16), dp(16), dp(16))
            row.requireViewById<View>(R.id.catalog_next).isVisible = false
            title.setTextAppearance(M.style.TextAppearance_Material3_TitleLarge)
            title.setTextColor(color(M.attr.colorOnSurface))
            badge.backgroundTintList = android.content.res.ColorStateList.valueOf(color(M.attr.colorPrimaryContainer))
            badge.setTextColor(color(M.attr.colorOnPrimaryContainer))
        }
        parent.addView(row)
        return row
    }

    private fun reader(item: LicenseEntry) {
        toolbar.title = item.title
        val meta = card(content)
        row(meta, item, true)
        val body = layoutInflater.inflate(R.layout.license_body, content, false)
        val text = body.requireViewById<TextView>(R.id.license_text)
        val copy = toolbar.menu.add(android.R.string.copy)
        copy.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        copy.setOnMenuItemClickListener {
            getSystemService(ClipboardManager::class.java)?.let { clipboard ->
                clipboard.setPrimaryClip(ClipData.newPlainText(item.title, text.text.toString()))
                Snackbar.make(content, R.string.catalog_copied, Snackbar.LENGTH_SHORT).show()
            }
            true
        }
        fun display() {
            val original = try {
                if (showingNotice && item.notice != null) item.notice.invoke() else item.read()
            } catch (_: IOException) {
                null
            }
            copy.isEnabled = original != null
            text.text = original ?: getString(R.string.legal_load_error)
        }
        if (item.notice != null) {
            val group = MaterialButtonToggleGroup(this).apply {
                isSingleSelection = true
                isSelectionRequired = true
            }
            fun option(title: Int) = MaterialButton(this, null, M.attr.materialButtonOutlinedStyle).apply {
                id = View.generateViewId()
                setText(title)
                group.addView(this, LinearLayout.LayoutParams(0, -2, 1f))
            }
            val license = option(R.string.legal_license_text)
            val notice = option(R.string.legal_notices)
            group.check(if (showingNotice) notice.id else license.id)
            group.addOnButtonCheckedListener { _, id, checked ->
                if (checked) {
                    showingNotice = id == notice.id
                    display()
                }
            }
            content.addView(group, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        }
        content.addView(body)
        display()
    }

    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

    private fun label(value: String) = TextView(this).apply {
        setTextAppearance(M.style.TextAppearance_Material3_BodyMedium)
        setTextColor(color(M.attr.colorOnSurfaceVariant))
        text = value
    }

    private fun color(attribute: Int) = MaterialColors.getColor(this, attribute, "Licenses")

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun readAsset(path: String) = assets.open(path).bufferedReader().use { it.readText() }

    private data class LicenseEntry(
        val id: String,
        val title: String,
        val license: String,
        val version: String = "",
        val project: Boolean = false,
        val note: String = "",
        val notice: (() -> String)? = null,
        val read: () -> String,
    )

    private fun catalog() = buildList {
        val items = JSONArray(readAsset("legal/libraries.json"))
        for (index in 0 until items.length()) {
            val item = items.getJSONObject(index)
            val id = item.getString("id")
            val title = when (id) {
                "project" -> getString(R.string.app_name)
                "notices" -> getString(R.string.legal_distribution_notices)
                else -> item.getString("title")
            }
            val notice = item.optString("notice")
            add(
                LicenseEntry(
                    id, title, item.getString("license"),
                    version = if (id == "project") BuildConfig.VERSION_NAME else item.optString("version"),
                    project = id == "project",
                    note = if (item.optBoolean("reference")) getString(R.string.legal_reference_only) else "",
                    notice = if (notice.isBlank()) null else {
                        { if (notice.startsWith("legal/")) readAsset(notice) else notice }
                    },
                ) { licenseText(item, ::readAsset) }
            )
        }
    }
}
