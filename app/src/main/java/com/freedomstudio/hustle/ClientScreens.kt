@file:OptIn(ExperimentalLayoutApi::class)

package com.freedomstudio.hustle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ======================= Client home =======================

@Composable
fun ClientHome(nav: Nav, onTab: (Int) -> Unit) {
    val user = Repo.currentUser
    var query by rememberSaveable { mutableStateOf("") }
    val first = user?.name?.substringBefore(' ').orEmpty()

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiberiaFlag(Modifier.width(26.dp).height(15.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("${greeting()},", color = TextMid, style = MaterialTheme.typography.bodyLarge)
                    }
                    Text("$first 👋🏾", style = MaterialTheme.typography.headlineMedium)
                }
                CurrencyToggle()
                Spacer(Modifier.width(10.dp))
                Box(Modifier.bouncy { onTab(3) }) { Avatar(user?.name ?: "?", 46.dp, user?.photo) }
            }
        }
        item { HomeHero(nav) }
        item {
            HustleField(
                query, { query = it }, "Search services, hustlers or areas",
                leading = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextMid) },
            )
        }
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            val results = Repo.taskers.filter { t ->
                t.userId != Repo.myId && (t.name.lowercase().contains(q) || t.area.lowercase().contains(q) ||
                    Repo.category(t.categoryId).name.lowercase().contains(q))
            }
            item { SectionHeader("${results.size} hustler(s) found") }
            if (results.isEmpty()) item { EmptyState("🔍", "Nothing found", "Try another service or area, like \"Sinkor\".") }
            items(results, key = { "q" + it.id }) { t -> TaskerRowCard(t) { nav.push(Screen.TaskerProfile(t.id)) } }
        } else {
            item { SectionHeader("Popular services") }
            item { CategoryBento(nav) }
            item { SectionHeader("Top hustlers near you", "See all") { nav.push(Screen.Hustlers) } }
            item {
                val top = Repo.taskers.filter { it.jobs > 0 && it.userId != Repo.myId }.sortedByDescending { it.rating * 100 + it.jobs / 10.0 }.take(8)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(top.size) { i ->
                        StaggerIn(i) { TaskerMiniCard(top[i]) { nav.push(Screen.TaskerProfile(top[i].id)) } }
                    }
                }
            }
            val myOpen = Repo.myPostedTasks().filter { it.status != "Done" }
            if (myOpen.isNotEmpty()) {
                item { SectionHeader("Your tasks", "View all") { onTab(1) } }
                items(myOpen.take(2), key = { "mt" + it.id }) { t -> TaskCard(t) { nav.push(Screen.TaskDetail(t.id)) } }
            }
            item { SectionHeader("How LIBhustle works") }
            item { HowItWorks() }
        }
    }
}

@Composable
private fun HomeHero(nav: Nav) {
    val shape = RoundedCornerShape(30.dp)
    Box(
        Modifier.fillMaxWidth().height(230.dp).clip(shape)
            .background(Brush.linearGradient(listOf(FlagBlue, Color(0xFF0B1E5C), Color(0xFF6A0A1F))))
            .border(1.dp, Brush.linearGradient(listOf(LibBlue, LibRed, LibBlue)), shape),
    ) {
        Box(Modifier.fillMaxSize().padding(start = 120.dp)) { Hero3D(Modifier.fillMaxSize()) }
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(0f to Color(0xE6001A4A), 0.55f to Color(0x99001A4A), 1f to Color.Transparent),
            ),
        )
        FlagStripes(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(5.dp))
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Wetin you need\ndone today?", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp, lineHeight = 31.sp), color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text("Post a task. Get offers\nin minutes.", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
            }
            Box(
                Modifier.bouncy { nav.push(Screen.PostTask) }.clip(RoundedCornerShape(16.dp)).background(LibRed)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
            ) { Text("📣  Post a task", color = Color.White, fontWeight = FontWeight.ExtraBold) }
        }
    }
}

