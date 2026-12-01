package com.freedomstudio.hustle

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Calendar
import java.util.Locale

/**
 * On-device data store and auth. Everything is saved in SharedPreferences.
 * To make Hustle multi-device, replace these functions with calls to a backend (Supabase / Firebase).
 */
object Repo {
    private var prefs: SharedPreferences? = null
    private var appContext: Context? = null

    val users = mutableStateListOf<User>()
    val taskers = mutableStateListOf<Tasker>()
    val bookings = mutableStateListOf<Booking>()
    val tasks = mutableStateListOf<TaskPost>()
    val earnings = mutableStateListOf<Earning>()
    val conversations = mutableStateListOf<Conversation>()
    val messages = mutableStateListOf<Message>()
    /** key "convId|userId" -> last time that user opened the chat */
    val lastRead = mutableStateMapOf<String, Long>()
    /** chats where the other side is "typing" (demo replies) */
    val typing = mutableStateMapOf<String, Boolean>()

    var currentUserId by mutableStateOf<String?>(null)
        private set
    var currency by mutableStateOf("LRD")
        private set
    var lrdRate by mutableIntStateOf(185)
        private set
    var onboarded by mutableStateOf(false)
        private set
    var available by mutableStateOf(true)
        private set

    val currentUser: User? get() = users.find { it.id == currentUserId }
    val myId: String get() = currentUserId ?: ""

    // ---------------- Init / persistence ----------------

    fun init(ctx: Context) {
        if (prefs != null) return
        appContext = ctx.applicationContext
        val p = ctx.getSharedPreferences("hustle_v2", Context.MODE_PRIVATE)
        prefs = p
        currency = p.getString("currency", "LRD") ?: "LRD"
        lrdRate = p.getInt("lrd_rate", 185)
        onboarded = p.getBoolean("onboarded", false)
        available = p.getBoolean("available", true)
        currentUserId = p.getString("current_user", null)

        loadList(p, "users", users, ::userFrom) { }
        loadList(p, "taskers", taskers, ::taskerFrom) { taskers.addAll(Seed.taskers) }
        loadList(p, "bookings", bookings, ::bookingFrom) { }
        loadList(p, "tasks", tasks, ::taskFrom) { tasks.addAll(Seed.tasks) }
        loadList(p, "earnings", earnings, ::earningFrom) { }
        loadList(p, "conversations", conversations, ::convFrom) { }
        loadList(p, "messages", messages, ::messageFrom) { }
        try {
            val r = JSONObject(p.getString("last_read", "{}") ?: "{}")
            r.keys().forEach { k -> lastRead[k] = r.getLong(k) }
        } catch (_: Exception) {
        }
        if (currentUser == null) currentUserId = null
    }

    private fun <T> loadList(
        p: SharedPreferences, key: String, target: MutableList<T>, parse: (JSONObject) -> T, seed: () -> Unit,
    ) {
        val raw = p.getString(key, null)
        if (raw == null) {
            seed()
            return
        }
        try {
            val a = JSONArray(raw)
            for (i in 0 until a.length()) target.add(parse(a.getJSONObject(i)))
        } catch (e: Exception) {
            target.clear()
            seed()
        }
    }

    private fun save() {
        val e = prefs?.edit() ?: return
        e.putString("users", JSONArray().also { a -> users.forEach { a.put(it.toJson()) } }.toString())
        e.putString("taskers", JSONArray().also { a -> taskers.forEach { a.put(it.toJson()) } }.toString())
        e.putString("bookings", JSONArray().also { a -> bookings.forEach { a.put(it.toJson()) } }.toString())
        e.putString("tasks", JSONArray().also { a -> tasks.forEach { a.put(it.toJson()) } }.toString())
        e.putString("earnings", JSONArray().also { a -> earnings.forEach { a.put(it.toJson()) } }.toString())
        e.putString("conversations", JSONArray().also { a -> conversations.forEach { a.put(it.toJson()) } }.toString())
        e.putString("messages", JSONArray().also { a -> messages.forEach { a.put(it.toJson()) } }.toString())
        e.putString("last_read", JSONObject().also { o -> lastRead.forEach { (k, v) -> o.put(k, v) } }.toString())
        e.putString("currency", currency)
        e.putInt("lrd_rate", lrdRate)
        e.putBoolean("onboarded", onboarded)
        e.putBoolean("available", available)
        e.putString("current_user", currentUserId)
        e.apply()
    }

