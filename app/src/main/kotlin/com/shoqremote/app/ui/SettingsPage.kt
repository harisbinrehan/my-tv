package com.shoqremote.app.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shoqremote.app.Background
import com.shoqremote.app.Link
import com.shoqremote.app.RemoteTileService
import com.shoqremote.app.RemoteViewModel
import com.shoqremote.app.UiState
import com.shoqremote.app.Widgets

/** Everything that used to sit in the ⋮ menu, as a page of its own: headphones, look, connection, extras. */
@Composable
fun SettingsPage(state: UiState, vm: RemoteViewModel, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val activity = context as? Activity
    val update by vm.update.collectAsStateWithLifecycle()
    val connected = state.link == Link.CONNECTED
    var choosingWidget by remember { mutableStateOf(false) }
    var confirmUnpair by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Palette.Background)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Palette.Text) }
            Text("Settings", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Palette.Text)
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Heading("Headphones on the TV")
            Group {
                SettingRow(
                    icon = Icons.Rounded.BluetoothSearching,
                    title = "Pair new headphones",
                    detail = if (connected) "Opens Add accessory on the TV. Put the buds in pairing mode first." else "Connect to the TV first",
                    enabled = connected,
                ) { vm.openHeadphones(pair = true); onClose() }
                Divider()
                SettingRow(
                    icon = Icons.Rounded.Headphones,
                    title = "Paired headphones",
                    detail = if (connected) "Shows them on the TV, to rename or unpair" else "Connect to the TV first",
                    enabled = connected,
                ) { vm.openHeadphones(pair = false); onClose() }
            }
            Text(
                "Connect: take the buds out of the case. Disconnect: put them back. The box links them by itself, and " +
                    "the TV's sound comes back to the TV speakers when they disconnect. If the TV itself stays silent, " +
                    "check the TV set's own sound output setting.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = Palette.Muted,
                modifier = Modifier.padding(horizontal = 6.dp),
            )

            Heading("Theme")
            ThemePicker(Palette.theme.key, vm::setTheme)

            Heading("Remote")
            Group {
                Toggle(Icons.Rounded.Mic, "Assistant button", "Show the Assistant key next to Keyboard on the remote", vm.showAssistant) {
                    vm.showAssistantKey(!vm.showAssistant)
                }
            }

            Heading("Phone")
            Group {
                Toggle(Icons.Rounded.NotificationsActive, "Notification controls", "TV controls in the notification panel", state.notificationControls) {
                    vm.setNotificationControls(!state.notificationControls)
                }
                Divider()
                Toggle(Icons.AutoMirrored.Rounded.VolumeUp, "Volume buttons control the TV", "The phone's own volume keys change the TV's volume", state.volumeButtons) {
                    vm.setVolumeButtons(!state.volumeButtons)
                }
                Divider()
                val unrestricted = Background.isUnrestricted(context)
                SettingRow(
                    Icons.Rounded.BatteryFull,
                    "Always stay connected",
                    if (unrestricted) "On: Android lets My Tv stay connected" else "Lets My Tv keep the TV connection in the background",
                    trailing = { if (unrestricted) Icon(Icons.Rounded.Check, "On", tint = Palette.Accent) },
                ) {
                    if (unrestricted) vm.notify("Already on: Android lets My Tv stay connected in the background.")
                    else Background.requestUnrestricted(context)
                }
                Divider()
                SettingRow(Icons.Rounded.Widgets, "Add a widget", "TV power, Now playing or a remote on your home screen") { choosingWidget = true }
                Divider()
                SettingRow(Icons.Rounded.Add, "Add tile to quick settings", "Open the remote from the notification panel") {
                    activity?.let { RemoteTileService.requestAdd(it, vm::notify) }
                }
            }

            Heading("TV box")
            Group {
                SettingRow(
                    Icons.Rounded.Settings,
                    "TV settings",
                    if (connected) "Opens the box's Settings on the TV" else "Connect to the TV first",
                    enabled = connected,
                ) { vm.openTvSettings(); onClose() }
                if (state.link != Link.NOT_PAIRED) {
                    Divider()
                    SettingRow(Icons.Rounded.Refresh, "Pair again", "Forget this phone's pairing and pair with a new code") { confirmUnpair = true }
                }
            }

            Heading("About")
            Group {
                // The answer shows here: the remote's update card and messages are under this page.
                val ready = update.available
                val busy = update.progress != null || update.installing
                SettingRow(
                    icon = Icons.Rounded.SystemUpdate,
                    title = if (ready != null) "Update to My Tv ${ready.versionName}" else "Check for updates",
                    detail = when {
                        update.installing -> "Confirm on the next screen"
                        update.progress != null -> "Downloading ${update.progress}%"
                        update.checking -> "Checking..."
                        ready != null -> "You have ${update.installedName}. Tap to download and install."
                        update.upToDate -> "My Tv ${update.installedName} is the newest version"
                        else -> "My Tv ${update.installedName}"
                    },
                    enabled = !busy && !update.checking,
                ) { if (ready != null) vm.installUpdate(context) else vm.checkForUpdate(manual = true) }
            }
        }
    }

    if (choosingWidget) {
        AlertDialog(
            onDismissRequest = { choosingWidget = false },
            title = { Text("Add a widget") },
            text = {
                Column {
                    Widgets.choices.forEach { (name, provider) ->
                        TextButton(
                            onClick = {
                                choosingWidget = false
                                if (!Widgets.requestPin(context, provider)) vm.notify("Long-press your home screen, tap Widgets, then find My Tv.")
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(name, modifier = Modifier.fillMaxWidth()) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { choosingWidget = false }) { Text("Cancel") } },
            containerColor = Palette.Sheet,
        )
    }
    if (confirmUnpair) {
        AlertDialog(
            onDismissRequest = { confirmUnpair = false },
            title = { Text("Pair again?") },
            text = { Text("My Tv forgets this pairing. You'll type a new code from the TV.") },
            confirmButton = {
                TextButton(onClick = { confirmUnpair = false; vm.forgetPairing(); onClose() }) { Text("Pair again") }
            },
            dismissButton = { TextButton(onClick = { confirmUnpair = false }) { Text("Cancel") } },
            containerColor = Palette.Sheet,
        )
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = Palette.Accent,
        modifier = Modifier.padding(start = 6.dp, top = 12.dp),
    )
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().card()) { content() }
}

@Composable
private fun Divider() {
    Box(Modifier.padding(start = 64.dp).fillMaxWidth().height(1.dp).background(Palette.Line))
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    detail: String,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit = {},
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(Palette.Accent.copy(alpha = if (enabled) 0.16f else 0.06f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, Modifier.size(20.dp), tint = if (enabled) Palette.Accent else Palette.Muted)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = if (enabled) Palette.Text else Palette.Muted)
            Text(detail, fontSize = 13.sp, lineHeight = 17.sp, color = Palette.Muted)
        }
        trailing()
    }
}