@Composable
private fun CategoryBento(nav: Nav) {
    val cats = Seed.categories
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigCategoryTile(cats[0], Modifier.weight(1f), 0) { nav.push(Screen.CategoryList(cats[0].id)) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallCategoryTile(cats[1], Modifier.fillMaxWidth(), 1) { nav.push(Screen.CategoryList(cats[1].id)) }
                SmallCategoryTile(cats[2], Modifier.fillMaxWidth(), 2) { nav.push(Screen.CategoryList(cats[2].id)) }
            }
        }
        cats.drop(3).chunked(3).forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEachIndexed { i, c ->
                    CompactCategoryTile(c, Modifier.weight(1f), 3 + r * 3 + i) { nav.push(Screen.CategoryList(c.id)) }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private fun catBrush(c: Category) = Brush.linearGradient(listOf(Color(c.color), lerp(Color(c.color), Color.Black, 0.55f)))

/** Dark fade at the bottom of colourful tiles so white text stays readable. */
private val tileScrim = Brush.verticalGradient(0f to Color.Transparent, 0.45f to Color(0x33000000), 1f to Color(0xB3000000))
private val textShadow = Shadow(Color(0x99000000), Offset(0f, 2f), 6f)

@Composable
private fun BigCategoryTile(c: Category, modifier: Modifier, index: Int, onClick: () -> Unit) {
    val count = Repo.taskers.count { it.categoryId == c.id }
    Box(modifier) {
        StaggerIn(index) {
            Box(
                Modifier.fillMaxWidth().height(172.dp).bouncy(onClick = onClick).clip(RoundedCornerShape(26.dp)).background(catBrush(c)).background(tileScrim).padding(16.dp),
            ) {
                Text(c.emoji, fontSize = 54.sp, modifier = Modifier.align(Alignment.TopEnd))
                Column(Modifier.align(Alignment.BottomStart)) {
                    Text(c.name, style = MaterialTheme.typography.titleLarge.copy(shadow = textShadow), color = Color.White)
                    Text("$count hustlers", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(shadow = textShadow))
                }
            }
        }
    }
}

@Composable
private fun SmallCategoryTile(c: Category, modifier: Modifier, index: Int, onClick: () -> Unit) {
    Box(modifier) {
        StaggerIn(index) {
            Row(
                Modifier.fillMaxWidth().height(80.dp).bouncy(onClick = onClick).clip(RoundedCornerShape(22.dp)).background(catBrush(c)).background(Color(0x33000000)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(c.emoji, fontSize = 28.sp)
                Spacer(Modifier.width(10.dp))
                Text(c.name, style = MaterialTheme.typography.titleMedium.copy(shadow = textShadow), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CompactCategoryTile(c: Category, modifier: Modifier, index: Int, onClick: () -> Unit) {
    Box(modifier) {
        StaggerIn(index) {
            Column(
                Modifier.fillMaxWidth().bouncy(onClick = onClick).clip(RoundedCornerShape(22.dp))
                    .background(Color(0x0FFFFFFF)).border(1.dp, Stroke, RoundedCornerShape(22.dp)).padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(Color(c.color).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) { Text(c.emoji, fontSize = 22.sp) }
                Spacer(Modifier.height(8.dp))
                Text(c.name, style = MaterialTheme.typography.labelMedium, color = TextHi, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun HowItWorks() {
    val steps = listOf(
        Triple("📣", "Post your task", "Say what you need, your budget and when."),
        Triple("💬", "Get offers", "Local hustlers send offers. Compare ratings and prices."),
        Triple("✅", "Get it done", "Accept the best one. Pay cash or mobile money after."),
    )
    GlassCard(Modifier.fillMaxWidth()) {
        steps.forEachIndexed { i, (e, t, d) ->
            Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(LibBlue, LibRed))), contentAlignment = Alignment.Center) {
                    Text(e, fontSize = 22.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("${i + 1}. $t", style = MaterialTheme.typography.titleMedium)
                    Text(d, color = TextMid, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

// ======================= Tasker cards =======================

@Composable
fun TaskerMiniCard(t: Tasker, onClick: () -> Unit) {
    val cat = Repo.category(t.categoryId)
    GlassCard(Modifier.width(168.dp), onClick = onClick, padding = 14.dp) {
        Avatar(t.name, 58.dp, t.photo, ring = true)
        Spacer(Modifier.height(10.dp))
        Text(t.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${cat.emoji} ${cat.name}", color = TextMid, style = MaterialTheme.typography.bodySmall, maxLines = 1)
        Spacer(Modifier.height(8.dp))
        RatingStars(t.rating, t.jobs)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(Repo.money(t.rate), style = MaterialTheme.typography.titleMedium, color = Mint)
            Text(" /hr", color = TextLo, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TaskerRowCard(t: Tasker, onClick: () -> Unit) {
    val cat = Repo.category(t.categoryId)
    GlassCard(Modifier.fillMaxWidth(), onClick = onClick, padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(t.name, 58.dp, t.photo)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(t.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    if (t.verified) Text("  ✔", color = Sky, fontWeight = FontWeight.Bold)
                }
                Text("${cat.emoji} ${cat.name} · ${t.area}", color = TextMid, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                RatingStars(t.rating, t.jobs)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(Repo.money(t.rate), style = MaterialTheme.typography.titleMedium, color = Mint)
                Text("per hour", color = TextLo, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

// ======================= Browse =======================

@Composable
fun HustlersTab(nav: Nav, showTitle: Boolean = true) {
    var cat by rememberSaveable { mutableStateOf("all") }
    var sort by rememberSaveable { mutableStateOf("Top rated") }
    val base = Repo.taskers.filter { (cat == "all" || it.categoryId == cat) && it.userId != Repo.myId }
    val list = when (sort) {
        "Lowest price" -> base.sortedBy { it.rate }
        "Most jobs" -> base.sortedByDescending { it.jobs }
        else -> base.sortedByDescending { it.rating }
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = if (showTitle) 16.dp else 0.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                if (showTitle) Text("Find a hustler", style = MaterialTheme.typography.headlineMedium)
                Text("${list.size} available in Monrovia", color = TextMid)
            }
        }
        item {
            val labels = listOf("All") + Seed.categories.map { "${it.emoji} ${it.name}" }
            val ids = listOf("all") + Seed.categories.map { it.id }
            ChipRow(labels, labels[ids.indexOf(cat).coerceAtLeast(0)], PaddingValues(horizontal = 20.dp)) { label -> cat = ids[labels.indexOf(label)] }
        }
        item { ChipRow(listOf("Top rated", "Lowest price", "Most jobs"), sort, PaddingValues(horizontal = 20.dp)) { sort = it } }
        if (list.isEmpty()) item { EmptyState("🙌🏾", "No hustlers here yet", "Check another service.") }
        items(list.size) { i ->
            val t = list[i]
            Box(Modifier.padding(horizontal = 20.dp)) {
                StaggerIn(i) { TaskerRowCard(t) { nav.push(Screen.TaskerProfile(t.id)) } }
            }
        }
    }
}

@Composable
fun CategoryScreen(categoryId: String, nav: Nav) {
    val cat = Repo.category(categoryId)
    var sort by rememberSaveable { mutableStateOf("Top rated") }
    val base = Repo.taskers.filter { it.categoryId == categoryId && it.userId != Repo.myId }
    val list = when (sort) {
        "Lowest price" -> base.sortedBy { it.rate }
        "Most jobs" -> base.sortedByDescending { it.jobs }
        else -> base.sortedByDescending { it.rating }
    }
    SubScreen("${cat.emoji} ${cat.name}", nav) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassCard(Modifier.fillMaxWidth(), highlight = true) {
                    Text("Can't choose?", style = MaterialTheme.typography.titleMedium)
                    Text("Post a task and let ${cat.name.lowercase()} hustlers send you offers.", color = TextMid, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    GradientButton("Post a ${cat.name.lowercase()} task", Modifier.fillMaxWidth(), height = 46.dp) { nav.push(Screen.PostTask) }
                }
            }
            item { ChipRow(listOf("Top rated", "Lowest price", "Most jobs"), sort) { sort = it } }
            if (list.isEmpty()) item { EmptyState("🙌🏾", "No hustlers here yet", "Post a task and hustlers will find you.") }
            items(list.size) { i ->
                val t = list[i]
                StaggerIn(i) { TaskerRowCard(t) { nav.push(Screen.TaskerProfile(t.id)) } }
            }
        }
    }
}

// ======================= Tasker profile =======================

@Composable
fun TaskerProfileScreen(taskerId: String, nav: Nav) {
    val t = Repo.tasker(taskerId)
    if (t == null) {
        NotFound(nav)
        return
    }
    val ctx = LocalContext.current
    val cat = Repo.category(t.categoryId)
    val first = t.name.substringBefore(' ')
    val isMe = t.userId == Repo.myId
    SubScreen(
        if (isMe) "Your public profile" else t.name, nav,
        bottomBar = if (isMe) null else {
            {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostButton("📞", Modifier.width(60.dp), height = 56.dp) { openDial(ctx, t.phone) }
                    GhostButton("💬", Modifier.width(60.dp), height = 56.dp) {
                        val id = Repo.openChat(t.userId ?: "seed_${t.id}", t.name, t.phone, "${cat.emoji} ${cat.name} enquiry")
                        nav.push(Screen.Chat(id))
                    }
                    GradientButton("Book $first · ${Repo.money(t.rate)}/hr", Modifier.weight(1f)) { nav.push(Screen.BookTasker(t.id)) }
                }
            }
        },
    ) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                AppearScale {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar(t.name, 118.dp, t.photo, ring = true)
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t.name, style = MaterialTheme.typography.headlineSmall)
                            if (t.verified) Text("  ✔", color = Sky, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Text("${cat.emoji} ${cat.name} · ${t.area}", color = TextMid)
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(if (t.jobs == 0) "New" else String.format(java.util.Locale.US, "%.1f★", t.rating), "Rating", Modifier.weight(1f))
                    StatTile("${t.jobs}", "Jobs done", Modifier.weight(1f))
                    StatTile(Repo.money(t.rate), "Per hour", Modifier.weight(1f))
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("About", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(t.bio, color = TextMid)
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Why book $first", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            if (t.verified) "🛡️ ID verified" else "✨ New hustler",
                            "📍 ${t.area}",
                            "⚡ Replies in ~1 hr",
                            "💵 Cash or MoMo",
                        ).forEach { tag ->
                            Text(tag, style = MaterialTheme.typography.labelMedium, modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0x14FFFFFF)).padding(horizontal = 12.dp, vertical = 7.dp))
                        }
                    }
                }
            }
            item { SectionHeader("Reviews (${t.reviews.size})") }
            if (t.reviews.isEmpty()) item { Text("No reviews yet.", color = TextMid) }
            items(t.reviews.size) { i ->
                val r = t.reviews[i]
                StaggerIn(i) {
                    GlassCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(r.author, 36.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(r.author, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Text("★".repeat(r.rating), color = Amber)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(r.text, color = TextMid)
                    }
                }
            }
        }
    }
}

@Composable
fun StatTile(value: String, label: String, modifier: Modifier) {
    GlassCard(modifier, padding = 12.dp, corner = 20.dp) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = TextHi, maxLines = 1, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextLo, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

// ======================= Booking =======================

@Composable
fun BookScreen(taskerId: String, nav: Nav) {
    val t = Repo.tasker(taskerId)
    if (t == null) {
        NotFound(nav)
        return
    }
    var desc by rememberSaveable { mutableStateOf("") }
    var day by rememberSaveable { mutableStateOf("Today") }
    var time by rememberSaveable { mutableStateOf("Morning") }
    var hours by rememberSaveable { mutableIntStateOf(2) }
    var address by rememberSaveable { mutableStateOf("") }
    var payment by rememberSaveable { mutableStateOf("Cash") }
    val total = t.rate * hours
    val valid = desc.isNotBlank() && address.isNotBlank()

    SubScreen(
        "Book ${t.name.substringBefore(' ')}", nav,
        bottomBar = {
            GradientButton(if (valid) "Confirm · ${Repo.money(total)}" else "Add details & address", Modifier.fillMaxWidth(), enabled = valid) {
                val b = Repo.addBooking(t, desc.trim(), day, time, hours, address.trim(), payment)
                nav.replace(Screen.BookingDone(b.id))
            }
        },
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GlassCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(t.name, 48.dp, t.photo)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.name, style = MaterialTheme.typography.titleMedium)
                        RatingStars(t.rating, t.jobs)
                    }
                    Text(Repo.money(t.rate) + "/hr", color = Mint, fontWeight = FontWeight.Bold)
                }
            }
            HustleField(desc, { desc = it }, "Describe the task", placeholder = "e.g. Kitchen sink leaking under the cabinet", singleLine = false, minLines = 3)
            FieldLabel("When?")
            ChipRow(listOf("Today", "Tomorrow", "This weekend", "Next week"), day) { day = it }
            FieldLabel("Time")
            ChipRow(listOf("Morning", "Afternoon", "Evening"), time) { time = it }
            FieldLabel("Estimated hours")
            Row(verticalAlignment = Alignment.CenterVertically) {
                GhostButton("−", Modifier.width(56.dp)) { if (hours > 1) hours -= 1 }
                Text("$hours hr", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 22.dp))
                GhostButton("+", Modifier.width(56.dp)) { if (hours < 12) hours += 1 }
            }
            HustleField(
                address, { address = it }, "Address / landmark", placeholder = "e.g. 15th Street Sinkor, behind the gas station",
                leading = { Icon(Icons.Filled.LocationOn, contentDescription = null, tint = LibRed) },
            )
            FieldLabel("Payment")
            ChipRow(listOf("Cash", "Orange Money", "MTN MoMo"), payment) { payment = it }
            GlassCard(Modifier.fillMaxWidth(), highlight = true) {
                Row {
                    Text("${Repo.money(t.rate)} × $hours hr", color = TextMid, modifier = Modifier.weight(1f))
                    AnimatedMoney(total, MaterialTheme.typography.titleLarge, Mint)
                }
                Text("Pay ${t.name.substringBefore(' ')} directly after the job is done.", color = TextLo, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun BookingDoneScreen(bookingId: String, nav: Nav) {
    val b = Repo.booking(bookingId)
    Box(Modifier.fillMaxSize().background(Ink)) {
        AnimatedBackdrop()
        Column(
            Modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AppearScale { Text("🎉", fontSize = 96.sp) }
            Spacer(Modifier.height(10.dp))
            GradientText("Booked!", MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(10.dp))
            if (b != null) {
                Text("${b.taskerName} will come ${b.day.lowercase()} (${b.time.lowercase()}).", color = TextMid)
                Text("Estimated ${Repo.money(b.total)} · ${b.payment}", color = TextMid)
            }
            Spacer(Modifier.height(30.dp))
            GradientButton("View my bookings", Modifier.fillMaxWidth()) { nav.goTab(1) }
            Spacer(Modifier.height(10.dp))
            GhostButton("Back to home", Modifier.fillMaxWidth()) { nav.goTab(0) }
        }
        Confetti()
    }
}

// ======================= Activity (client) =======================

@Composable
fun ActivityTab(nav: Nav) {
    var seg by rememberSaveable { mutableIntStateOf(0) }
    var rating by remember { mutableStateOf<Booking?>(null) }
    val bookings = Repo.myBookings()
    val myTasks = Repo.myPostedTasks()
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("Activity", style = MaterialTheme.typography.headlineMedium) }
        item { Segmented(listOf("My tasks (${myTasks.size})", "Bookings (${bookings.size})"), seg) { seg = it } }
        if (seg == 0) {
            if (myTasks.isEmpty()) {
                item { EmptyState("📝", "No tasks posted", "Tap the + button to post your first task.") }
                item { GradientButton("Post a task", Modifier.fillMaxWidth()) { nav.push(Screen.PostTask) } }
            }
            items(myTasks.size) { i ->
                val t = myTasks[i]
                StaggerIn(i) { TaskCard(t) { nav.push(Screen.TaskDetail(t.id)) } }
            }
        } else {
            if (bookings.isEmpty()) item { EmptyState("📅", "No bookings yet", "Find a hustler and book them directly.") }
            items(bookings.size) { i ->
                val b = bookings[i]
                StaggerIn(i) { BookingCard(b, nav) { rating = b } }
            }
        }
    }
    rating?.let { b ->
        RateDialog(b.taskerName, onDismiss = { rating = null }) { stars, comment ->
            Repo.rateBooking(b.id, stars, comment)
            rating = null
        }
    }
}

@Composable
fun BookingCard(b: Booking, nav: Nav, onRate: () -> Unit) {
    val cat = Repo.category(b.categoryId)
    val ctx = LocalContext.current
    val phone = Repo.tasker(b.taskerId)?.phone
    GlassCard(Modifier.fillMaxWidth(), onClick = { nav.push(Screen.TaskerProfile(b.taskerId)) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${cat.emoji} ${cat.name}", color = LibRedLight, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            StatusPill(b.status, statusColor(b.status))
        }
        Spacer(Modifier.height(6.dp))
        Text(b.taskerName, style = MaterialTheme.typography.titleLarge)
        Text(b.description, color = TextMid, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(8.dp))
        Text("📅 ${b.day} · ${b.time}    💵 ${Repo.money(b.total)}", color = TextLo, style = MaterialTheme.typography.bodySmall)
        Text("📍 ${b.address}", color = TextLo, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        when (b.status) {
            "Confirmed" -> {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (phone != null) GhostButton("💬", Modifier.width(54.dp), height = 46.dp) {
                        val tk = Repo.tasker(b.taskerId)
                        val id = Repo.openChat(tk?.userId ?: "seed_${b.taskerId}", b.taskerName, phone, "Booking: ${b.description.take(30)}")
                        nav.push(Screen.Chat(id))
                    }
                    GhostButton("Cancel", Modifier.weight(1f), color = Rose, height = 46.dp) { Repo.setBookingStatus(b.id, "Cancelled") }
                    GradientButton("Job done", Modifier.weight(1f), height = 46.dp) { Repo.setBookingStatus(b.id, "Completed") }
                }
            }
            "Completed" -> {
                Spacer(Modifier.height(12.dp))
                if (!b.rated) GradientButton("⭐ Rate ${b.taskerName.substringBefore(' ')}", Modifier.fillMaxWidth(), height = 46.dp, onClick = onRate)
                else Text("✅ You rated this job", color = Mint, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun RateDialog(name: String, onDismiss: () -> Unit, onSubmit: (Int, String) -> Unit) {
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Ink3,
        title = { Text("Rate $name") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { i ->
                        Text(
                            "★",
                            fontSize = 38.sp,
                            color = if (i <= stars) Amber else Color(0x33FFFFFF),
                            modifier = Modifier.bouncy { stars = i },
                        )
                    }
                }
                HustleField(comment, { comment = it }, "Comment (optional)", singleLine = false)
            }
        },
        confirmButton = { TextButton(onClick = { onSubmit(stars, comment.trim()) }) { Text("Submit", color = LibRedLight) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Later", color = TextMid) } },
    )
}
