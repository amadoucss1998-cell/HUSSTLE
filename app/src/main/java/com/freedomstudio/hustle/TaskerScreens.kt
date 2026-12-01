@file:OptIn(ExperimentalLayoutApi::class)

package com.freedomstudio.hustle

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ======================= Job feed =======================

@Composable
fun JobsTab(nav: Nav) {
    val user = Repo.currentUser
    val me = Repo.myTasker()
    var cat by rememberSaveable { mutableStateOf(me?.categoryId ?: "all") }
    val all = Repo.openJobsForTaskers()
    val urgent = all.filter { it.urgent }
    val list = all.filter { cat == "all" || it.categoryId == cat }
    val score = Repo.hustleScore()

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiberiaFlag(Modifier.width(26.dp).height(15.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("${greeting()},", color = TextMid)
                    }
                    Text("${user?.name?.substringBefore(' ').orEmpty()} 💪🏾", style = MaterialTheme.typography.headlineMedium)
                }
                CurrencyToggle()
                Spacer(Modifier.width(10.dp))
                Avatar(user?.name ?: "?", 46.dp, user?.photo)
            }
        }
        item {
            Box(Modifier.padding(horizontal = 20.dp)) {
                GlassCard(Modifier.fillMaxWidth(), highlight = true, onClick = { Repo.toggleAvailable() }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(if (Repo.available) "🟢 You're available" else "⚪ You're offline", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (Repo.available) "Posters can see you. ${Repo.level(score)} · score $score" else "Tap to start getting jobs",
                                color = TextMid, style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        HustleSwitch(Repo.available)
                    }
                }
            }
        }
        if (me == null) {
            item {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    GlassCard(Modifier.fillMaxWidth(), onClick = { nav.push(Screen.TaskerSetup) }) {
                        Text("✨ Finish your hustler profile", style = MaterialTheme.typography.titleMedium)
                        Text("Add your service, area and rate so clients can book you directly.", color = TextMid, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        if (urgent.isNotEmpty()) {
            item { Box(Modifier.padding(horizontal = 20.dp)) { SectionHeader("🔥 Need it NOW") } }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 20.dp)) {
                    items(urgent.size) { i ->
                        val t = urgent[i]
                        StaggerIn(i) { UrgentJobCard(t) { nav.push(Screen.TaskDetail(t.id)) } }
                    }
                }
            }
        }
        item { Box(Modifier.padding(horizontal = 20.dp)) { SectionHeader("Jobs near you") } }
        item {
            val labels = listOf("All") + Seed.categories.map { "${it.emoji} ${it.name}" }
            val ids = listOf("all") + Seed.categories.map { it.id }
            ChipRow(labels, labels[ids.indexOf(cat).coerceAtLeast(0)], PaddingValues(horizontal = 20.dp)) { label -> cat = ids[labels.indexOf(label)] }
        }
        if (list.isEmpty()) item { EmptyState("🕊️", "No open jobs here", "Try \"All\" or check back soon.") }
        items(list.size) { i ->
            val t = list[i]
            Box(Modifier.padding(horizontal = 20.dp)) {
                StaggerIn(i) { TaskCard(t) { nav.push(Screen.TaskDetail(t.id)) } }
            }
        }
    }
}

@Composable
private fun UrgentJobCard(t: TaskPost, onClick: () -> Unit) {
    val cat = Repo.category(t.categoryId)
    Column(
        Modifier.width(230.dp).bouncy(onClick = onClick).clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF6A0A1F), Color(0xFF2A0610))))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(cat.emoji, fontSize = 26.sp, modifier = Modifier.weight(1f))
            UrgentBadge()
        }
        Spacer(Modifier.height(10.dp))
        Text(t.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = Color.White)
        Text("📍 ${t.area}", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(10.dp))
        Text(Repo.money(t.budget), style = MaterialTheme.typography.headlineSmall, color = Amber)
    }
}

// ======================= My jobs =======================

