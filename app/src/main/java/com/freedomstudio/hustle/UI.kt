@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.freedomstudio.hustle

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// ---------- Theme ----------

val Green = Color(0xFF0B7A4B)
val GreenDark = Color(0xFF075234)
val Amber = Color(0xFFFFB300)
val Bg = Color(0xFFF5F7F6)
val Muted = Color(0xFF6B7280)

@Composable
fun HustleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green, onPrimary = Color.White,
            primaryContainer = Color(0xFFD7F2E3), onPrimaryContainer = Color(0xFF00391F),
            secondary = Color(0xFFEF6C00), onSecondary = Color.White,
            secondaryContainer = Color(0xFFFFE6C2), onSecondaryContainer = Color(0xFF3A2200),
            background = Bg, surface = Color.White,
        ),
        content = content,
    )
}

// ---------- Navigation ----------

sealed interface Screen {
    data object Tabs : Screen
    data class CategoryList(val categoryId: String) : Screen
    data class TaskerProfile(val taskerId: String) : Screen
    data class BookTasker(val taskerId: String) : Screen
    data class BookingDone(val bookingId: String) : Screen
    data object PostTask : Screen
    data class TaskPosted(val taskId: String) : Screen
    data class TaskDetail(val taskId: String) : Screen
}

@Composable
fun App() {
    val stack = remember { mutableStateListOf<Screen>(Screen.Tabs) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val push: (Screen) -> Unit = { stack.add(it) }
    val pop: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    val replaceTop: (Screen) -> Unit = { next ->
        stack.removeAt(stack.lastIndex)
        stack.add(next)
    }
    val goTab: (Int) -> Unit = { t ->
        while (stack.size > 1) stack.removeAt(stack.lastIndex)
        tab = t
    }

    BackHandler(enabled = stack.size > 1 || tab != 0) {
        if (stack.size > 1) pop() else tab = 0
    }

    Surface(Modifier.fillMaxSize(), color = Bg) {
        when (val s = stack.last()) {
            Screen.Tabs -> TabsScreen(tab, { tab = it }, push)
            is Screen.CategoryList -> CategoryScreen(s.categoryId, push, pop)
            is Screen.TaskerProfile -> TaskerProfileScreen(s.taskerId, push, pop)
            is Screen.BookTasker -> BookScreen(s.taskerId, pop) { id ->
                stack.removeAt(stack.lastIndex)
                stack.add(Screen.BookingDone(id))
            }
            is Screen.BookingDone -> BookingDoneScreen(s.bookingId, onBookings = { goTab(2) }, onHome = { goTab(0) })
            Screen.PostTask -> PostTaskScreen(pop) { id -> replaceTop(Screen.TaskPosted(id)) }
            is Screen.TaskPosted -> TaskPostedScreen(s.taskId, onView = { replaceTop(Screen.TaskDetail(s.taskId)) }, onBoard = { goTab(1) })
            is Screen.TaskDetail -> TaskDetailScreen(s.taskId, pop)
        }
    }
}

@Composable
fun TabsScreen(tab: Int, onTab: (Int) -> Unit, push: (Screen) -> Unit) {
    val tabs = listOf(
        "Home" to Icons.Filled.Home,
        "Tasks" to Icons.Filled.Edit,
        "Bookings" to Icons.Filled.DateRange,
        "Earn" to Icons.Filled.Build,
        "Account" to Icons.Filled.Person,
    )
    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { onTab(i) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> HomeTab(push)
                1 -> TasksTab(push)
                2 -> BookingsTab(push, onFind = { onTab(0) })
                3 -> EarnTab(push)
                else -> AccountTab()
            }
        }
    }
}

// ---------- Home ----------

@Composable
fun HomeTab(push: (Screen) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { HomeHeader(onPost = { push(Screen.PostTask) }) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search: plumber, Sinkor, AC…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )
        }
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            val results = Repo.taskers.filter { t ->
                t.name.lowercase().contains(q) || t.area.lowercase().contains(q) ||
                    Repo.category(t.categoryId).name.lowercase().contains(q)
            }
            item { SectionTitle("${results.size} result(s)") }
            if (results.isEmpty()) {
                item { EmptyState("🔍", "No taskers found", "Try another word, like a service or an area.") }
            }
            items(results, key = { it.id }) { t -> TaskerCard(t) { push(Screen.TaskerProfile(t.id)) } }
        } else {
            item { SectionTitle("What do you need help with?") }
            items(Seed.categories.chunked(3)) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { c -> CategoryTile(c, Modifier.weight(1f)) { push(Screen.CategoryList(c.id)) } }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            item { SectionTitle("Top-rated taskers") }
            items(Repo.taskers.filter { it.jobs > 0 }.sortedByDescending { it.rating }.take(6), key = { "top_" + it.id }) { t ->
                TaskerCard(t) { push(Screen.TaskerProfile(t.id)) }
            }
        }
    }
}