    private fun toast(msg: String) {
        appContext?.let { Toast.makeText(it, msg, Toast.LENGTH_LONG).show() }
    }

    // ---------------- Settings ----------------

    fun finishOnboarding() {
        onboarded = true
        save()
    }

    fun toggleCurrency() {
        currency = if (currency == "LRD") "USD" else "LRD"
        save()
    }

    fun updateRate(rate: Int) {
        if (rate in 50..1000) {
            lrdRate = rate
            save()
        }
    }

    fun toggleAvailable() {
        available = !available
        save()
    }

    /** Formats a USD amount in the user's chosen currency. */
    fun money(usd: Int): String =
        if (currency == "LRD") "L$" + String.format(Locale.US, "%,d", usd * lrdRate) else "$" + String.format(Locale.US, "%,d", usd)

    fun moneySymbol(): String = if (currency == "LRD") "L$" else "$"

    /** Converts an amount typed in the chosen currency to USD. */
    fun toUsd(amount: Int): Int = if (currency == "LRD") maxOf(1, Math.round(amount.toFloat() / lrdRate)) else amount

    /** Converts USD into the chosen currency, for pre-filling inputs. */
    fun fromUsd(usd: Int): Int = if (currency == "LRD") usd * lrdRate else usd

    // ---------------- Auth ----------------

    private fun normalizePhone(phone: String) = phone.filter { it.isDigit() }