@Composable
fun MyJobsTab(nav: Nav) {
    var seg by rememberSaveable { mutableIntStateOf(0) }
    val offers = Repo.myOffersOpen()
    val won = Repo.myWonJobs()
    val done = Repo.myDoneJobs()
    val bookings = Repo.bookingsForMe()
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("My jobs", style = MaterialTheme.typography.headlineMedium) }
        item { Segmented(listOf("Offers ${offers.size}", "Won ${won.size}", "Done ${done.size}"), seg) { seg = it } }
        val list = when (seg) {
            0 -> offers
            1 -> won
            else -> done
        }
        if (list.isEmpty()) {
            item {
                when (seg) {
                    0 -> EmptyState("📨", "No pending offers", "Open a job from the feed and send an offer.")
                    1 -> EmptyState("🏆", "No active jobs", "When a poster accepts your offer, it shows up here.")
                    else -> EmptyState("✅", "No finished jobs yet", "Complete jobs to earn and level up.")
                }
            }
        }
        items(list.size) { i ->
            val t = list[i]
            StaggerIn(i) { TaskCard(t) { nav.push(Screen.TaskDetail(t.id)) } }
        }
        if (seg == 1 && bookings.isNotEmpty()) {
            item { SectionHeader("Direct bookings") }
            items(bookings.size) { i ->
                val b = bookings[i]
                GlassCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(b.clientName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusPill(b.status, statusColor(b.status))
                    }
                    Text(b.description, color = TextMid)
                    Text("📅 ${b.day} · ${b.time}   💵 ${Repo.money(b.total)}", color = TextLo, style = MaterialTheme.typography.bodySmall)
                    Text("📍 ${b.address}", color = TextLo, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

// ======================= Earnings =======================

@Composable
fun EarningsTab(nav: Nav) {
    val total = Repo.totalEarned()
    val week = Repo.weeklyEarnings()
    val weekTotal = week.sumOf { it.second }
    val score = Repo.hustleScore()
    val level = Repo.level(score)
    val jobs = Repo.myEarnings()
    val fmt = SimpleDateFormat("d MMM, HH:mm", Locale.US)

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Earnings", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                CurrencyToggle()
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(FlagBlue, Color(0xFF0B3D91), Color(0xFF7A0A22))))
                    .padding(22.dp),
            ) {
                Column {
                    Text("Total earned", color = Color.White.copy(alpha = 0.75f))
                    AnimatedMoney(total, MaterialTheme.typography.displaySmall, Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text("This week: ${Repo.money(weekTotal)} · ${jobs.size} paid job${if (jobs.size == 1) "" else "s"}", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(18.dp))
                    WeekBars(week)
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), highlight = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ScoreRing(score, 130.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Level", color = TextLo, style = MaterialTheme.typography.labelMedium)
                        GradientText(level, MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(6.dp))
                        val next = when {
                            score < 50 -> 50
                            score < 70 -> 70
                            score < 90 -> 90
                            else -> 100
                        }
                        Text(if (score >= 100) "Max level. You're a legend!" else "${next - score} points to the next level", color = TextMid, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                        Text("Earn points by finishing jobs, sending offers, getting good ratings and adding a photo.", color = TextLo, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item { SectionHeader("Badges") }
        item {
            val doneCount = jobs.size
            val badges = listOf(
                Triple("🥇", "First job", doneCount >= 1),
                Triple("🔥", "5 jobs", doneCount >= 5),
                Triple("💎", "Pro level", score >= 70),
                Triple("📸", "Photo added", Repo.currentUser?.photo != null),
                Triple("🧰", "Profile set", Repo.myTasker() != null),
                Triple("👑", "Legend", score >= 90),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                badges.forEachIndexed { i, (e, label, unlocked) ->
                    StaggerIn(i) {
                        Column(
                            Modifier.width(100.dp).clip(RoundedCornerShape(20.dp))
                                .background(if (unlocked) Brush.linearGradient(listOf(LibBlue.copy(alpha = 0.35f), LibRed.copy(alpha = 0.25f))) else Brush.linearGradient(listOf(Color(0x0DFFFFFF), Color(0x0DFFFFFF))))
                                .padding(vertical = 14.dp)
                                .graphicsLayer { alpha = if (unlocked) 1f else 0.45f },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(if (unlocked) e else "🔒", fontSize = 28.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium, color = TextHi)
                        }
                    }
                }
            }
        }
        item { SectionHeader("Recent payouts") }
        if (jobs.isEmpty()) {
            item { EmptyState("💸", "No earnings yet", "Send offers on jobs. When you finish one, your pay shows here.") }
            item { GradientButton("Find jobs", Modifier.fillMaxWidth()) { nav.goTab(0) } }
        }
        items(jobs.size) { i ->
            val e = jobs[i]
            StaggerIn(i) {
                GlassCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Mint.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                            Text("💰", fontSize = 20.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(fmt.format(Date(e.at)), color = TextLo, style = MaterialTheme.typography.labelSmall)
                        }
                        Text("+" + Repo.money(e.amount), color = Mint, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekBars(week: List<Pair<String, Int>>) {
    val max = (week.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    val grow = remember { Animatable(0f) }
    LaunchedEffect(week) { grow.animateTo(1f, tween(1200, easing = FastOutSlowInEasing)) }
    Row(Modifier.fillMaxWidth().height(110.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
        week.forEachIndexed { i, (day, amount) ->
            val frac = (amount.toFloat() / max).coerceIn(0.04f, 1f) * grow.value
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Box(
                    Modifier.fillMaxWidth().weight(1f, fill = false).fillMaxHeight(frac * 0.82f).clip(RoundedCornerShape(8.dp))
                        .background(if (i == week.lastIndex) Brush.verticalGradient(listOf(LibRedLight, LibRed)) else Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.25f)))),
                )
                Spacer(Modifier.height(6.dp))
                Text(day.take(1), color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

// ======================= Tasker profile setup =======================

@Composable
fun TaskerSetupScreen(nav: Nav) {
    val me = Repo.myTasker()
    var cat by rememberSaveable { mutableStateOf(me?.categoryId ?: Seed.categories.first().id) }
    var area by rememberSaveable { mutableStateOf(me?.area ?: Seed.areas.first()) }
    var rate by rememberSaveable { mutableStateOf(me?.let { Repo.fromUsd(it.rate).toString() } ?: "") }
    var bio by rememberSaveable { mutableStateOf(me?.bio ?: "") }
    val amount = rate.toIntOrNull() ?: 0
    SubScreen(
        if (me == null) "Set up hustler profile" else "Edit hustler profile", nav,
        bottomBar = {
            GradientButton("Save profile", Modifier.fillMaxWidth(), enabled = amount > 0) {
                Repo.saveTaskerProfile(cat, area, Repo.toUsd(amount), bio.trim())
                nav.pop()
            }
        },
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FieldLabel("Your service")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Seed.categories.forEach { c -> HChip("${c.emoji} ${c.name}", cat == c.id) { cat = c.id } }
            }
            FieldLabel("Area you serve")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Seed.areas.forEach { a -> HChip(a, area == a) { area = a } }
            }
            HustleField(rate, { v -> rate = v.filter { c -> c.isDigit() }.take(6) }, "Hourly rate", keyboard = KeyboardType.Number, prefix = Repo.moneySymbol() + " ")
            HustleField(bio, { bio = it.take(300) }, "About you", placeholder = "Your experience, tools, what you're best at…", singleLine = false, minLines = 3)
            Spacer(Modifier.height(20.dp))
        }
    }
}
