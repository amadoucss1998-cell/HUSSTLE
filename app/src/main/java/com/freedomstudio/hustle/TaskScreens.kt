@file:OptIn(ExperimentalLayoutApi::class)

package com.freedomstudio.hustle

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ======================= Task card =======================

@Composable
fun TaskCard(t: TaskPost, onClick: () -> Unit) {
    val cat = Repo.category(t.categoryId)
    val mine = Repo.isMine(t)
    val myOffer = Repo.myOffer(t)
    GlassCard(Modifier.fillMaxWidth(), onClick = onClick, highlight = t.urgent && t.status == "Open") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color(cat.color).copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                Text(cat.emoji, fontSize = 20.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(cat.name, color = TextMid, style = MaterialTheme.typography.labelMedium)
                Text("📍 ${t.area} · ${t.day}", color = TextLo, style = MaterialTheme.typography.labelSmall)
            }
            if (t.urgent && t.status == "Open") {
                UrgentBadge()
                Spacer(Modifier.width(8.dp))
            }
            if (mine || t.status != "Open") StatusPill(t.status, statusColor(t.status))
        }
        Spacer(Modifier.height(10.dp))
        Text(t.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(t.description, color = TextMid, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
        if (t.photos.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                t.photos.take(3).forEach { p -> PhotoBox(p, Modifier.size(64.dp), corner = 14.dp) }
                if (t.photos.size > 3) Text("+${t.photos.size - 3}", color = TextMid, modifier = Modifier.align(Alignment.CenterVertically))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Repo.money(t.budget), style = MaterialTheme.typography.titleLarge, color = Mint)
            Text(if (t.status == "Open") "  budget" else "  agreed", color = TextLo, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
            Text("💬 ${t.offers.size} offer${if (t.offers.size == 1) "" else "s"}", color = TextMid, style = MaterialTheme.typography.labelMedium)
        }
        if (!mine && myOffer != null && t.status == "Open") {
            Spacer(Modifier.height(8.dp))
            Text("⏳ You offered ${Repo.money(myOffer.price)}. Waiting for reply…", color = Amber, style = MaterialTheme.typography.labelMedium)
        }
        if (!mine && t.assignedUserId == Repo.myId && t.status == "Assigned") {
            Spacer(Modifier.height(8.dp))
            Text("🎉 You got this job!", color = Mint, style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ======================= Post a task =======================

@Composable
fun PostTaskScreen(nav: Nav) {
    val user = Repo.currentUser
    var title by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf(Seed.categories.first().id) }
    var desc by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }
    var area by rememberSaveable { mutableStateOf(Seed.areas.first()) }
    var day by rememberSaveable { mutableStateOf("Today") }
    var phone by rememberSaveable { mutableStateOf(user?.phone ?: "") }
    var urgent by rememberSaveable { mutableStateOf(false) }
    var photos by rememberSaveable { mutableStateOf(listOf<String>()) }
    val amount = budget.toIntOrNull() ?: 0
    val valid = title.isNotBlank() && desc.isNotBlank() && amount > 0 && phone.length >= 7

    SubScreen(
        "Post a task", nav,
        bottomBar = {
            GradientButton(if (valid) "Post task · ${Repo.money(Repo.toUsd(amount))}" else "Fill in the details", Modifier.fillMaxWidth(), enabled = valid) {
                val t = Repo.postTask(title.trim(), cat, desc.trim(), Repo.toUsd(amount), area, day, phone.trim(), urgent, photos)
                nav.replace(Screen.TaskPosted(t.id))
            }
        },
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            HustleField(title, { title = it.take(60) }, "What do you need done?", placeholder = "e.g. Fix my kitchen sink")
            FieldLabel("Category")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Seed.categories.forEach { c -> HChip("${c.emoji} ${c.name}", cat == c.id) { cat = c.id } }
            }
            HustleField(desc, { desc = it.take(600) }, "Details", placeholder = "Describe the job so hustlers can give a good offer", singleLine = false, minLines = 3)
            FieldLabel("Photos (optional)")
            Text("Show the problem. Tasks with photos get better offers.", color = TextLo, style = MaterialTheme.typography.bodySmall)
            PhotoPickerRow(photos) { photos = it }
            HustleField(
                budget, { v -> budget = v.filter { c -> c.isDigit() }.take(7) }, "Your budget",
                keyboard = KeyboardType.Number, prefix = Repo.moneySymbol() + " ",
            )
            if (Repo.currency == "LRD" && amount > 0) {
                Text("≈ US$${Repo.toUsd(amount)}", color = TextLo, style = MaterialTheme.typography.bodySmall)
            }
            FieldLabel("Area")
            ChipRow(Seed.areas, area) { area = it }
            FieldLabel("When?")
            ChipRow(listOf("Today", "Tomorrow", "This weekend", "Next week", "Flexible"), day) { day = it }
            UrgentToggle(urgent) { urgent = it }
            HustleField(phone, { v -> phone = v.filter { c -> c.isDigit() || c == '+' }.take(15) }, "Your phone / WhatsApp", keyboard = KeyboardType.Phone)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun UrgentToggle(on: Boolean, onChange: (Boolean) -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), onClick = { onChange(!on) }, highlight = on) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🔥", fontSize = 28.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Need it NOW", style = MaterialTheme.typography.titleMedium)
                Text("Pinned to the top of the job feed with a glowing badge.", color = TextMid, style = MaterialTheme.typography.bodySmall)
            }
            HustleSwitch(on)
        }
    }
}

