package dev.cheeseowl.gmbg

import android.content.ComponentName
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical

/**
 * Settings UI for Give Me Bing and Google! module.
 * Refactored with Miuix Compose UI (HyperOS style).
 */
class InfoActivity : ComponentActivity() {

    private lateinit var iconController: LauncherIconController
    private var iconState by mutableStateOf(LauncherIconController.State.VISIBLE)
    private var iconStatusMessage by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val settings = getSharedPreferences(FeatureProvider.FILE, MODE_PRIVATE)
        setupIconController()

        setContent {
            MiuixTheme {
                SettingsScreen(settings)
            }
        }
    }

    private fun setupIconController() {
        val alias = ComponentName(this, "$packageName.LauncherAlias")
        val pm = packageManager
        iconController = LauncherIconController(object : LauncherIconController.Backend {
            override fun read(): Int = pm.getComponentEnabledSetting(alias)
            override fun setVisible(visible: Boolean) {
                pm.setComponentEnabledSetting(
                    alias,
                    if (visible) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        })
        syncIcon(iconController.read())
    }

    private fun syncIcon(state: LauncherIconController.State) {
        iconState = state
        iconStatusMessage = if (state == LauncherIconController.State.UNKNOWN) {
            getString(R.string.icon_unknown)
        } else {
            ""
        }
    }

    override fun onResume() {
        super.onResume()
        if (::iconController.isInitialized) {
            syncIcon(iconController.read())
        }
    }

    /** Commits a setting and returns whether it reached disk; a failure is reported once. */
    private fun persist(settings: SharedPreferences, editor: SharedPreferences.Editor): Boolean {
        val revision = settings.getLong(KEY_REVISION, 0L)
        val stored = revision in 0 until Long.MAX_VALUE && editor.putLong(KEY_REVISION, revision + 1L).commit()
        if (!stored) {
            Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show()
        }
        return stored
    }

    @Composable
    private fun SettingsScreen(settings: SharedPreferences) {
        var takeoverEnabled by remember {
            mutableStateOf(settings.getBoolean(KEY_TAKEOVER, false))
        }
        var engineChoice by remember {
            mutableStateOf(settings.getString(KEY_ENGINE, ENGINE_BING) ?: ENGINE_BING)
        }
        var browserEnabled by remember {
            mutableStateOf(settings.getBoolean(KEY_BROWSER, true))
        }

        val isIconHidden = iconState == LauncherIconController.State.HIDDEN
        val isIconSwitchEnabled = iconState != LauncherIconController.State.UNKNOWN

        val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())

        Scaffold(
            topBar = {
                TopAppBar(
                    title = stringResource(R.string.app_name),
                    scrollBehavior = scrollBehavior
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(innerPadding),
                contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Section 2: 搜索引擎设置
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    SmallTitle(text = stringResource(R.string.section_engine))
                }
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                    ) {
                        SwitchPreference(
                            title = stringResource(R.string.engine_switch),
                            checked = takeoverEnabled,
                            onCheckedChange = { checked ->
                                if (persist(settings, settings.edit().putBoolean(KEY_TAKEOVER, checked))) {
                                    takeoverEnabled = checked
                                }
                            }
                        )

                        RadioButtonPreference(
                            title = stringResource(R.string.bing_label),
                            selected = engineChoice == ENGINE_BING,
                            enabled = takeoverEnabled,
                            onClick = {
                                if (engineChoice != ENGINE_BING &&
                                    persist(settings, settings.edit().putString(KEY_ENGINE, ENGINE_BING))) {
                                    engineChoice = ENGINE_BING
                                }
                            }
                        )

                        RadioButtonPreference(
                            title = stringResource(R.string.google_label),
                            selected = engineChoice == ENGINE_GOOGLE,
                            enabled = takeoverEnabled,
                            onClick = {
                                if (engineChoice != ENGINE_GOOGLE &&
                                    persist(settings, settings.edit().putString(KEY_ENGINE, ENGINE_GOOGLE))) {
                                    engineChoice = ENGINE_GOOGLE
                                }
                            }
                        )
                    }
                }

                // Section 3: 默认浏览器设置
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    SmallTitle(text = stringResource(R.string.section_browser))
                }
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                    ) {
                        SwitchPreference(
                            title = stringResource(R.string.browser_switch),
                            checked = browserEnabled,
                            onCheckedChange = { checked ->
                                if (persist(settings, settings.edit().putBoolean(KEY_BROWSER, checked))) {
                                    browserEnabled = checked
                                }
                            }
                        )
                    }
                }

                // Section 4: 桌面图标隐藏设置
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    SmallTitle(text = stringResource(R.string.section_launcher))
                }
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                    ) {
                        SwitchPreference(
                            title = stringResource(R.string.hide_icon),
                            checked = isIconHidden,
                            enabled = isIconSwitchEnabled,
                            onCheckedChange = { hidden ->
                                val result = iconController.setHidden(hidden)
                                syncIcon(result.state)
                                val msgRes = if (result.success) {
                                    if (hidden) R.string.hide_icon_hint else R.string.icon_restored
                                } else {
                                    R.string.icon_failed
                                }
                                Toast.makeText(this@InfoActivity, msgRes, Toast.LENGTH_LONG).show()
                            }
                        )
                        if (iconStatusMessage.isNotEmpty()) {
                            Text(
                                text = iconStatusMessage,
                                fontSize = 12.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                item {
                    Text(
                        text = stringResource(R.string.compat_notice),
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    private companion object {
        // Keys mirror FeatureProvider/SettingsPolicy; values are the closed engine enum ids.
        const val KEY_TAKEOVER = "takeover_enabled"
        const val KEY_BROWSER = "browser_enabled"
        const val KEY_ENGINE = "engine_choice"
        const val KEY_REVISION = "revision"
        const val ENGINE_BING = "bing"
        const val ENGINE_GOOGLE = "google"
    }
}
