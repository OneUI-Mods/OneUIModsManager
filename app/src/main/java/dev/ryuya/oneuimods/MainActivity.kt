package dev.ryuya.oneuimods

import android.app.LocaleManager
import android.content.Intent
import android.content.pm.PackageManager.NameNotFoundException
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.LocaleList
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.MenuItem
import android.view.MenuItem.OnMenuItemClickListener
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.CompoundButton
import android.widget.CompoundButton.OnCheckedChangeListener
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import androidx.appcompat.view.ContextThemeWrapper
import com.google.android.material.R as MR
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.color.DynamicColors
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textview.MaterialTextView
import java.text.DateFormat
import java.util.ArrayList
import java.util.Date
import java.util.HashMap
import java.util.HashSet

/* アプリの検索、更新の一括操作、リリースチャンネルの設定を扱う。 */
class MainActivity : InstallerActivity() {
    private var tabs: SettingsTabs? = null
    private var appList: LinearLayout? = null
    private var updateList: LinearLayout? = null
    private var updatesPanel: LinearLayout? = null
    private var updatesEmpty: MaterialTextView? = null
    private var summary: MaterialTextView? = null
    private var lastCheck: MaterialTextView? = null
    private var githubTokenStatus: MaterialTextView? = null
    private var installerStatus: MaterialTextView? = null
    private var batchNoteView: MaterialTextView? = null
    private var activityMessage: MaterialTextView? = null
    private var empty: MaterialTextView? = null
    private var progress: LinearProgressIndicator? = null
    private var check: MaterialButton? = null
    private var batch: MaterialButton? = null
    private var installAll: MaterialButton? = null
    private var search: String = ""
    private var filter: Int = 0
    private var built: Boolean = false
    private data class RowState(
        val app: AppEntry, val installed: InstalledApp?, val previous: InstalledApp?,
        val description: String, val status: String, val update: Boolean, val ready: Boolean,
    )
    private var appRows: List<RowState>? = null
    private var updateRows: List<RowState>? = null
    private val installerSummary = InstallerPreference.SummaryCache()
    private var firstResume = true
    private val icons: MutableMap<String?, Drawable?> = HashMap<String?, Drawable?>()
    private val fallbackIcons = HashSet<String?>()

    public override fun onCreate(saved: Bundle?) {
        if (isMaterialYouEnabled(this)) DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(saved)
        if (saved != null) {
            search = saved.getString("search", "")
            filter = saved.getInt("filter")
        }
        val root = Ui.root(this, getString(R.string.app_name), false)
        val toolbar: MaterialToolbar? = root.getChildAt(0) as MaterialToolbar?
        toolbar!!
            .getMenu()
            .add(R.string.language)
            .setOnMenuItemClickListener(
                OnMenuItemClickListener { item: MenuItem? ->
                    language()
                    true
                },
            )
        tabs = SettingsTabs(this, root, saved)
        buildApps(tabs!!.page(R.string.apps_tab))
        buildUpdates(tabs!!.page(R.string.updates_tab))
        buildSettings(tabs!!.page(R.string.settings_tab))
        built = true
        tabs!!.restore()
        refreshView()
        window.decorView.post {
            if (state!!.preferences.getBoolean("auto_check", true)) state!!.refresh(false)
        }
    }

    override fun onResume() {
        if (!firstResume) installerSummary.invalidate()
        firstResume = false
        super.onResume()
    }

    /* 見出しと補足文の書式、余白を揃える。 */
    private fun style(view: MaterialTextView, appearance: Int, muted: Boolean): MaterialTextView {
        view.setTextAppearance(appearance)
        view.setPadding(0, 0, 0, 0)
        if (muted) view.setTextColor(MaterialColors.getColor(view, MR.attr.colorOnSurfaceVariant))
        return view
    }

    private fun spaced(top: Int, height: Int = -2): LayoutParams {
        val params = LayoutParams(-1, height)
        params.topMargin = Ui.dp(this, top)
        return params
    }