@Composable
fun HomeHeader(onPost: () -> Unit) {
    val first = Repo.userName.trim().substringBefore(' ')
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Green, GreenDark)))
            .padding(20.dp),
    ) {
        Text(
            if (first.isBlank()) "Hello 👋" else "Hello, $first 👋",
            color = Color.White.copy(alpha = 0.9f),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Get help or earn money in Monrovia",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Book a verified tasker, or post a job and get offers.",
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onPost,
            colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Color(0xFF1F1300)),
        ) { Text("📣  Post a task", fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun CategoryTile(c: Category, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(Color(c.color).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) { Text(c.emoji, fontSize = 24.sp) }
            Spacer(Modifier.height(8.dp))
            Text(
                c.name,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ---------- Category list ----------

@Composable
fun CategoryScreen(categoryId: String, push: (Screen) -> Unit, pop: () -> Unit) {
    val cat = Repo.category(categoryId)
    var sort by rememberSaveable { mutableStateOf("Top rated") }
    val base = Repo.taskers.filter { it.categoryId == categoryId }
    val list = when (sort) {
        "Lowest price" -> base.sortedBy { it.rate }
        "Most jobs" -> base.sortedByDescending { it.jobs }
        else -> base.sortedByDescending { it.rating }
    }
    Scaffold(containerColor = Bg, topBar = { BackBar("${cat.emoji} ${cat.name}", pop) }) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { ChipGroup(listOf("Top rated", "Lowest price", "Most jobs"), sort) { sort = it } }
            item { Text("${list.size} tasker(s) available", color = Muted, style = MaterialTheme.typography.bodySmall) }
            if (list.isEmpty()) {
                item { EmptyState("🙌", "No taskers here yet", "Know someone good? They can join from the Earn tab.") }
            }
            items(list, key = { it.id }) { t -> TaskerCard(t) { push(Screen.TaskerProfile(t.id)) } }
        }
    }
}

// ---------- Tasker profile ----------

@Composable
fun TaskerProfileScreen(taskerId: String, push: (Screen) -> Unit, pop: () -> Unit) {
    val t = Repo.tasker(taskerId)
    if (t == null) {
        NotFound(pop)
        return
    }
    val cat = Repo.category(t.categoryId)
    val ctx = LocalContext.current
    val first = t.name.substringBefore(' ')
    Scaffold(
        containerColor = Bg,
        topBar = { BackBar(t.name, pop) },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { openDial(ctx, t.phone) },
                        modifier = Modifier.weight(1f).height(52.dp),
                    ) {
                        Icon(Icons.Filled.Phone, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Call")
                    }
                    Button(
                        onClick = { push(Screen.BookTasker(t.id)) },
                        modifier = Modifier.weight(2f).height(52.dp),
                    ) { Text("Book $first", fontWeight = FontWeight.Bold) }
                }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Avatar(t.name, 88.dp)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(t.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        if (t.verified) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Verified", tint = Green, modifier = Modifier.size(20.dp))
                        }
                    }
                    Text("${cat.emoji} ${cat.name} · ${t.area}", color = Muted)
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBox(if (t.jobs == 0) "New" else String.format(Locale.US, "★ %.1f", t.rating), "Rating", Modifier.weight(1f))
                    StatBox("${t.jobs}", "Jobs done", Modifier.weight(1f))
                    StatBox("$${t.rate}", "Per hour", Modifier.weight(1f))
                }
            }
            item {
                InfoCard("About") { Text(t.bio, style = MaterialTheme.typography.bodyMedium) }
            }
            item {
                InfoCard("Why book $first") {
                    Text(if (t.verified) "✅ ID verified by Hustle" else "🆕 New on Hustle")
                    Text("📍 Serves ${t.area} and nearby")
                    Text("⏱ Usually replies within 1 hour")
                    Text("💵 Pay cash or mobile money after the job")
                    TextButton(onClick = { openWhatsApp(ctx, t.phone) }) { Text("💬 Chat on WhatsApp") }
                }
            }
            item { SectionTitle("Reviews (${t.reviews.size})") }
            if (t.reviews.isEmpty()) {
                item { Text("No reviews yet. Be the first to book!", color = Muted) }
            }
            items(t.reviews) { r -> ReviewCard(r) }
        }
    }
}

