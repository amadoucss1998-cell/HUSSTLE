package com.freedomstudio.hustle

data class Category(val id: String, val name: String, val emoji: String, val color: Long)

data class Review(val author: String, val rating: Int, val text: String)

/** A person who signs in to the app. role = "client" (gives tasks) or "tasker" (does tasks). */
data class User(
    val id: String,
    val name: String,
    val phone: String,
    val pinHash: String,
    val role: String,
    val taskerId: String? = null,
    val photo: String? = null,
    val createdAt: Long = 0L,
)

data class Tasker(
    val id: String,
    val name: String,
    val categoryId: String,
    val area: String,
    val rate: Int, // USD per hour
    val rating: Double,
    val jobs: Int,
    val bio: String,
    val phone: String,
    val reviews: List<Review> = emptyList(),
    val verified: Boolean = true,
    val userId: String? = null,
    val photo: String? = null,
)

data class Booking(
    val id: String,
    val clientId: String,
    val clientName: String,
    val taskerId: String,
    val taskerName: String,
    val categoryId: String,
    val description: String,
    val day: String,
    val time: String,
    val hours: Int,
    val address: String,
    val payment: String,
    val total: Int, // USD
    val status: String, // Confirmed, Completed, Cancelled
    val createdAt: Long,
    val rated: Boolean = false,
)

data class Offer(
    val userId: String,
    val name: String,
    val phone: String,
    val price: Int, // USD
    val message: String,
)

data class TaskPost(
    val id: String,
    val ownerId: String, // user id, or "seed" for demo tasks
    val title: String,
    val categoryId: String,
    val description: String,
    val budget: Int, // USD
    val area: String,
    val day: String,
    val postedBy: String,
    val phone: String,
    val status: String, // Open, Assigned, Done
    val urgent: Boolean = false,
    val offers: List<Offer> = emptyList(),
    val assignedUserId: String? = null,
    val assignedName: String? = null,
    val photos: List<String> = emptyList(),
    val createdAt: Long = 0L,
)

data class Earning(val id: String, val userId: String, val title: String, val amount: Int, val at: Long)

object Seed {
    val categories = listOf(
        Category("plumbing", "Plumbing", "🔧", 0xFF3B82F6),
        Category("electrical", "Electrical", "💡", 0xFFF59E0B),
        Category("cleaning", "Cleaning", "🧹", 0xFF10B981),
        Category("carpentry", "Carpentry", "🪚", 0xFFB45309),
        Category("painting", "Painting", "🎨", 0xFFEC4899),
        Category("ac", "AC Repair", "❄️", 0xFF06B6D4),
        Category("generator", "Generator", "⚙️", 0xFF64748B),
        Category("moving", "Moving", "🚚", 0xFFF97316),
        Category("masonry", "Masonry", "🧱", 0xFFEF4444),
        Category("appliance", "Appliances", "🔌", 0xFF8B5CF6),
        Category("phone", "Phone & PC", "📱", 0xFF6366F1),
        Category("errands", "Errands", "🛵", 0xFF14B8A6),
    )

    val areas = listOf(
        "Sinkor", "Paynesville", "Congo Town", "Mamba Point", "Old Road", "Duala",
        "Gardnersville", "ELWA", "Red Light", "Bushrod Island", "Brewerville", "Johnsonville",
    )

    private fun r(a: String, s: Int, t: String) = Review(a, s, t)

    private fun tk(
        n: Int, name: String, cat: String, area: String, rate: Int, rating: Double, jobs: Int,
        bio: String, vararg reviews: Review,
    ) = Tasker("s$n", name, cat, area, rate, rating, jobs, bio, String.format("0770%06d", n), reviews.toList())