    private fun buildApps(page: LinearLayout) {
        // 文字が大きい場合は更新日時とボタンを縦に並べる。
        summary = style(Ui.text(this, "", true), MR.style.TextAppearance_Material3_TitleLarge, false)
        summary!!.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0)
        page.addView(summary, LayoutParams(-1, -2))
        val window = resources.configuration
        val stackHeader = window.screenWidthDp < 600 && window.fontScale >= 1.5f
        val header = LinearLayout(this).apply {
            orientation = if (stackHeader) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            gravity = if (stackHeader) Gravity.START else Gravity.CENTER_VERTICAL
        }
        lastCheck = style(Ui.text(this, "", false), MR.style.TextAppearance_Material3_BodyMedium, true)
        lastCheck!!.setPadding(Ui.dp(this, 4), 0, 0, 0)
        val timestampParams =
            if (stackHeader) LayoutParams(-1, -2) else LayoutParams(0, -2, 1f)
        header.addView(lastCheck, timestampParams)
        check = Ui.tonal(this, R.string.check_updates)
        check!!.setOnClickListener(
            android.view.View.OnClickListener { v: View? -> state!!.refresh(true) },
        )
        val checkParams = LayoutParams(-2, -2)
        if (stackHeader) checkParams.topMargin = Ui.dp(this, 8)
        else checkParams.marginStart = Ui.dp(this, 12)
        header.addView(check, checkParams)
        page.addView(header, spaced(2))
        progress = LinearProgressIndicator(this)
        progress!!.setIndeterminate(true)
        progress!!.setTrackCornerRadius(Ui.dp(this, 2))
        page.addView(progress, spaced(10))
        activityMessage =
            style(Ui.text(this, "", false), MR.style.TextAppearance_Material3_BodySmall, true)
        activityMessage!!.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE)
        activityMessage!!.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0)
        page.addView(activityMessage, spaced(6))

        // 検索欄は入力時だけ消去ボタンを表示する。
        val field = TextInputLayout(this)
        field.setHintEnabled(false)
        field.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED)
        val radius = Ui.dp(this, 28).toFloat()
        field.setBoxCornerRadii(radius, radius, radius, radius)
        field.setBoxStrokeWidth(0)
        field.setBoxStrokeWidthFocused(0)
        field.setBoxBackgroundColor(Ui.color(this, MR.attr.colorSurfaceContainerHigh))
        field.setStartIconDrawable(androidx.appcompat.R.drawable.abc_ic_search_api_material)
        field.setEndIconMode(TextInputLayout.END_ICON_CLEAR_TEXT)
        val input = TextInputEditText(field.getContext())
        input.setHint(R.string.search_apps)
        input.setSingleLine(true)
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH)
        input.setText(search)
        field.addView(input, LayoutParams(-1, -2))
        page.addView(field, spaced(16))
        input.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {}

                override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                    search = s.toString()
                    renderApps()
                }

                override fun afterTextChanged(s: Editable?) {}
            },
        )
        val chips = ChipGroup(this)
        chips.setSingleSelection(true)
        chips.setSelectionRequired(true)
        chips.setChipSpacingHorizontal(Ui.dp(this, 8))
        chips.setChipSpacingVertical(Ui.dp(this, 4))
        val chipContext = ContextThemeWrapper(this, R.style.ThemeOverlay_Mods_FilterChip)
        val names =
            intArrayOf(R.string.all_apps, R.string.installed_filter, R.string.available_filter)
        for (i in names.indices) {
            val which: Int = i
            val chip = Chip(chipContext)
            chip.setId(View.generateViewId())
            chip.setText(names[i])
            chip.setCheckable(true)
            chips.addView(chip)
            chip.setChecked(filter == i)
            chip.setOnCheckedChangeListener(
                OnCheckedChangeListener { b: CompoundButton?, on: Boolean ->
                    if (on) {
                        filter = which
                        renderApps()
                    }
                },
            )
        }
        page.addView(chips, spaced(4))
        appList = Ui.group(this, page, 8)
        empty = Ui.empty(this, getString(R.string.no_results))
        page.addView(empty, LayoutParams(-1, -2))
    }

    private fun buildUpdates(page: LinearLayout) {
        // 操作ボタンの下に実行内容の説明を置く。
        updatesPanel = Ui.vertical(this)
        batch = Ui.button(this, R.string.download_all, true)
        batch!!.setOnClickListener(
            android.view.View.OnClickListener { v: View? ->
                val repos = ArrayList<String?>()
                for (app in state!!.apps!!) if (
                    state!!.update(app!!) && ReadyStore.read(this, app!!) == null
                )
                    repos.add(app.repo)
                download(repos, false)
            },
        )
        batch!!.setMinHeight(Ui.dp(this, 56))
        updatesPanel!!.addView(batch, LayoutParams(-1, -2))
        installAll = Ui.tonal(this, R.string.install_all)
        installAll!!.setOnClickListener(
            android.view.View.OnClickListener { v: View? ->
                val repos = ArrayList<String?>()
                for (app in state!!.apps!!) if (ReadyStore.read(this, app!!) != null)
                    repos.add(app.repo)
                installPrepared(repos)
            },
        )
        installAll!!.setMinHeight(Ui.dp(this, 56))
        updatesPanel!!.addView(installAll, spaced(4))
        batchNoteView =
            style(
                Ui.text(this, getString(R.string.batch_note), false),
                MR.style.TextAppearance_Material3_BodyMedium,
                true,
            )
        batchNoteView!!.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), 0)
        updatesPanel!!.addView(batchNoteView, spaced(8))
        page.addView(updatesPanel, LayoutParams(-1, -2))
        updateList = Ui.group(this, page, 16)
        updatesEmpty = Ui.empty(this, getString(R.string.no_updates))
        page.addView(updatesEmpty, LayoutParams(-1, -2))
    }

    private fun buildSettings(page: LinearLayout?) {
        Ui.section(this, page!!, getString(R.string.updates_tab), 0)
        val channels = Ui.group(this, page, 0)
        toggle(channels, R.string.previews, R.string.previews_note, "previews", true)
        Ui.divider(this, channels, 16)
        toggle(channels, R.string.auto_check, R.string.auto_check_note, "auto_check", true)
        Ui.section(this, page, getString(R.string.installer_section_title), 28)
        val installGroup = Ui.group(this, page, 0)
        installerStatus =
            Ui.navRow(
                this,
                installGroup,
                getString(R.string.installer_title),
                android.view.View.OnClickListener { v: View? -> InstallerDialog.show(this, state!!) },
            )
        Ui.footnote(this, page, getString(R.string.installer_note), 10)
        // トークン設定を行として配置し、その下に説明をまとめる。
        Ui.section(this, page, getString(R.string.network_title), 28)
        val sources = Ui.group(this, page, 0)
        githubTokenStatus =
            Ui.navRow(
                this,
                sources,
                getString(R.string.github_token_title),
                android.view.View.OnClickListener { v: View? -> GitHubTokenDialog.show(this, state!!) },
            )
        Ui.footnote(this, page, getString(R.string.network_note), 10)
        Ui.footnote(this, page, getString(R.string.permissions_note), 8)

        Ui.section(this, page, getString(R.string.material_you_appearance), 28)
        val appearance = Ui.group(this, page, 0)
        layoutInflater.inflate(R.layout.material_you, appearance, true)
        bindMaterialYou(appearance)
        Ui.section(this, page, getString(R.string.about), 28)
        val about = Ui.group(this, page, 0)
        note(about, getString(R.string.version_label, BuildConfig.VERSION_NAME), true)
        Ui.divider(this, about, 16)
        Ui.navRow(
            this,
            about,
            getString(R.string.legal_title),
            android.view.View.OnClickListener { v: View? ->
                startActivity(Intent(this, LicensesActivity::class.java))
            },
        )
        Ui.divider(this, about, 16)
        Ui.navRow(
            this,
            about,
            getString(R.string.source),
            android.view.View.OnClickListener { v: View? ->
                Ui.browse(this, "https://github.com/OneUI-Mods/OneUIModsManager")
            },
        )
        Ui.footnote(this, page, getString(R.string.privacy), 10)
    }

    /* トークンの問題は設定行の下にエラー色で表示する。 */
    private fun showTokenStatus(status: Int) {
        val v = githubTokenStatus ?: return
        v.setText(status)
        v.setVisibility(View.VISIBLE)
        val problem =
            status == R.string.github_token_rejected || status == R.string.github_token_unavailable
        v.setTextColor(
            Ui.color(
                this,
                if (problem) androidx.appcompat.R.attr.colorError else MR.attr.colorOnSurfaceVariant,
            )
        )
    }

    /* 設定グループ内の読み取り専用の行。 */
    private fun note(parent: LinearLayout, text: String, primary: Boolean) {
        val v =
            style(
                Ui.text(this, text, false),
                if (primary) MR.style.TextAppearance_Material3_BodyLarge
                else MR.style.TextAppearance_Material3_BodyMedium,
                !primary,
            )
        v.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14))
        parent.addView(v, LayoutParams(-1, -2))
    }

    private fun toggle(
        parent: LinearLayout,
        title: Int,
        note: Int,
        key: String?,
        fallback: Boolean,
    ) {
        val cell = Ui.vertical(this)
        cell.setPadding(Ui.dp(this, 16), Ui.dp(this, 6), Ui.dp(this, 16), Ui.dp(this, 14))
        val toggle = MaterialSwitch(this)
        toggle.setText(title)
        toggle.setTextAppearance(MR.style.TextAppearance_Material3_BodyLarge)
        toggle.setMinHeight(Ui.dp(this, 48))
        toggle.setChecked(state!!.preferences.getBoolean(key, fallback))
        cell.addView(toggle, LayoutParams(-1, -2))
        val caption =
            style(Ui.text(this, getString(note), false), MR.style.TextAppearance_Material3_BodyMedium, true)
        // 説明文がスイッチの下に入り込まないようにする。
        caption.setPadding(0, 0, Ui.dp(this, 64), 0)
        cell.addView(caption, LayoutParams(-1, -2))
        parent.addView(cell, LayoutParams(-1, -2))
        toggle.setOnCheckedChangeListener(
            OnCheckedChangeListener { b: CompoundButton?, on: Boolean ->
                state!!.preferences.edit().putBoolean(key, on).apply()
                state!!.notifyChanged()
            },
        )
    }

    private fun progressText(manager: ManagerState): String = getString(
        R.string.download_progress,
        manager.find(manager.downloadRepo)?.title ?: getString(R.string.preparing),
        manager.downloadPercent,
    )

    override fun refreshProgress() {
        val manager = state!!
        if (!manager.checking && manager.downloading) activityMessage?.text = progressText(manager)
    }

    override fun refreshView() {
        if (!built) return
        val tokenStatus = state!!.gitHubTokenStatus()
        showTokenStatus(tokenStatus)
        val installerConfig = InstallerPreference.read(state!!.preferences)
        installerStatus?.let { v ->
            v.text = installerSummary.resolve(installerConfig) { InstallerPreference.summary(this, installerConfig) }
            v.setVisibility(View.VISIBLE)
        }
        batchNoteView?.setText(
            if (installerConfig.mode.isPrivileged()) R.string.batch_note_privileged
            else R.string.batch_note,
        )
        val manager = state!!
        val localized = LocalizedText(resources.configuration.locales[0])
        val rows = manager.apps.orEmpty().filterNotNull().map { app ->
            val prepared = ReadyStore.read(this, app)
            RowState(app, InstalledApp.read(this, app), PackageMigration.previous(this, app),
                localized.description(app, manager.release(app)),
                AppStatus.label(this, manager, app, prepared), manager.update(app), prepared != null)
        }
        val installed = rows.count { it.installed != null }
        val updates = rows.count { it.update }
        val ready = rows.count { it.ready }
        val remaining = rows.count { it.update && !it.ready }
        summary!!.setText(getString(R.string.overview, installed, updates))
        val checked = state!!.preferences.getLong("last_check", 0)
        lastCheck!!.setText(
            if (checked == 0L) getString(R.string.not_checked)
            else
                getString(
                    R.string.last_check,
                    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                        .format(Date(checked)),
                ),
        )
        check!!.setEnabled(!state!!.checking)
        progress!!.setVisibility(
            if (state!!.checking || state!!.downloading) View.VISIBLE else View.GONE,
        )
        var message: String = ""
        if (state!!.checking)
            message = getString(R.string.checking, state!!.completed, state!!.apps!!.size)
        else if (manager.downloading) message = progressText(manager)
        else if (state!!.retryAt > System.currentTimeMillis())
            message =
                getString(
                    R.string.limits,
                    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(state!!.retryAt)),
                )
        else if (manager.downloadError != null) message = Ui.error(this, manager.downloadError?.reason)
        else if (tokenStatus == R.string.github_token_rejected || tokenStatus == R.string.github_token_unavailable)
            message = getString(tokenStatus)
        else if (!state!!.errors.isEmpty()) message = getString(R.string.cached)
        activityMessage!!.setText(message)
        activityMessage!!.setVisibility(if (message.isEmpty()) View.GONE else View.VISIBLE)
        batch!!.isEnabled = !manager.downloading && remaining > 0
        batch!!.visibility = if (remaining > 0) View.VISIBLE else View.GONE
        installAll!!.visibility = if (ready > 0) View.VISIBLE else View.GONE
        updatesPanel!!.visibility = if (remaining > 0 || ready > 0) View.VISIBLE else View.GONE
        if (rows != appRows) {
            val previousRows = appRows.orEmpty().associateBy { it.app.repo }
            for (row in rows) {
                val old = previousRows[row.app.repo]
                if (old?.installed != row.installed || old?.app?.packageName != row.app.packageName) {
                    icons.remove(row.app.repo)
                    fallbackIcons.remove(row.app.repo)
                }
            }
            appRows = rows
            renderApps()
        }
        val pending = rows.filter { it.update || it.ready || it.previous != null }
        if (pending != updateRows) {
            updateRows = pending
            renderUpdates(pending)
        }
    }

    private fun renderApps() {
        val list = appList ?: return
        list.removeAllViews()
        val needle = TextCompatibility.strip(search).lowercase()
        for (item in appRows.orEmpty()) {
            val app = item.app
            val installed = item.installed != null || item.previous != null
            if ((filter == 0 || filter == 1 && installed || filter == 2 && !installed) &&
                (app.title + " " + item.description + " " + app.packageName).lowercase().contains(needle)
            ) row(list, item)
        }
        val none = list.childCount == 0
        empty!!.visibility = if (none) View.VISIBLE else View.GONE
        (list.parent as View).visibility = if (none) View.GONE else View.VISIBLE
    }

    private fun renderUpdates(pending: List<RowState>) {
        val list = updateList ?: return
        list.removeAllViews()
        for (item in pending) row(list, item)
        val updating = pending.size
        updatesEmpty!!.visibility = if (updating == 0) View.VISIBLE else View.GONE
        (list.parent as View).visibility = if (updating == 0) View.GONE else View.VISIBLE
        val updatesLabel =
            if (updating > 0) getString(R.string.updates_tab_count, updating)
            else getString(R.string.updates_tab)
        tabs?.tabs?.getTabAt(1)?.let { tab ->
            if (tab.text != updatesLabel) tab.text = updatesLabel
        }
    }

    private fun tone(item: RowState): Int = when {
        item.status == getString(R.string.migration_needed) ||
            item.status == getString(R.string.migration_remove_previous) -> Ui.TONE_WARN
        item.ready || item.update -> Ui.TONE_ACCENT
        item.previous != null -> Ui.TONE_WARN
        else -> Ui.TONE_NEUTRAL
    }

    private fun row(parent: LinearLayout, item: RowState) {
        val app = item.app
        if (parent.getChildCount() > 0) Ui.divider(this, parent, 76)
        val row = LinearLayout(this)
        row.setGravity(Gravity.CENTER_VERTICAL)
        row.setMinimumHeight(Ui.dp(this, 72))
        row.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 12))
        Ui.ripple(row)
        var picture = icons.get(app.repo)
        if (picture == null) {
            try {
                picture = getPackageManager().getApplicationIcon(app.packageName!!)
            } catch (missing: NameNotFoundException) {
                picture = getDrawable(R.drawable.ic_manager_mono)
                fallbackIcons.add(app.repo)
            }
            icons.put(app.repo, picture)
        }
        val icon = Ui.icon(this, picture, fallbackIcons.contains(app.repo), 44)
        row.addView(icon, LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)))
        val text = Ui.vertical(this)
        text.setPadding(Ui.dp(this, 16), 0, 0, 0)
        row.addView(text, LayoutParams(0, -2, 1f))
        text.addView(
            style(Ui.text(this, app.title, true), MR.style.TextAppearance_Material3_TitleMedium, false),
            LayoutParams(-1, -2),
        )
        if (item.description.isNotBlank()) {
            val description = style(
                Ui.text(this, item.description, false),
                MR.style.TextAppearance_Material3_BodySmall,
                true,
            )
            description.maxLines = 2
            description.ellipsize = TextUtils.TruncateAt.END
            text.addView(description, spaced(2))
        }
        val installed = item.installed
        val previous = item.previous
        val subtitle = when {
            installed != null -> getString(R.string.installed_version, installed.name)
            previous != null -> getString(R.string.migration_previous_version, previous.name)
            else -> getString(R.string.not_installed)
        }
        val status = item.status
        val tone = tone(item)
        // 操作が不要な場合は状態をバージョンと同じ行に表示する。
        val meta =
            if (tone == Ui.TONE_NEUTRAL && status != subtitle) "$subtitle · $status" else subtitle
        text.addView(
            style(Ui.text(this, meta, false), MR.style.TextAppearance_Material3_BodyMedium, true),
            spaced(2),
        )
        if (tone != Ui.TONE_NEUTRAL) {
            val pill = LayoutParams(-2, -2)
            pill.topMargin = Ui.dp(this, 8)
            text.addView(Ui.badge(this, status, tone), pill)
        }
        parent.addView(row, LayoutParams(-1, -2))
        row.setOnClickListener(
            android.view.View.OnClickListener { v: View? ->
                startActivity(
                    Intent(this, AppDetailActivity::class.java).putExtra("repo", app.repo),
                )
            },
        )
        row.setFocusable(true)
        row.contentDescription = listOfNotNull(app.title, item.description, subtitle, status)
            .filter { it.isNotBlank() }.distinct().joinToString(", ")
    }

    private fun language() {
        val localeManager = getSystemService(LocaleManager::class.java) ?: return
        val (labels, tags) = listOf(
            getString(R.string.system_language) to "",
            "English" to "en",
            "日本語" to "ja",
            "한국어" to "ko",
            "简体中文" to "zh-CN",
            "繁體中文" to "zh-TW",
            "Русский" to "ru",
            "Português (Brasil)" to "pt-BR",
            "Bahasa Indonesia" to "id",
            "Türkçe" to "tr",
            "Español" to "es",
        ).unzip()
        val currentTags = localeManager.applicationLocales.toLanguageTags()
        val checkedIndex = AppLanguageSelection.selectedIndex(tags, currentTags)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.language)
            .setSingleChoiceItems(labels.toTypedArray(), checkedIndex) { dialog, which ->
                localeManager.setApplicationLocales(LocaleList.forLanguageTags(tags[which]))
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onSaveInstanceState(out: Bundle) {
        out.putString("search", search)
        out.putInt("filter", filter)
        tabs!!.save(out)
        super.onSaveInstanceState(out)
    }
}