@Composable
fun ReviewCard(r: Review) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(r.author, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text("★".repeat(r.rating) + "☆".repeat(5 - r.rating), color = Amber)
            }
            Spacer(Modifier.height(4.dp))
            Text(r.text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// ---------- Booking ----------

@Composable
fun BookScreen(taskerId: String, pop: () -> Unit, onBooked: (String) -> Unit) {
    val t = Repo.tasker(taskerId)
    if (t == null) {
        NotFound(pop)
        return
    }
    var desc by rememberSaveable { mutableStateOf("") }
    var day by rememberSaveable { mutableStateOf("Today") }
    var time by rememberSaveable { mutableStateOf("Morning (8–12)") }
    var hours by rememberSaveable { mutableIntStateOf(2) }
    var address by rememberSaveable { mutableStateOf("") }
    var payment by rememberSaveable { mutableStateOf("Cash") }
    val total = t.rate * hours
    val valid = desc.isNotBlank() && address.isNotBlank()

    Scaffold(
        containerColor = Bg,
        topBar = { BackBar("Book ${t.name}", pop) },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Button(
                    enabled = valid,
                    onClick = {
                        val b = Repo.addBooking(t, desc.trim(), day, time, hours, address.trim(), payment)
                        onBooked(b.id)
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
                ) {
                    Text(if (valid) "Confirm booking · $$total" else "Add task details and address", fontWeight = FontWeight.Bold)
                }
            }
        },
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(t.name, 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.name, fontWeight = FontWeight.Bold)
                        Text(Repo.category(t.categoryId).name, color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("$${t.rate}/hr", color = Green, fontWeight = FontWeight.Bold)
                }
            }
            Label("Describe the task")
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                placeholder = { Text("e.g. The kitchen sink is leaking under the cabinet") },
            )
            Label("When?")
            ChipGroup(listOf("Today", "Tomorrow", "This weekend", "Next week"), day) { day = it }
            Label("Time")
            ChipGroup(listOf("Morning (8–12)", "Afternoon (12–4)", "Evening (4–7)"), time) { time = it }
            Label("Estimated hours")
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { if (hours > 1) hours -= 1 }) { Text("−") }
                Text(
                    "$hours hr",
                    modifier = Modifier.padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedButton(onClick = { if (hours < 12) hours += 1 }) { Text("+") }
            }
            Label("Address / landmark")
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. 15th Street Sinkor, behind the gas station") },
                leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
            )
            Label("Payment")
            ChipGroup(listOf("Cash", "Orange Money", "MTN MoMo"), payment) { payment = it }
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row {
                        Text("$${t.rate}/hr × $hours hr", modifier = Modifier.weight(1f))
                        Text("$$total", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "You pay the tasker directly after the job is done.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun BookingDoneScreen(bookingId: String, onBookings: () -> Unit, onHome: () -> Unit) {
    val b = Repo.booking(bookingId)
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🎉", fontSize = 72.sp)
        Spacer(Modifier.height(12.dp))
        Text("Booking confirmed!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (b != null) {
            Text(
                "${b.taskerName} will come ${b.day.lowercase()}, ${b.time.lowercase()}.",
                textAlign = TextAlign.Center,
                color = Muted,
            )
            Text("Estimated total: $${b.total} · ${b.payment}", textAlign = TextAlign.Center, color = Muted)
        }
        Spacer(Modifier.height(28.dp))
        Button(onClick = onBookings, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("View my bookings") }
        TextButton(onClick = onHome) { Text("Back to home") }
    }
}

// ---------- Bookings tab ----------

@Composable
fun BookingsTab(push: (Screen) -> Unit, onFind: () -> Unit) {
    var filter by rememberSaveable { mutableStateOf("Active") }
    var rating by remember { mutableStateOf<Booking?>(null) }
    val list = Repo.bookings.filter { b ->
        when (filter) {
            "Active" -> b.status == "Confirmed"
            "Completed" -> b.status == "Completed"
            else -> b.status == "Cancelled"
        }
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("My bookings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item { ChipGroup(listOf("Active", "Completed", "Cancelled"), filter) { filter = it } }
        if (list.isEmpty()) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    EmptyState(
                        "📋", "Nothing here yet",
                        if (filter == "Active") "Book a tasker and your job will show up here." else "No ${filter.lowercase()} bookings.",
                    )
                    if (filter == "Active") Button(onClick = onFind) { Text("Find a tasker") }
                }
            }
        }
        items(list, key = { it.id }) { b ->
            BookingCard(b, onOpen = { push(Screen.TaskerProfile(b.taskerId)) }, onRate = { rating = b })
        }
    }
    rating?.let { b -> RateDialog(b) { rating = null } }
}

