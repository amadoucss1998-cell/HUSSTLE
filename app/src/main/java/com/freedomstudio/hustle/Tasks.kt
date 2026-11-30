@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.freedomstudio.hustle

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// ---------- Task board tab ----------

@Composable
fun TasksTab(push: (Screen) -> Unit) {
    var view by rememberSaveable { mutableStateOf("Open tasks") }
    var catFilter by rememberSaveable { mutableStateOf("all") }
    val list = when (view) {
        "My posts" -> Repo.tasks.filter { it.mine }
        else -> Repo.tasks.filter { !it.mine && it.status == "Open" && (catFilter == "all" || it.categoryId == catFilter) }
    }
    Scaffold(
        containerColor = Bg,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { push(Screen.PostTask) },
                containerColor = Green,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Post a task") },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Text("Task board", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Post a job and get offers, or pick up jobs near you and earn.", color = Muted)
                }
            }
            item { ChipGroup(listOf("Open tasks", "My posts"), view) { view = it } }
            if (view == "Open tasks") {
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = catFilter == "all", onClick = { catFilter = "all" }, label = { Text("All") })
                        Seed.categories.forEach { c ->
                            FilterChip(selected = catFilter == c.id, onClick = { catFilter = c.id }, label = { Text("${c.emoji} ${c.name}") })
                        }
                    }
                }
            }
            if (list.isEmpty()) {
                item {
                    EmptyState(
                        "📝",
                        if (view == "My posts") "You haven't posted a task" else "No open tasks here",
                        if (view == "My posts") "Tap \"Post a task\" to get offers from taskers." else "Check back soon or try another category.",
                    )
                }
            }
            items(list, key = { it.id }) { t -> TaskCard(t) { push(Screen.TaskDetail(t.id)) } }
        }
    }
}