    private fun hash(phone: String, pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest("$phone:$pin:hustle".toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /** Returns an error message, or null on success. */
    fun signUp(name: String, phone: String, pin: String, role: String): String? {
        val ph = normalizePhone(phone)
        if (name.isBlank()) return "Please enter your name"
        if (ph.length < 7) return "Please enter a valid phone number"
        if (pin.length != 4) return "PIN must be 4 digits"
        if (users.any { it.phone == ph }) return "This phone number already has an account. Log in instead."
        val u = User(
            id = "u${System.currentTimeMillis()}", name = name.trim(), phone = ph,
            pinHash = hash(ph, pin), role = role, createdAt = System.currentTimeMillis(),
        )
        users.add(u)
        currentUserId = u.id
        save()
        return null
    }

    fun login(phone: String, pin: String): String? {
        val ph = normalizePhone(phone)
        val u = users.find { it.phone == ph } ?: return "No account found for this number. Sign up first."
        if (u.pinHash != hash(ph, pin)) return "Wrong PIN. Try again."
        currentUserId = u.id
        save()
        return null
    }

    fun logout() {
        currentUserId = null
        save()
    }

    private fun updateUser(transform: (User) -> User) {
        val i = users.indexOfFirst { it.id == currentUserId }
        if (i >= 0) {
            users[i] = transform(users[i])
            save()
        }
    }

    fun switchRole(role: String) = updateUser { it.copy(role = role) }

    fun updateName(name: String) {
        if (name.isBlank()) return
        updateUser { it.copy(name = name.trim()) }
        val tid = currentUser?.taskerId ?: return
        val ti = taskers.indexOfFirst { it.id == tid }
        if (ti >= 0) taskers[ti] = taskers[ti].copy(name = name.trim())
        save()
    }

    fun setProfilePhoto(path: String?) {
        updateUser { it.copy(photo = path) }
        val tid = currentUser?.taskerId ?: return
        val ti = taskers.indexOfFirst { it.id == tid }
        if (ti >= 0) taskers[ti] = taskers[ti].copy(photo = path)
        save()
    }

    fun myTasker(): Tasker? = currentUser?.taskerId?.let { tid -> taskers.find { it.id == tid } }

    fun saveTaskerProfile(categoryId: String, area: String, rateUsd: Int, bio: String) {
        val u = currentUser ?: return
        val existing = myTasker()
        if (existing != null) {
            val i = taskers.indexOfFirst { it.id == existing.id }
            taskers[i] = existing.copy(categoryId = categoryId, area = area, rate = rateUsd, bio = bio.ifBlank { existing.bio })
        } else {
            val t = Tasker(
                id = "tk${System.currentTimeMillis()}", name = u.name, categoryId = categoryId, area = area,
                rate = rateUsd, rating = 0.0, jobs = 0,
                bio = bio.ifBlank { "New on LIBhustle and ready to work." },
                phone = u.phone, verified = false, userId = u.id, photo = u.photo,
            )
            taskers.add(0, t)
            updateUser { it.copy(taskerId = t.id) }
        }
        save()
    }

    // ---------------- Lookups ----------------

    fun category(id: String): Category = Seed.categories.find { it.id == id } ?: Seed.categories.first()
    fun tasker(id: String): Tasker? = taskers.find { it.id == id }
    fun booking(id: String): Booking? = bookings.find { it.id == id }
    fun task(id: String): TaskPost? = tasks.find { it.id == id }

    // ---------------- Bookings (client books a tasker) ----------------

    fun myBookings(): List<Booking> = bookings.filter { it.clientId == myId }
    fun bookingsForMe(): List<Booking> {
        val tid = currentUser?.taskerId ?: return emptyList()
        return bookings.filter { it.taskerId == tid }
    }

    fun addBooking(t: Tasker, description: String, day: String, time: String, hours: Int, address: String, payment: String): Booking {
        val now = System.currentTimeMillis()
        val u = currentUser
        val b = Booking(
            id = "b$now", clientId = myId, clientName = u?.name ?: "Customer", taskerId = t.id, taskerName = t.name,
            categoryId = t.categoryId, description = description, day = day, time = time, hours = hours,
            address = address, payment = payment, total = t.rate * hours, status = "Confirmed", createdAt = now,
        )
        bookings.add(0, b)
        save()
        return b
    }

    fun setBookingStatus(bookingId: String, status: String) {
        val i = bookings.indexOfFirst { it.id == bookingId }
        if (i < 0) return
        val b = bookings[i]
        bookings[i] = b.copy(status = status)
        // If the tasker is a Hustle user, completing the booking pays them.
        if (status == "Completed") {
            val t = tasker(b.taskerId)
            if (t?.userId != null) {
                earnings.add(0, Earning("e${System.currentTimeMillis()}", t.userId, "Booking: ${b.description.take(40)}", b.total, System.currentTimeMillis()))
            }
        }
        save()
    }

    fun rateBooking(bookingId: String, stars: Int, comment: String) {
        val bi = bookings.indexOfFirst { it.id == bookingId }
        if (bi < 0) return
        val b = bookings[bi]
        bookings[bi] = b.copy(rated = true)
        addReview(b.taskerId, stars, comment)
        save()
    }

    private fun addReview(taskerId: String, stars: Int, comment: String) {
        val ti = taskers.indexOfFirst { it.id == taskerId }
        if (ti < 0) return
        val t = taskers[ti]
        val jobs = t.jobs + 1
        val rating = (t.rating * t.jobs + stars) / jobs
        val review = Review(currentUser?.name ?: "Customer", stars, comment.ifBlank { "Great job!" })
        taskers[ti] = t.copy(jobs = jobs, rating = rating, reviews = listOf(review) + t.reviews)
    }

    // ---------------- Task board ----------------

    fun isMine(t: TaskPost) = t.ownerId == myId
    fun myOffer(t: TaskPost): Offer? = t.offers.firstOrNull { it.userId == myId }

    fun openJobsForTaskers(): List<TaskPost> =
        tasks.filter { it.status == "Open" && it.ownerId != myId }
            .sortedWith(compareByDescending<TaskPost> { it.urgent }.thenByDescending { it.createdAt })

    fun myPostedTasks(): List<TaskPost> = tasks.filter { it.ownerId == myId }

    fun postTask(
        title: String, categoryId: String, description: String, budgetUsd: Int, area: String,
        day: String, phone: String, urgent: Boolean, photos: List<String>,
    ): TaskPost {
        val now = System.currentTimeMillis()
        val u = currentUser
        // Demo: two taskers in this category send offers straight away. A backend would deliver real offers.
        val demoOffers = taskers.filter { it.categoryId == categoryId && it.userId == null }.take(2).mapIndexed { i, t ->
            val price = if (i == 0) budgetUsd else maxOf(1, (budgetUsd * 0.9).toInt())
            Offer("seed_${t.id}", t.name, t.phone, price,
                if (i == 0) "I can do this ${day.lowercase()}. I've done many jobs like this." else "Available, and I'll give you a good price.")
        }
        val t = TaskPost(
            id = "t$now", ownerId = myId, title = title, categoryId = categoryId, description = description,
            budget = budgetUsd, area = area, day = day, postedBy = u?.name ?: "You", phone = phone,
            status = "Open", urgent = urgent, offers = demoOffers, photos = photos, createdAt = now,
        )
        tasks.add(0, t)
        save()
        return t
    }

    fun makeOffer(taskId: String, priceUsd: Int, message: String) {
        val i = tasks.indexOfFirst { it.id == taskId }
        if (i < 0) return
        val u = currentUser ?: return
        val t = tasks[i]
        val offer = Offer(u.id, u.name, u.phone, priceUsd, message.ifBlank { "I can do this job." })
        tasks[i] = t.copy(offers = t.offers.filter { it.userId != u.id } + offer)
        save()
        // Demo: posters of sample tasks accept your offer after a few seconds, so you can try the full earning flow.
        if (t.ownerId == "seed") {
            val uid = u.id
            val uname = u.name
            Handler(Looper.getMainLooper()).postDelayed({
                val j = tasks.indexOfFirst { it.id == taskId }
                if (j >= 0 && tasks[j].status == "Open" && tasks[j].offers.any { it.userId == uid }) {
                    val price = tasks[j].offers.first { it.userId == uid }.price
                    tasks[j] = tasks[j].copy(status = "Assigned", assignedUserId = uid, assignedName = uname, budget = price)
                    save()
                    toast("🎉 ${tasks[j].postedBy} accepted your offer for \"${tasks[j].title}\"!")
                }
            }, 6000)
        }
    }

    fun acceptOffer(taskId: String, offerUserId: String) {
        val i = tasks.indexOfFirst { it.id == taskId }
        if (i < 0) return
        val t = tasks[i]
        val o = t.offers.find { it.userId == offerUserId } ?: return
        tasks[i] = t.copy(status = "Assigned", assignedUserId = o.userId, assignedName = o.name, budget = o.price)
        save()
    }

    /** Poster or assigned tasker marks the job finished. The assigned Hustle user gets paid. */
    fun completeTask(taskId: String) {
        val i = tasks.indexOfFirst { it.id == taskId }
        if (i < 0) return
        val t = tasks[i]
        tasks[i] = t.copy(status = "Done")
        val worker = t.assignedUserId
        if (worker != null && users.any { it.id == worker } && earnings.none { it.id == "e_$taskId" }) {
            earnings.add(0, Earning("e_$taskId", worker, t.title, t.budget, System.currentTimeMillis()))
        }
        save()
    }

    fun deleteTask(taskId: String) {
        tasks.removeAll { it.id == taskId }
        save()
    }

    // ---------------- Tasker stats ----------------

    fun myOffersOpen(): List<TaskPost> = tasks.filter { t -> t.status == "Open" && t.offers.any { it.userId == myId } }
    fun myWonJobs(): List<TaskPost> = tasks.filter { it.status == "Assigned" && it.assignedUserId == myId }
    fun myDoneJobs(): List<TaskPost> = tasks.filter { it.status == "Done" && it.assignedUserId == myId }
    fun myEarnings(): List<Earning> = earnings.filter { it.userId == myId }
    fun totalEarned(): Int = myEarnings().sumOf { it.amount }

    fun hustleScore(): Int {
        val done = myEarnings().size
        val offers = tasks.count { t -> t.offers.any { it.userId == myId } }
        val rating = myTasker()?.let { if (it.jobs > 0) ((it.rating - 3.0) * 10).toInt() else 0 } ?: 0
        val profile = if (myTasker() != null) 10 else 0
        val photo = if (currentUser?.photo != null) 5 else 0
        return (30 + done * 8 + offers * 2 + rating + profile + photo).coerceIn(0, 100)
    }

    fun level(score: Int): String = when {
        score >= 90 -> "Legend"
        score >= 70 -> "Pro"
        score >= 50 -> "Rising Star"
        else -> "Rookie"
    }

    /** Earnings for each of the last 7 days, oldest first. */
    fun weeklyEarnings(): List<Pair<String, Int>> {
        val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val cal = Calendar.getInstance()
        val mine = myEarnings()
        return (6 downTo 0).map { back ->
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, -back)
            val y = c.get(Calendar.YEAR)
            val d = c.get(Calendar.DAY_OF_YEAR)
            val sum = mine.filter {
                cal.timeInMillis = it.at
                cal.get(Calendar.YEAR) == y && cal.get(Calendar.DAY_OF_YEAR) == d
            }.sumOf { it.amount }
            days[c.get(Calendar.DAY_OF_WEEK) - 1] to sum
        }
    }

    fun resetDemo() {
        taskers.removeAll { it.userId == null }
        taskers.addAll(Seed.taskers)
        tasks.clear()
        tasks.addAll(Seed.tasks)
        bookings.clear()
        earnings.clear()
        conversations.clear()
        messages.clear()
        lastRead.clear()
        save()
    }

    // ---------------- Chat ----------------

    /** Finds or creates a chat with another person. Returns the conversation id. */
    fun openChat(otherId: String, otherName: String, otherPhone: String, title: String): String {
        val me = currentUser ?: return ""
        val existing = conversations.find {
            ((it.userA == me.id && it.userB == otherId) || (it.userB == me.id && it.userA == otherId)) && it.title == title
        }
        if (existing != null) return existing.id
        val c = Conversation(
            id = "c${System.currentTimeMillis()}", title = title,
            userA = me.id, nameA = me.name, phoneA = me.phone,
            userB = otherId, nameB = otherName, phoneB = otherPhone,
            updatedAt = System.currentTimeMillis(),
        )
        conversations.add(0, c)
        save()
        return c.id
    }

    fun conversation(id: String): Conversation? = conversations.find { it.id == id }
    fun myConversations(): List<Conversation> =
        conversations.filter { it.userA == myId || it.userB == myId }.sortedByDescending { it.updatedAt }

    fun otherName(c: Conversation) = if (c.userA == myId) c.nameB else c.nameA
    fun otherPhone(c: Conversation) = if (c.userA == myId) c.phoneB else c.phoneA
    fun otherId(c: Conversation) = if (c.userA == myId) c.userB else c.userA
    fun otherPhoto(c: Conversation): String? {
        val oid = otherId(c)
        return users.find { it.id == oid }?.photo ?: taskers.find { "seed_${it.id}" == oid || it.userId == oid }?.photo
    }

    fun messagesFor(convId: String): List<Message> = messages.filter { it.convId == convId }.sortedBy { it.at }
    fun lastMessage(convId: String): Message? = messages.filter { it.convId == convId }.maxByOrNull { it.at }

    fun unread(convId: String): Int {
        val since = lastRead["$convId|$myId"] ?: 0L
        return messages.count { it.convId == convId && it.fromId != myId && it.at > since }
    }

    fun totalUnread(): Int = myConversations().sumOf { unread(it.id) }

    fun markRead(convId: String) {
        if (myId.isBlank()) return
        lastRead["$convId|$myId"] = System.currentTimeMillis()
        save()
    }

    private val demoReplies = listOf(
        "Hello! Yes, I'm available 👍🏾",
        "No problem. Send me the exact location please.",
        "Okay, that price is fine with me.",
        "I can come today. What time is good for you?",
        "Thank you! I'll call you when I'm on the way.",
        "I'm on my way now 🛵",
        "All done! Let me know if you need anything else 🙏🏾",
    )

    fun sendMessage(convId: String, text: String, photo: String? = null) {
        val c = conversation(convId) ?: return
        if (text.isBlank() && photo == null) return
        val now = System.currentTimeMillis()
        messages.add(Message("m${now}_${messages.size}", convId, myId, text.trim(), photo, now))
        val i = conversations.indexOfFirst { it.id == convId }
        if (i >= 0) conversations[i] = c.copy(updatedAt = now)
        lastRead["$convId|$myId"] = now
        save()
        // Demo: people who don't have an account on this phone answer automatically.
        val other = otherId(c)
        if (users.none { it.id == other }) {
            val count = messages.count { it.convId == convId && it.fromId == other }
            val reply = demoReplies[count % demoReplies.size]
            val main = Handler(Looper.getMainLooper())
            main.postDelayed({ typing[convId] = true }, 900)
            main.postDelayed({
                typing[convId] = false
                val t = System.currentTimeMillis()
                messages.add(Message("m${t}_${messages.size}", convId, other, reply, null, t))
                val j = conversations.indexOfFirst { it.id == convId }
                if (j >= 0) conversations[j] = conversations[j].copy(updatedAt = t)
                save()
            }, 2600)
        }
    }

    // ---------------- JSON ----------------

    private fun Conversation.toJson() = JSONObject()
        .put("id", id).put("title", title).put("ua", userA).put("na", nameA).put("pa", phoneA)
        .put("ub", userB).put("nb", nameB).put("pb", phoneB).put("at", updatedAt)

    private fun convFrom(o: JSONObject) = Conversation(
        o.getString("id"), o.getString("title"), o.getString("ua"), o.getString("na"), o.getString("pa"),
        o.getString("ub"), o.getString("nb"), o.getString("pb"), o.getLong("at"),
    )

    private fun Message.toJson() = JSONObject()
        .put("id", id).put("c", convId).put("f", fromId).put("t", text).put("p", photo ?: "").put("at", at)

    private fun messageFrom(o: JSONObject) = Message(
        o.getString("id"), o.getString("c"), o.getString("f"), o.getString("t"), o.optStr("p"), o.getLong("at"),
    )

    private fun strings(list: List<String>) = JSONArray().also { a -> list.forEach { a.put(it) } }
    private fun stringsFrom(a: JSONArray?): List<String> = if (a == null) emptyList() else (0 until a.length()).map { a.getString(it) }
    private fun JSONObject.optStr(key: String): String? = if (has(key) && !isNull(key)) getString(key).ifBlank { null } else null

    private fun User.toJson() = JSONObject()
        .put("id", id).put("name", name).put("phone", phone).put("pin", pinHash).put("role", role)
        .put("taskerId", taskerId ?: "").put("photo", photo ?: "").put("createdAt", createdAt)

    private fun userFrom(o: JSONObject) = User(
        o.getString("id"), o.getString("name"), o.getString("phone"), o.getString("pin"), o.getString("role"),
        o.optStr("taskerId"), o.optStr("photo"), o.optLong("createdAt", 0L),
    )

    private fun Tasker.toJson(): JSONObject {
        val ra = JSONArray()
        reviews.forEach { ra.put(JSONObject().put("a", it.author).put("r", it.rating).put("t", it.text)) }
        return JSONObject()
            .put("id", id).put("name", name).put("cat", categoryId).put("area", area).put("rate", rate)
            .put("rating", rating).put("jobs", jobs).put("bio", bio).put("phone", phone).put("verified", verified)
            .put("userId", userId ?: "").put("photo", photo ?: "").put("reviews", ra)
    }

    private fun taskerFrom(o: JSONObject): Tasker {
        val ra = o.optJSONArray("reviews") ?: JSONArray()
        val reviews = (0 until ra.length()).map {
            val r = ra.getJSONObject(it)
            Review(r.getString("a"), r.getInt("r"), r.getString("t"))
        }
        return Tasker(
            o.getString("id"), o.getString("name"), o.getString("cat"), o.getString("area"), o.getInt("rate"),
            o.getDouble("rating"), o.getInt("jobs"), o.getString("bio"), o.getString("phone"), reviews,
            o.optBoolean("verified", true), o.optStr("userId"), o.optStr("photo"),
        )
    }

    private fun Booking.toJson() = JSONObject()
        .put("id", id).put("clientId", clientId).put("clientName", clientName).put("taskerId", taskerId)
        .put("taskerName", taskerName).put("cat", categoryId).put("desc", description).put("day", day)
        .put("time", time).put("hours", hours).put("address", address).put("payment", payment)
        .put("total", total).put("status", status).put("createdAt", createdAt).put("rated", rated)

    private fun bookingFrom(o: JSONObject) = Booking(
        o.getString("id"), o.getString("clientId"), o.getString("clientName"), o.getString("taskerId"),
        o.getString("taskerName"), o.getString("cat"), o.getString("desc"), o.getString("day"), o.getString("time"),
        o.getInt("hours"), o.getString("address"), o.getString("payment"), o.getInt("total"), o.getString("status"),
        o.getLong("createdAt"), o.optBoolean("rated", false),
    )

    private fun TaskPost.toJson(): JSONObject {
        val oa = JSONArray()
        offers.forEach {
            oa.put(JSONObject().put("u", it.userId).put("n", it.name).put("p", it.phone).put("price", it.price).put("m", it.message))
        }
        return JSONObject()
            .put("id", id).put("owner", ownerId).put("title", title).put("cat", categoryId).put("desc", description)
            .put("budget", budget).put("area", area).put("day", day).put("by", postedBy).put("phone", phone)
            .put("status", status).put("urgent", urgent).put("offers", oa).put("assignedUser", assignedUserId ?: "")
            .put("assignedName", assignedName ?: "").put("photos", strings(photos)).put("createdAt", createdAt)
    }

    private fun taskFrom(o: JSONObject): TaskPost {
        val oa = o.optJSONArray("offers") ?: JSONArray()
        val offers = (0 until oa.length()).map {
            val x = oa.getJSONObject(it)
            Offer(x.getString("u"), x.getString("n"), x.getString("p"), x.getInt("price"), x.getString("m"))
        }
        return TaskPost(
            id = o.getString("id"), ownerId = o.getString("owner"), title = o.getString("title"),
            categoryId = o.getString("cat"), description = o.getString("desc"), budget = o.getInt("budget"),
            area = o.getString("area"), day = o.getString("day"), postedBy = o.getString("by"),
            phone = o.getString("phone"), status = o.getString("status"), urgent = o.optBoolean("urgent", false),
            offers = offers, assignedUserId = o.optStr("assignedUser"), assignedName = o.optStr("assignedName"),
            photos = stringsFrom(o.optJSONArray("photos")), createdAt = o.optLong("createdAt", 0L),
        )
    }

    private fun Earning.toJson() = JSONObject().put("id", id).put("u", userId).put("t", title).put("a", amount).put("at", at)
    private fun earningFrom(o: JSONObject) = Earning(o.getString("id"), o.getString("u"), o.getString("t"), o.getInt("a"), o.getLong("at"))
}