@Composable
fun HustleSwitch(on: Boolean) {
    val x by animateDpAsState(if (on) 22.dp else 0.dp, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "sw")
    val track by animateColorAsState(if (on) LibRed else Color(0x33FFFFFF), label = "track")
    Box(Modifier.width(52.dp).height(30.dp).clip(RoundedCornerShape(50)).background(track).padding(3.dp)) {
        Box(Modifier.offset(x = x).size(24.dp).clip(CircleShape).background(Color.White))
    }
}

@Composable
fun TaskPostedScreen(taskId: String, nav: Nav) {
    val t = Repo.task(taskId)
    Box(Modifier.fillMaxSize().background(Ink)) {
        AnimatedBackdrop()
        Column(
            Modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AppearScale { Text("📣", fontSize = 96.sp) }
            Spacer(Modifier.height(10.dp))
            GradientText("Task posted!", MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(10.dp))
            Text(
                if (t != null && t.offers.isNotEmpty()) "You already have ${t.offers.size} offer(s). Compare them and accept the best one."
                else "Hustlers near you can now see your task and send offers.",
                color = TextMid, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(30.dp))
            GradientButton("See offers", Modifier.fillMaxWidth()) { nav.replace(Screen.TaskDetail(taskId)) }
            Spacer(Modifier.height(10.dp))
            GhostButton("Back to home", Modifier.fillMaxWidth()) { nav.goTab(0) }
        }
        Confetti()
    }
}

// ======================= Task detail =======================