@Composable
fun TaskCard(t: TaskPost, onClick: () -> Unit) {
    val cat = Repo.category(t.categoryId)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${cat.emoji} ${cat.name}", color = Green, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                if (t.mine) TaskStatusPill(t.status) else Text("$${t.budget}", color = Green, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            }
            Text(t.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(t.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = Muted)
            Text("📍 ${t.area}  ·  📅 ${t.day}  ·  💬 ${t.offers.size} offer(s)", style = MaterialTheme.typography.bodySmall, color = Muted)
            val myOffer = t.offers.firstOrNull { it.mine }
            if (!t.mine && myOffer != null) {
                Text("✅ You offered $${myOffer.price}", color = Green, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun TaskStatusPill(status: String) {
    StatusPill(
        when (status) {
            "Open" -> "Confirmed"
            "Assigned" -> "Completed"
            else -> "Cancelled"
        },
        label = status,
    )
}

// ---------- Post a task ----------

@Composable
fun PostTaskScreen(pop: () -> Unit, onPosted: (String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf(Seed.categories.first().id) }
    var desc by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }
    var area by rememberSaveable { mutableStateOf(Seed.areas.first()) }
    var day by rememberSaveable { mutableStateOf("Today") }
    var phone by rememberSaveable { mutableStateOf("") }
    val valid = title.isNotBlank() && desc.isNotBlank() && (budget.toIntOrNull() ?: 0) > 0 && phone.length >= 7

    Scaffold(
        containerColor = Bg,
        topBar = { BackBar("Post a task", pop) },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Button(
                    enabled = valid,
                    onClick = {
                        val t = Repo.postTask(title.trim(), cat, desc.trim(), budget.toInt(), area, day, phone.trim())
                        onPosted(t.id)
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
                ) { Text(if (valid) "Post task · $$budget budget" else "Fill in all the details", fontWeight = FontWeight.Bold) }
            }
        },
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Label("What do you need done?")
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(60) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("e.g. Fix my kitchen sink") },
            )
            Label("Category")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Seed.categories.forEach { c ->
                    FilterChip(selected = cat == c.id, onClick = { cat = c.id }, label = { Text("${c.emoji} ${c.name}") })
                }
            }
            Label("Details")
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                placeholder = { Text("Describe the job so taskers can give a good offer") },
            )
            Label("Your budget (USD)")
            OutlinedTextField(
                value = budget,
                onValueChange = { v -> budget = v.filter { c -> c.isDigit() }.take(5) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                prefix = { Text("$") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Label("Area")
            ChipGroup(Seed.areas, area) { area = it }
            Label("When?")
            ChipGroup(listOf("Today", "Tomorrow", "This weekend", "Next week", "Flexible"), day) { day = it }
            Label("Your phone / WhatsApp")
            OutlinedTextField(
                value = phone,
                onValueChange = { v -> phone = v.filter { c -> c.isDigit() || c == '+' }.take(15) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("0770 123 456") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ---------- Task detail ----------

@Composable
fun TaskDetailScreen(taskId: String, pop: () -> Unit) {
    val t = Repo.task(taskId)
    if (t == null) {
        NotFound(pop)
        return
    }
    val ctx = LocalContext.current
    val cat = Repo.category(t.categoryId)
    var offering by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val myOffer = t.offers.firstOrNull { it.mine }

    Scaffold(
        containerColor = Bg,
        topBar = { BackBar(t.title, pop) },
        bottomBar = {
            if (!t.mine && t.status == "Open") {
                Surface(shadowElevation = 8.dp, color = Color.White) {
                    Button(
                        onClick = { offering = true },
                        modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
                    ) { Text(if (myOffer == null) "Make an offer" else "Update my offer ($${myOffer.price})", fontWeight = FontWeight.Bold) }
                }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${cat.emoji} ${cat.name}", color = Green, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            TaskStatusPill(t.status)
                        }
                        Text(t.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(t.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("💵 Budget: $${t.budget}", fontWeight = FontWeight.SemiBold)
                        Text("📍 ${t.area}   📅 ${t.day}", color = Muted)
                        Text("👤 Posted by ${t.postedBy}", color = Muted)
                        if (t.assignedTo != null) Text("🤝 Assigned to ${t.assignedTo}", color = Green, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (t.mine) {
                if (t.status == "Assigned") {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val chosen = t.offers.firstOrNull { it.name == t.assignedTo }
                            if (chosen != null) OutlinedButton(onClick = { openWhatsApp(ctx, chosen.phone) }) { Text("💬 WhatsApp") }
                            Button(onClick = { Repo.setTaskStatus(t.id, "Done") }) { Text("Mark as done") }
                        }
                    }
                }
                item { SectionTitle("Offers (${t.offers.size})") }
                if (t.offers.isEmpty()) {
                    item { Text("No offers yet. Taskers nearby will see your task.", color = Muted) }
                }
                items(t.offers.size) { i ->
                    val o = t.offers[i]
                    OfferCard(
                        o,
                        accepted = t.assignedTo == o.name,
                        canAccept = t.status == "Open",
                        onAccept = {
                            Repo.acceptOffer(t.id, i)
                            Toast.makeText(ctx, "${o.name} is assigned. Contact them to agree the details.", Toast.LENGTH_LONG).show()
                        },
                        onCall = { openDial(ctx, o.phone) },
                    )
                }
                item {
                    TextButton(onClick = { confirmDelete = true }) { Text("Delete this task", color = Color(0xFFB91C1C)) }
                }
            } else {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { openDial(ctx, t.phone) }) { Text("📞 Call poster") }
                        OutlinedButton(onClick = { openWhatsApp(ctx, t.phone) }) { Text("💬 WhatsApp") }
                    }
                }
                item { SectionTitle("Offers so far (${t.offers.size})") }
                items(t.offers.size) { i ->
                    val o = t.offers[i]
                    OfferCard(o, accepted = t.assignedTo == o.name, canAccept = false, onAccept = {}, onCall = null)
                }
            }
        }
    }

    if (offering) {
        OfferDialog(t, myOffer, onDismiss = { offering = false }) {
            Toast.makeText(ctx, "Offer sent! The poster will contact you if they accept.", Toast.LENGTH_LONG).show()
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete task?") },
            text = { Text("This removes \"${t.title}\" and its offers.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    Repo.deleteTask(t.id)
                    pop()
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun OfferCard(o: Offer, accepted: Boolean, canAccept: Boolean, onAccept: () -> Unit, onCall: (() -> Unit)?) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (accepted) MaterialTheme.colorScheme.primaryContainer else Color.White),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(o.name, 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (o.mine) "${o.name} (you)" else o.name, fontWeight = FontWeight.Bold)
                Text(o.message, style = MaterialTheme.typography.bodySmall, color = Muted)
                if (accepted) Text("✅ Accepted", color = Green, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (canAccept) TextButton(onClick = onAccept) { Text("Accept") }
                    if (onCall != null) TextButton(onClick = onCall) { Text("Call") }
                }
            }
            Text("$${o.price}", color = Green, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun OfferDialog(t: TaskPost, existing: Offer?, onDismiss: () -> Unit, onSent: () -> Unit) {
    var price by remember { mutableStateOf((existing?.price ?: t.budget).toString()) }
    var message by remember { mutableStateOf(existing?.message ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    val valid = (price.toIntOrNull() ?: 0) > 0 && phone.length >= 7
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Offer to do this task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (Repo.userName.isBlank()) {
                    Text("Tip: add your name in the Account tab so posters know who you are.", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                OutlinedTextField(
                    value = price,
                    onValueChange = { v -> price = v.filter { c -> c.isDigit() }.take(5) },
                    label = { Text("Your price") },
                    prefix = { Text("$") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { v -> phone = v.filter { c -> c.isDigit() || c == '+' }.take(15) },
                    label = { Text("Your phone / WhatsApp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                Repo.makeOffer(t.id, price.toInt(), message.trim(), phone.trim())
                onDismiss()
                onSent()
            }) { Text("Send offer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun TaskPostedScreen(taskId: String, onView: () -> Unit, onBoard: () -> Unit) {
    val t = Repo.task(taskId)
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📣", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(12.dp))
            Text("Task posted!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                if (t != null && t.offers.isNotEmpty()) "You already have ${t.offers.size} offer(s). Review them and accept the best one."
                else "Taskers near you can now see your task and send offers.",
                color = Muted,
            )
            Spacer(Modifier.height(28.dp))
            Button(onClick = onView, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("See offers") }
            TextButton(onClick = onBoard) { Text("Back to task board") }
        }
    }
}