@Composable
private fun Toggle(icon: ImageVector, title: String, detail: String, on: Boolean, onToggle: () -> Unit) {
    SettingRow(icon, title, detail, trailing = {
        Switch(
            checked = on,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Palette.theme.accentBottom,
                uncheckedThumbColor = Palette.Muted,
                uncheckedTrackColor = Palette.Raised,
                uncheckedBorderColor = Palette.Line,
            ),
        )
    }, onClick = onToggle)
}

/** A swatch per theme: its background, card and accent, with the chosen one ringed. */
@Composable
private fun ThemePicker(current: String, onPick: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AppThemes.forEach { theme ->
            val selected = theme.key == current
            val shape = RoundedCornerShape(18.dp)
            Column(
                Modifier
                    .width(96.dp)
                    .clip(shape)
                    .background(theme.background)
                    .border(if (selected) 2.dp else 1.dp, if (selected) Palette.Accent else Palette.Line, shape)
                    .clickable(role = Role.RadioButton, onClickLabel = theme.name) { onPick(theme.key) }
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(10.dp))
                        .background(Brush.verticalGradient(listOf(theme.cardTop, theme.cardBottom)))
                        .border(1.dp, theme.line, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(18.dp).clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(theme.accentTop, theme.accentBottom))),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(theme.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = theme.text, maxLines = 1, modifier = Modifier.weight(1f))
                    if (selected) Icon(Icons.Rounded.Check, "Chosen", Modifier.size(14.dp), tint = theme.accent)
                }
            }
        }
    }
}
