package com.freedomstudio.hustle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AccountTab(nav: Nav) {
    val user = Repo.currentUser ?: return
    val isTasker = user.role == "tasker"
    var dialog by remember { mutableStateOf<String?>(null) }
    var nameDraft by remember { mutableStateOf(user.name) }
    var rateDraft by remember { mutableStateOf(Repo.lrdRate.toString()) }
    val pickPhoto = rememberSinglePhotoPicker { path ->
        user.photo?.let { Photos.delete(it) }
        Repo.setProfilePhoto(path)
    }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Account", style = MaterialTheme.typography.headlineMedium)

        GlassCard(Modifier.fillMaxWidth(), highlight = true, padding = 20.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.bouncy(onClick = pickPhoto)) {
                    Avatar(user.name, 84.dp, user.photo, ring = true)
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(28.dp).clip(CircleShape).background(LibRed),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Edit, contentDescription = "Change photo", tint = Color.White, modifier = Modifier.size(15.dp)) }
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(user.name, style = MaterialTheme.typography.titleLarge)
                    Text(user.phone, color = TextMid)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isTasker) "💪🏾 Hustler" else "🙋🏾 Client",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(Brush.linearGradient(if (isTasker) listOf(LibRed, Color(0xFF9E0B24)) else listOf(LibBlue, LibRed)))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        }

        // Role switch
        GlassCard(Modifier.fillMaxWidth(), onClick = {
            if (isTasker) {
                Repo.switchRole("client")
            } else {
                Repo.switchRole("tasker")
            }
        }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (isTasker) "🙋🏾" else "💪🏾", fontSize = 30.sp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (isTasker) "Switch to client mode" else "Switch to hustler mode", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (isTasker) "Post tasks and book other hustlers" else "Find jobs near you and start earning",
                        color = TextMid, style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text("⇄", color = LibRedLight, fontSize = 24.sp)
            }
        }

        SettingsGroup {
            SettingRow("✏️", "Edit name", user.name) {
                nameDraft = user.name
                dialog = "name"
            }
            if (isTasker || Repo.myTasker() != null) {
                SettingRow("🧰", "Hustler profile", Repo.myTasker()?.let { Repo.category(it.categoryId).name } ?: "Not set up") {
                    nav.push(Screen.TaskerSetup)
                }
                Repo.myTasker()?.let { t ->
                    SettingRow("👀", "View public profile", "How clients see you") { nav.push(Screen.TaskerProfile(t.id)) }
                }
            }
            SettingRow("💱", "Currency", if (Repo.currency == "LRD") "Liberian dollar (L$)" else "US dollar ($)") { Repo.toggleCurrency() }
            SettingRow("📈", "Exchange rate", "US$1 = L$${Repo.lrdRate}") {
                rateDraft = Repo.lrdRate.toString()
                dialog = "rate"
            }
        }

        SettingsGroup {
            SettingRow("ℹ️", "About LIBhustle", "Version 2.1 · Built by Freedom Studio") { dialog = "about" }
            SettingRow("🔄", "Reset demo data", "Restore sample jobs and hustlers") { dialog = "reset" }
            SettingRow("🚪", "Log out", "You can log back in with your PIN", danger = true) { dialog = "logout" }
        }
    }

    when (dialog) {
        "name" -> SimpleDialog(
            title = "Edit name",
            confirm = "Save",
            onConfirm = { Repo.updateName(nameDraft); dialog = null },
            onDismiss = { dialog = null },
        ) { HustleField(nameDraft, { nameDraft = it.take(40) }, "Full name") }
        "rate" -> SimpleDialog(
            title = "Exchange rate",
            confirm = "Save",
            onConfirm = { rateDraft.toIntOrNull()?.let { Repo.updateRate(it) }; dialog = null },
            onDismiss = { dialog = null },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("How many Liberian dollars equal US$1? Prices are converted with this rate.", color = TextMid, style = MaterialTheme.typography.bodySmall)
                HustleField(rateDraft, { v -> rateDraft = v.filter { c -> c.isDigit() }.take(4) }, "L$ per US$1", keyboard = KeyboardType.Number)
            }
        }
        "about" -> SimpleDialog(title = "About LIBhustle", confirm = "Close", onConfirm = { dialog = null }, onDismiss = { dialog = null }) {
            Text(
                "LIBhustle connects people in Liberia who need things done with local hustlers who want to earn.\n\n" +
                    "This version stores accounts and data on this phone. A cloud backend can be added so everyone sees the same jobs in real time.",
                color = TextMid,
            )
        }
        "reset" -> SimpleDialog(
            title = "Reset demo data?",
            confirm = "Reset",
            onConfirm = { Repo.resetDemo(); dialog = null },
            onDismiss = { dialog = null },
        ) { Text("Clears tasks, bookings and earnings and restores the sample jobs. Accounts are kept.", color = TextMid) }
        "logout" -> SimpleDialog(
            title = "Log out?",
            confirm = "Log out",
            onConfirm = { dialog = null; Repo.logout() },
            onDismiss = { dialog = null },
        ) { Text("You'll need your phone number and PIN to log back in.", color = TextMid) }
    }
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), padding = 6.dp) { content() }
}

@Composable
private fun SettingRow(emoji: String, title: String, subtitle: String, danger: Boolean = false, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().bouncy(onClick = onClick).clip(RoundedCornerShape(18.dp)).padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x14FFFFFF)), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (danger) Rose else TextHi)
            Text(subtitle, color = TextLo, style = MaterialTheme.typography.bodySmall)
        }
        Text("›", color = TextLo, fontSize = 22.sp)
    }
}

@Composable
private fun SimpleDialog(title: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit, body: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Ink3,
        title = { Text(title) },
        text = body,
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm, color = LibRedLight) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMid) } },
    )
}