@Composable
fun BookingCard(b: Booking, onOpen: () -> Unit, onRate: () -> Unit) {
    val cat = Repo.category(b.categoryId)
    val ctx = LocalContext.current
    val phone = Repo.tasker(b.taskerId)?.phone
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${cat.emoji} ${cat.name}", color = Green, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                StatusPill(b.status)
            }
            Text(
                b.taskerName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onOpen),
            )
            Text(b.description, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text("📅 ${b.day} · ${b.time}", color = Muted, style = MaterialTheme.typography.bodySmall)
            Text("📍 ${b.address}", color = Muted, style = MaterialTheme.typography.bodySmall)
            Text("💵 $${b.total} est. · ${b.payment}", color = Muted, style = MaterialTheme.typography.bodySmall)
            when (b.status) {
                "Confirmed" -> FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (phone != null) OutlinedButton(onClick = { openDial(ctx, phone) }) { Text("Call") }
                    OutlinedButton(onClick = { Repo.setStatus(b.id, "Cancelled") }) { Text("Cancel") }
                    Button(onClick = { Repo.setStatus(b.id, "Completed") }) { Text("Job done") }
                }
                "Completed" -> if (!b.rated) {
                    Button(onClick = onRate) { Text("Rate ${b.taskerName.substringBefore(' ')}") }
                } else {
                    Text("✅ You rated this job", color = Green, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun StatusPill(status: String, label: String = status) {
    val (fg, bg) = when (status) {
        "Confirmed" -> Green to Color(0xFFD7F2E3)
        "Completed" -> Color(0xFF1E40AF) to Color(0xFFDBEAFE)
        else -> Color(0xFF991B1B) to Color(0xFFFEE2E2)
    }
    Text(
        label,
        color = fg,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun RateDialog(b: Booking, onDismiss: () -> Unit) {
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate ${b.taskerName}") },
        text = {
            Column {
                Row {
                    (1..5).forEach { i ->
                        IconButton(onClick = { stars = i }) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = "$i stars",
                                tint = if (i <= stars) Amber else Color(0xFFD1D5DB),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Comment (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                Repo.rate(b.id, stars, comment.trim())
                onDismiss()
            }) { Text("Submit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Later") } },
    )
}

// ---------- Earn (become a tasker) ----------

@Composable
fun EarnTab(push: (Screen) -> Unit) {
    val ctx = LocalContext.current
    var name by rememberSaveable { mutableStateOf(Repo.userName) }
    var phone by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf(Seed.categories.first().id) }
    var area by rememberSaveable { mutableStateOf(Seed.areas.first()) }
    var rate by rememberSaveable { mutableStateOf("") }
    var bio by rememberSaveable { mutableStateOf("") }
    val mine = Repo.taskers.filter { it.isUser }
    val valid = name.isNotBlank() && phone.length >= 7 && (rate.toIntOrNull() ?: 0) > 0

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Earn with Hustle", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Turn your skills into income. Set your own rate, choose your area and get booked by customers near you.",
            color = Muted,
        )
        if (mine.isNotEmpty()) {
            SectionTitle("Your listings")
            mine.forEach { t -> TaskerCard(t) { push(Screen.TaskerProfile(t.id)) } }
            SectionTitle("Add another service")
        }
        Label("Full name")
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), singleLine = true)
        Label("Phone / WhatsApp")
        OutlinedTextField(
            value = phone,
            onValueChange = { v -> phone = v.filter { c -> c.isDigit() || c == '+' }.take(15) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("0770 123 456") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        )
        Label("Your service")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Seed.categories.forEach { c ->
                FilterChip(selected = cat == c.id, onClick = { cat = c.id }, label = { Text("${c.emoji} ${c.name}") })
            }
        }
        Label("Area you serve")
        ChipGroup(Seed.areas, area) { area = it }
        Label("Hourly rate (USD)")
        OutlinedTextField(
            value = rate,
            onValueChange = { v -> rate = v.filter { c -> c.isDigit() }.take(4) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            prefix = { Text("$") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Label("About you")
        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            placeholder = { Text("Your experience, tools, what you're best at…") },
        )
        Button(
            enabled = valid,
            onClick = {
                val t = Repo.addTasker(name.trim(), phone.trim(), cat, area, rate.toInt(), bio.trim())
                if (Repo.userName.isBlank()) Repo.updateUserName(name.trim())
                phone = ""
                rate = ""
                bio = ""
                Toast.makeText(ctx, "You're live! Customers can now book you.", Toast.LENGTH_LONG).show()
                push(Screen.TaskerProfile(t.id))
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("Create my tasker profile", fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(8.dp))
    }
}

// ---------- Account ----------

@Composable
fun AccountTab() {
    var name by remember { mutableStateOf(Repo.userName) }
    var confirmReset by remember { mutableStateOf(false) }
    val done = Repo.bookings.filter { it.status == "Completed" }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name.ifBlank { "Guest" }, 64.dp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(name.ifBlank { "Guest" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Monrovia, Liberia", color = Muted)
            }
        }
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                Repo.updateUserName(it)
            },
            label = { Text("Your name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatBox("${Repo.bookings.size}", "Bookings", Modifier.weight(1f))
            StatBox("${done.size}", "Completed", Modifier.weight(1f))
            StatBox("$${done.sumOf { it.total }}", "Spent", Modifier.weight(1f))
        }
        InfoCard("About Hustle") {
            Text(
                "Hustle connects you with trusted local taskers for home repairs, cleaning, moving and errands.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text("Version 1.0 · Built by Freedom Studio", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) { Text("Reset demo data") }
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset demo data?") },
            text = { Text("This clears your bookings and your tasker listings.") },
            confirmButton = {
                TextButton(onClick = {
                    Repo.reset()
                    confirmReset = false
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
        )
    }
}

// ---------- Shared components ----------

@Composable
fun BackBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Green,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
        ),
    )
}

@Composable
fun NotFound(pop: () -> Unit) {
    Scaffold(topBar = { BackBar("Not found", pop) }) { pad ->
        Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("This item is no longer available.", color = Muted)
        }
    }
}

@Composable
fun TaskerCard(t: Tasker, onClick: () -> Unit) {
    val cat = Repo.category(t.categoryId)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(t.name)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        t.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (t.verified) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Verified", tint = Green, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    "${cat.emoji} ${cat.name} · ${t.area}",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                RatingLine(t)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$${t.rate}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Green)
                Text("per hour", style = MaterialTheme.typography.labelSmall, color = Muted)
            }
        }
    }
}

@Composable
fun RatingLine(t: Tasker) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (t.jobs == 0) {
            Text("🆕 New tasker", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
        } else {
            Icon(Icons.Filled.Star, contentDescription = null, tint = Amber, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(2.dp))
            Text(String.format(Locale.US, "%.1f", t.rating), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text("  ·  ${t.jobs} jobs", style = MaterialTheme.typography.labelMedium, color = Muted)
        }
    }
}

private val avatarColors = listOf(
    Color(0xFF0B7A4B), Color(0xFF1E88E5), Color(0xFFEF6C00), Color(0xFF8E24AA),
    Color(0xFFD81B60), Color(0xFF00897B), Color(0xFF5D4037), Color(0xFF3949AB),
)

@Composable
fun Avatar(name: String, size: Dp = 52.dp) {
    val initials = name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    val color = avatarColors[(name.hashCode() and 0x7fffffff) % avatarColors.size]
    Box(Modifier.size(size).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        Text(initials.ifBlank { "?" }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.36f).sp)
    }
}

@Composable
fun StatBox(value: String, label: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Green, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelMedium, color = Muted)
        }
    }
}

@Composable
fun InfoCard(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
fun ChipGroup(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o ->
            FilterChip(selected = o == selected, onClick = { onSelect(o) }, label = { Text(o) })
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
}

@Composable
fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
}

@Composable
fun EmptyState(emoji: String, title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 48.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
    }
}

// ---------- Intents ----------

fun openDial(ctx: Context, phone: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(ctx, "No phone app found", Toast.LENGTH_SHORT).show()
    }
}

fun openWhatsApp(ctx: Context, phone: String) {
    val digits = phone.filter { it.isDigit() }
    val intl = if (digits.startsWith("0")) "231" + digits.drop(1) else digits
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$intl")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(ctx, "WhatsApp not available", Toast.LENGTH_SHORT).show()
    }
}
