package com.freedomstudio.hustle

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

/** Local, on-device data store. Swap for a backend (e.g. Firebase/Supabase) later. */
object Repo {
    private var prefs: SharedPreferences? = null

    val taskers = mutableStateListOf<Tasker>()
    val bookings = mutableStateListOf<Booking>()
    val tasks = mutableStateListOf<TaskPost>()

    var userName by mutableStateOf("")
        private set

    fun init(ctx: Context) {
        if (prefs != null) return
        val p = ctx.getSharedPreferences("hustle", Context.MODE_PRIVATE)
        prefs = p
        userName = p.getString("user_name", "") ?: ""

        val tj = p.getString("taskers", null)
        if (tj == null) {
            taskers.addAll(Seed.taskers)
        } else {
            try {
                val a = JSONArray(tj)
                for (i in 0 until a.length()) taskers.add(taskerFrom(a.getJSONObject(i)))
            } catch (e: Exception) {
                taskers.clear()
                taskers.addAll(Seed.taskers)
            }
        }

        val bj = p.getString("bookings", null)
        if (bj != null) {
            try {
                val a = JSONArray(bj)
                for (i in 0 until a.length()) bookings.add(bookingFrom(a.getJSONObject(i)))
            } catch (e: Exception) {
                bookings.clear()
            }
        }

        val tkj = p.getString("tasks", null)
        if (tkj == null) {
            tasks.addAll(SeedTasks.tasks)
        } else {
            try {
                val a = JSONArray(tkj)
                for (i in 0 until a.length()) tasks.add(taskFrom(a.getJSONObject(i)))
            } catch (e: Exception) {
                tasks.clear()
                tasks.addAll(SeedTasks.tasks)
            }
        }
    }

    fun category(id: String): Category = Seed.categories.find { it.id == id } ?: Seed.categories.first()
    fun tasker(id: String): Tasker? = taskers.find { it.id == id }
    fun booking(id: String): Booking? = bookings.find { it.id == id }

    fun updateUserName(name: String) {
        userName = name
        prefs?.edit()?.putString("user_name", name)?.apply()
    }

    fun addBooking(
        t: Tasker, description: String, day: String, time: String, hours: Int,
        address: String, payment: String,
    ): Booking {
        val now = System.currentTimeMillis()
        val b = Booking(
            id = "b$now", taskerId = t.id, taskerName = t.name, categoryId = t.categoryId,
            description = description, day = day, time = time, hours = hours, address = address,
            payment = payment, total = t.rate * hours, status = "Confirmed", createdAt = now,
        )
        bookings.add(0, b)
        save()
        return b
    }

    fun setStatus(bookingId: String, status: String) {
        val i = bookings.indexOfFirst { it.id == bookingId }
        if (i >= 0) {
            bookings[i] = bookings[i].copy(status = status)
            save()
        }
    }

    fun rate(bookingId: String, stars: Int, comment: String) {
        val bi = bookings.indexOfFirst { it.id == bookingId }
        if (bi < 0) return
        val b = bookings[bi]
        bookings[bi] = b.copy(rated = true)
        val ti = taskers.indexOfFirst { it.id == b.taskerId }
        if (ti >= 0) {
            val t = taskers[ti]
            val jobs = t.jobs + 1
            val rating = (t.rating * t.jobs + stars) / jobs
            val review = Review(userName.ifBlank { "Customer" }, stars, comment.ifBlank { "Great job!" })
            taskers[ti] = t.copy(jobs = jobs, rating = rating, reviews = listOf(review) + t.reviews)
        }
        save()
    }

    fun addTasker(name: String, phone: String, categoryId: String, area: String, rate: Int, bio: String): Tasker {
        val t = Tasker(
            id = "u${System.currentTimeMillis()}", name = name, categoryId = categoryId, area = area,
            rate = rate, rating = 0.0, jobs = 0,
            bio = bio.ifBlank { "New tasker on Hustle, ready to help." },
            phone = phone, verified = false, isUser = true,
        )
        taskers.add(0, t)
        save()
        return t
    }

    fun reset() {
        taskers.clear()
        taskers.addAll(Seed.taskers)
        bookings.clear()
        tasks.clear()
        tasks.addAll(SeedTasks.tasks)
        save()
    }

    // ----- Task board -----

    fun task(id: String): TaskPost? = tasks.find { it.id == id }

    fun postTask(title: String, categoryId: String, description: String, budget: Int, area: String, day: String, phone: String): TaskPost {
        val now = System.currentTimeMillis()
        // Demo: taskers in this category respond with offers straight away. Replace with real offers from a backend.
        val demoOffers = taskers.filter { it.categoryId == categoryId && !it.isUser }.take(2).mapIndexed { i, t ->
            val price = if (i == 0) budget else (budget * 0.9).toInt().coerceAtLeast(1)
            Offer(t.name, t.phone, price, if (i == 0) "I can do this ${day.lowercase()}. I have done many jobs like this." else "Available, and I can give you a good price.")
        }
        val t = TaskPost(
            id = "t$now", title = title, categoryId = categoryId, description = description, budget = budget,
            area = area, day = day, postedBy = userName.ifBlank { "You" }, phone = phone, status = "Open",
            offers = demoOffers, createdAt = now, mine = true,
        )
        tasks.add(0, t)
        save()
        return t
    }