    val taskers = listOf(
        tk(1, "Emmanuel Tarr", "plumbing", "Sinkor", 8, 4.9, 214, "10 years fixing leaks, toilets, water tanks and pumps. I bring my own tools.",
            r("Musu K.", 5, "Fixed our kitchen leak in 30 minutes. Very professional."), r("David S.", 5, "On time and fair price.")),
        tk(2, "Moses Toe", "plumbing", "Paynesville", 6, 4.6, 98, "Pipe installation, shower setup and tank cleaning.",
            r("Grace N.", 4, "Good work, came a little late.")),
        tk(3, "Varney Kpoto", "electrical", "Congo Town", 10, 4.8, 167, "Certified electrician. Wiring, breakers, sockets, solar setups.",
            r("Fatu S.", 5, "Rewired my shop safely. Highly recommend."), r("Peter M.", 5, "Knows solar very well.")),
        tk(4, "Abraham Kromah", "electrical", "Duala", 7, 4.5, 76, "House wiring, lights, fans and meter issues.",
            r("Esther S.", 4, "Solved the problem, friendly guy.")),
        tk(5, "Josephine Doe", "cleaning", "Mamba Point", 5, 4.9, 302, "Deep cleaning for homes and offices. Move-in / move-out cleaning.",
            r("Hawa K.", 5, "House was spotless!"), r("Isaac W.", 5, "She cleans like it's her own home.")),
        tk(6, "Mary Flomo", "cleaning", "Sinkor", 4, 4.7, 189, "Weekly home cleaning, laundry and ironing.",
            r("Daniel S.", 5, "Reliable every week.")),
        tk(7, "Joseph Massaquoi", "carpentry", "Old Road", 9, 4.8, 121, "Doors, windows, cupboards, beds and roofing repairs.",
            r("Ruth G.", 5, "Built a beautiful wardrobe for us.")),
        tk(8, "Samuel Kpadeh", "carpentry", "Gardnersville", 7, 4.4, 58, "Furniture repair and custom shelves.",
            r("Korto S.", 4, "Nice shelves, took two days.")),
        tk(9, "Prince Kamara", "painting", "ELWA", 8, 4.7, 88, "Interior and exterior painting, clean finish, no mess left behind.",
            r("Martha K.", 5, "Our living room looks brand new.")),
        tk(10, "Alfred Zinnah", "painting", "Red Light", 6, 4.3, 41, "Affordable painting for homes and shops.",
            r("Teta J.", 4, "Good price.")),
        tk(11, "Daniel Saydee", "ac", "Sinkor", 12, 4.9, 143, "Split AC installation, gas refill and servicing.",
            r("Benedict G.", 5, "AC cold again. Thank you!"), r("Comfort G.", 5, "Very knowledgeable.")),
        tk(12, "Isaac Wleh", "ac", "Congo Town", 10, 4.6, 67, "AC and fridge repair, all brands.",
            r("Mary F.", 4, "Fixed my fridge fast.")),
        tk(13, "Peter Mulbah", "generator", "Paynesville", 10, 4.8, 156, "Generator servicing, rewinding and repairs. Petrol and diesel.",
            r("Joseph M.", 5, "My generator runs like new.")),
        tk(14, "Benedict Gaye", "generator", "Bushrod Island", 8, 4.5, 73, "Small generator repairs and changeover switch installation.",
            r("Samuel K.", 4, "Good service.")),
        tk(15, "Martha Kesselly", "moving", "Brewerville", 15, 4.7, 64, "Pickup truck plus 2 helpers for moving homes and offices.",
            r("Prince K.", 5, "Moved everything with no damage.")),
        tk(16, "Comfort Gbessay", "masonry", "Johnsonville", 9, 4.6, 81, "Tiling, plastering, block work and fence building.",
            r("Alfred Z.", 5, "Tiles are perfect.")),
        tk(17, "Esther Sumo", "appliance", "Sinkor", 7, 4.7, 95, "Washing machines, microwaves, blenders, TVs.",
            r("Moses T.", 5, "Fixed my TV same day.")),
        tk(18, "Fatu Sheriff", "phone", "Duala", 5, 4.8, 233, "Phone screen replacement, laptop repair and software issues.",
            r("Varney K.", 5, "Replaced my screen in one hour.")),
        tk(19, "Hawa Konneh", "errands", "Mamba Point", 4, 4.9, 410, "Market runs, deliveries, bill payments and pickups around Monrovia.",
            r("Emmanuel T.", 5, "Fast and honest. My go-to.")),
        tk(20, "Grace Nyemah", "errands", "Paynesville", 3, 4.6, 120, "Motorbike delivery of documents and small packages.",
            r("Josephine D.", 4, "Quick delivery.")),
    )

    private fun o(n: Int, name: String, price: Int, msg: String) = Offer("seed_s$n", name, String.format("0770%06d", n), price, msg)

    val tasks = listOf(
        TaskPost("t1", "seed", "Fix leaking bathroom pipe", "plumbing", "Water is dripping from the pipe under the bathroom sink. Need it fixed today.",
            15, "Sinkor", "Today", "Musu K.", "0880000101", "Open", urgent = true,
            offers = listOf(o(2, "Moses Toe", 14, "I can come in 1 hour with my tools."))),
        TaskPost("t2", "seed", "Deep clean 2-bedroom apartment", "cleaning", "Moving out this weekend. Need full cleaning: floors, kitchen, bathroom, windows.",
            30, "Congo Town", "This weekend", "David S.", "0880000102", "Open"),
        TaskPost("t3", "seed", "Install 3 ceiling fans", "electrical", "Fans already bought. Need someone to mount and wire them safely.",
            25, "Paynesville", "Tomorrow", "Grace N.", "0880000103", "Open",
            offers = listOf(o(4, "Abraham Kromah", 25, "Done this many times, 2 hours max."))),
        TaskPost("t4", "seed", "Pick up documents from Broad Street", "errands", "Collect an envelope from an office on Broad Street and bring it to Old Road.",
            5, "Old Road", "Today", "Peter M.", "0880000104", "Open", urgent = true),
        TaskPost("t5", "seed", "Paint the front gate and fence", "painting", "Metal gate and about 20m of fence. I will buy the paint.",
            40, "ELWA", "Next week", "Ruth G.", "0880000105", "Open"),
        TaskPost("t6", "seed", "Service my generator", "generator", "Tiger 3.5kVA generator, won't start properly. Needs servicing.",
            20, "Gardnersville", "Tomorrow", "Isaac W.", "0880000106", "Open"),
        TaskPost("t7", "seed", "AC not cooling in bedroom", "ac", "Split unit blows warm air. Probably needs gas or cleaning.",
            25, "Sinkor", "Today", "Comfort G.", "0880000107", "Open", urgent = true),
        TaskPost("t8", "seed", "Move furniture to new house", "moving", "Bed, fridge, sofa and boxes from Duala to Brewerville. Need truck.",
            60, "Duala", "This weekend", "Korto S.", "0880000108", "Open"),
    )
}

/** A 1-to-1 chat between two people about a task, booking or profile. */
data class Conversation(
    val id: String,
    val title: String,
    val userA: String,
    val nameA: String,
    val phoneA: String,
    val userB: String,
    val nameB: String,
    val phoneB: String,
    val updatedAt: Long,
)

data class Message(
    val id: String,
    val convId: String,
    val fromId: String,
    val text: String,
    val photo: String? = null,
    val at: Long,
)