@Composable
fun TaskDetailScreen(taskId: String, nav: Nav) {
    val t = Repo.task(taskId)
    if (t == null) {
        NotFound(nav)
        return
    }
    val ctx = LocalContext.current
    val cat = Repo.category(t.categoryId)
    val mine = Repo.isMine(t)
    val myOffer = Repo.myOffer(t)
    val assignedToMe = t.assignedUserId == Repo.myId && !mine
    var offering by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var celebrate by remember { mutableStateOf(false) }
    var viewing by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize()) {
        SubScreen(
            t.title, nav,
            bottomBar = {
                when {
                    !mine && t.status == "Open" && Repo.currentUser?.role == "tasker" ->
                        GradientButton(if (myOffer == null) "Make an offer" else "Update offer (${Repo.money(myOffer.price)})", Modifier.fillMaxWidth()) { offering = true }
                    !mine && t.status == "Open" ->
                        GhostButton("Switch to hustler mode in Account to send offers", Modifier.fillMaxWidth()) { nav.goTab(3) }
                    assignedToMe && t.status == "Assigned" ->
                        GradientButton("✅ Job complete · get ${Repo.money(t.budget)}", Modifier.fillMaxWidth(), colors = listOf(Color(0xFF10B981), Mint, Sky)) {
                            Repo.completeTask(t.id)
                            celebrate = true
                            Toast.makeText(ctx, "💰 ${Repo.money(t.budget)} added to your earnings!", Toast.LENGTH_LONG).show()
                        }
                    mine && t.status == "Assigned" ->
                        GradientButton("Mark as done", Modifier.fillMaxWidth()) {
                            Repo.completeTask(t.id)
                            celebrate = true
                        }
                    else -> Spacer(Modifier.height(1.dp))
                }
            },
        ) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    GlassCard(Modifier.fillMaxWidth(), highlight = t.urgent && t.status == "Open") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${cat.emoji} ${cat.name}", color = LibRedLight, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            if (t.urgent && t.status == "Open") {
                                UrgentBadge()
                                Spacer(Modifier.width(8.dp))
                            }
                            StatusPill(t.status, statusColor(t.status))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(t.title, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(t.description, color = TextMid)
                        Spacer(Modifier.height(14.dp))
                        Row {
                            InfoBit("Budget", Repo.money(t.budget), Modifier.weight(1f), Mint)
                            InfoBit("Where", t.area, Modifier.weight(1f))
                            InfoBit("When", t.day, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("👤 Posted by ${if (mine) "you" else t.postedBy}", color = TextLo, style = MaterialTheme.typography.bodySmall)
                        if (t.assignedName != null) Text("🤝 Assigned to ${if (assignedToMe) "you" else t.assignedName}", color = Sky, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (t.photos.isNotEmpty()) {
                    item { SectionHeader("Photos") }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(t.photos) { p -> PhotoBox(p, Modifier.size(150.dp).bouncy { viewing = p }, corner = 20.dp) }
                        }
                    }
                }
                if (!mine) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GhostButton("💬  Chat with ${t.postedBy.substringBefore(' ')}", Modifier.weight(1f)) {
                                val other = if (t.ownerId == "seed") "poster_${t.id}" else t.ownerId
                                val id = Repo.openChat(other, t.postedBy, t.phone, t.title)
                                nav.push(Screen.Chat(id))
                            }
                            GhostButton("📞", Modifier.width(56.dp)) { openDial(ctx, t.phone) }
                        }
                    }
                }
                item { SectionHeader("Offers (${t.offers.size})") }
                if (t.offers.isEmpty()) item { Text("No offers yet. Hustlers nearby will see this task.", color = TextMid) }
                items(t.offers.size) { i ->
                    val o = t.offers[i]
                    StaggerIn(i) {
                        OfferCard(
                            o,
                            accepted = t.assignedUserId == o.userId,
                            canAccept = mine && t.status == "Open",
                            isMe = o.userId == Repo.myId,
                            onAccept = {
                                Repo.acceptOffer(t.id, o.userId)
                                Toast.makeText(ctx, "${o.name} is hired! Call or WhatsApp to agree the details.", Toast.LENGTH_LONG).show()
                            },
                            onCall = if (mine) ({ openDial(ctx, o.phone) }) else null,
                            onChat = if (mine) ({
                                val id = Repo.openChat(o.userId, o.name, o.phone, t.title)
                                nav.push(Screen.Chat(id))
                            }) else null,
                        )
                    }
                }
                if (mine && t.status != "Done") {
                    item {
                        Text(
                            "Delete this task",
                            color = Rose,
                            modifier = Modifier.fillMaxWidth().bouncy { confirmDelete = true }.padding(12.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        if (celebrate) Confetti()
        viewing?.let { p ->
            Box(
                Modifier.fillMaxSize().background(Color(0xEE000000)).bouncy { viewing = null }.padding(20.dp),
                contentAlignment = Alignment.Center,
            ) { PhotoBox(p, Modifier.fillMaxWidth().height(420.dp), corner = 24.dp) }
        }
    }

    if (offering) {
        OfferDialog(t, myOffer, onDismiss = { offering = false }) { priceUsd, msg ->
            Repo.makeOffer(t.id, priceUsd, msg)
            offering = false
            val demo = if (t.ownerId == "seed") " (Demo: the poster will reply in a few seconds.)" else ""
            Toast.makeText(ctx, "Offer sent!$demo", Toast.LENGTH_LONG).show()
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = Ink3,
            title = { Text("Delete task?") },
            text = { Text("This removes \"${t.title}\" and all its offers.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    Repo.deleteTask(t.id)
                    nav.pop()
                }) { Text("Delete", color = Rose) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel", color = TextMid) } },
        )
    }
}

@Composable
private fun InfoBit(label: String, value: String, modifier: Modifier, color: Color = TextHi) {
    Column(modifier) {
        Text(label, color = TextLo, style = MaterialTheme.typography.labelSmall)
        Text(value, color = color, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun OfferCard(
    o: Offer, accepted: Boolean, canAccept: Boolean, isMe: Boolean,
    onAccept: () -> Unit, onCall: (() -> Unit)?, onChat: (() -> Unit)?,
) {
    val tasker = Repo.taskers.find { "seed_${it.id}" == o.userId || (it.userId != null && it.userId == o.userId) }
    GlassCard(Modifier.fillMaxWidth(), highlight = accepted, padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(o.name, 48.dp, tasker?.photo)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (isMe) "${o.name} (you)" else o.name, style = MaterialTheme.typography.titleMedium)
                if (tasker != null) RatingStars(tasker.rating, tasker.jobs)
            }
            Text(Repo.money(o.price), style = MaterialTheme.typography.titleLarge, color = Mint)
        }
        Spacer(Modifier.height(8.dp))
        Text("“${o.message}”", color = TextMid, style = MaterialTheme.typography.bodyMedium)
        if (accepted) {
            Spacer(Modifier.height(8.dp))
            Text("✅ Hired", color = Mint, fontWeight = FontWeight.Bold)
        }
        if (canAccept || onCall != null) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onCall != null) GhostButton("📞", Modifier.width(54.dp), height = 44.dp, onClick = onCall)
                if (onChat != null) GhostButton("💬", Modifier.width(54.dp), height = 44.dp, onClick = onChat)
                if (canAccept) GradientButton("Accept offer", Modifier.weight(1f), height = 44.dp, onClick = onAccept)
            }
        }
    }
}

@Composable
fun OfferDialog(t: TaskPost, existing: Offer?, onDismiss: () -> Unit, onSend: (Int, String) -> Unit) {
    var price by remember { mutableStateOf(Repo.fromUsd(existing?.price ?: t.budget).toString()) }
    var message by remember { mutableStateOf(existing?.message ?: "") }
    val amount = price.toIntOrNull() ?: 0
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Ink3,
        title = { Text("Offer to do this task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Budget: ${Repo.money(t.budget)}", color = TextMid)
                HustleField(price, { v -> price = v.filter { c -> c.isDigit() }.take(7) }, "Your price", keyboard = KeyboardType.Number, prefix = Repo.moneySymbol() + " ")
                HustleField(message, { message = it.take(200) }, "Message", placeholder = "Why you're the right person", singleLine = false, minLines = 2)
            }
        },
        confirmButton = {
            TextButton(enabled = amount > 0, onClick = { onSend(Repo.toUsd(amount), message.trim()) }) { Text("Send offer", color = LibRedLight) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMid) } },
    )
}