    fun makeOffer(taskId: String, price: Int, message: String, phone: String) {
        val i = tasks.indexOfFirst { it.id == taskId }
        if (i < 0) return
        val t = tasks[i]
        val offer = Offer(userName.ifBlank { "You" }, phone, price, message.ifBlank { "I can do this job." }, mine = true)
        tasks[i] = t.copy(offers = t.offers.filter { !it.mine } + offer)
        save()
    }

    fun acceptOffer(taskId: String, offerIndex: Int) {
        val i = tasks.indexOfFirst { it.id == taskId }
        if (i < 0) return
        val t = tasks[i]
        val o = t.offers.getOrNull(offerIndex) ?: return
        tasks[i] = t.copy(status = "Assigned", assignedTo = o.name, budget = o.price)
        save()
    }

    fun setTaskStatus(taskId: String, status: String) {
        val i = tasks.indexOfFirst { it.id == taskId }
        if (i >= 0) {
            tasks[i] = tasks[i].copy(status = status)
            save()
        }
    }

    fun deleteTask(taskId: String) {
        tasks.removeAll { it.id == taskId }
        save()
    }

    private fun save() {
        val ta = JSONArray()
        taskers.forEach { ta.put(it.toJson()) }
        val ba = JSONArray()
        bookings.forEach { ba.put(it.toJson()) }
        val ka = JSONArray()
        tasks.forEach { ka.put(it.toJson()) }
        prefs?.edit()?.putString("taskers", ta.toString())?.putString("bookings", ba.toString())
            ?.putString("tasks", ka.toString())?.apply()
    }

    private fun Tasker.toJson(): JSONObject {
        val ra = JSONArray()
        reviews.forEach { ra.put(JSONObject().put("a", it.author).put("r", it.rating).put("t", it.text)) }
        return JSONObject()
            .put("id", id).put("name", name).put("cat", categoryId).put("area", area)
            .put("rate", rate).put("rating", rating).put("jobs", jobs).put("bio", bio)
            .put("phone", phone).put("verified", verified).put("isUser", isUser).put("reviews", ra)
    }

    private fun taskerFrom(o: JSONObject): Tasker {
        val ra = o.optJSONArray("reviews") ?: JSONArray()
        val reviews = (0 until ra.length()).map {
            val r = ra.getJSONObject(it)
            Review(r.getString("a"), r.getInt("r"), r.getString("t"))
        }
        return Tasker(
            id = o.getString("id"), name = o.getString("name"), categoryId = o.getString("cat"),
            area = o.getString("area"), rate = o.getInt("rate"), rating = o.getDouble("rating"),
            jobs = o.getInt("jobs"), bio = o.getString("bio"), phone = o.getString("phone"),
            reviews = reviews, verified = o.optBoolean("verified", true), isUser = o.optBoolean("isUser", false),
        )
    }

    private fun Booking.toJson(): JSONObject = JSONObject()
        .put("id", id).put("taskerId", taskerId).put("taskerName", taskerName).put("cat", categoryId)
        .put("desc", description).put("day", day).put("time", time).put("hours", hours)
        .put("address", address).put("payment", payment).put("total", total).put("status", status)
        .put("createdAt", createdAt).put("rated", rated)

    private fun bookingFrom(o: JSONObject) = Booking(
        id = o.getString("id"), taskerId = o.getString("taskerId"), taskerName = o.getString("taskerName"),
        categoryId = o.getString("cat"), description = o.getString("desc"), day = o.getString("day"),
        time = o.getString("time"), hours = o.getInt("hours"), address = o.getString("address"),
        payment = o.getString("payment"), total = o.getInt("total"), status = o.getString("status"),
        createdAt = o.getLong("createdAt"), rated = o.optBoolean("rated", false),
    )

    private fun TaskPost.toJson(): JSONObject {
        val oa = JSONArray()
        offers.forEach {
            oa.put(JSONObject().put("n", it.name).put("p", it.phone).put("price", it.price).put("m", it.message).put("mine", it.mine))
        }
        return JSONObject()
            .put("id", id).put("title", title).put("cat", categoryId).put("desc", description).put("budget", budget)
            .put("area", area).put("day", day).put("by", postedBy).put("phone", phone).put("status", status)
            .put("offers", oa).put("assigned", assignedTo ?: "").put("createdAt", createdAt).put("mine", mine)
    }

    private fun taskFrom(o: JSONObject): TaskPost {
        val oa = o.optJSONArray("offers") ?: JSONArray()
        val offers = (0 until oa.length()).map {
            val x = oa.getJSONObject(it)
            Offer(x.getString("n"), x.getString("p"), x.getInt("price"), x.getString("m"), x.optBoolean("mine", false))
        }
        return TaskPost(
            id = o.getString("id"), title = o.getString("title"), categoryId = o.getString("cat"),
            description = o.getString("desc"), budget = o.getInt("budget"), area = o.getString("area"),
            day = o.getString("day"), postedBy = o.getString("by"), phone = o.getString("phone"),
            status = o.getString("status"), offers = offers,
            assignedTo = o.optString("assigned", "").ifBlank { null },
            createdAt = o.optLong("createdAt", 0L), mine = o.optBoolean("mine", false),
        )
    }
}
