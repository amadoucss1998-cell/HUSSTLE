package com.freedomstudio.hustle

data class Category(val id: String, val name: String, val emoji: String, val color: Long)

data class Review(val author: String, val rating: Int, val text: String)

data class Tasker(
    val id: String,
    val name: String,
    val categoryId: String,
    val area: String,
    val rate: Int,
    val rating: Double,
    val jobs: Int,
    val bio: String,
    val phone: String,
    val reviews: List<Review> = emptyList(),
    val verified: Boolean = true,
    val isUser: Boolean = false,
)

data class Booking(
    val id: String,
    val taskerId: String,
    val taskerName: String,
    val categoryId: String,
    val description: String,
    val day: String,
    val time: String,
    val hours: Int,
    val address: String,
    val payment: String,
    val total: Int,
    val status: String,
    val createdAt: Long,
    val rated: Boolean = false,
)

object Seed {
    val categories = listOf(
        Category("plumbing", "Plumbing", "🔧", 0xFF1E88E5),
        Category("electrical", "Electrical", "💡", 0xFFF9A825),
        Category("cleaning", "Cleaning", "🧹", 0xFF43A047),
        Category("carpentry", "Carpentry", "🪚", 0xFF8D6E63),
        Category("painting", "Painting", "🎨", 0xFFE53935),
        Category("ac", "AC Repair", "❄️", 0xFF00ACC1),
        Category("generator", "Generator", "⚙️", 0xFF546E7A),
        Category("moving", "Moving", "🚚", 0xFF6D4C41),
        Category("masonry", "Masonry & Tiles", "🧱", 0xFFD84315),
        Category("appliance", "Appliances", "🔌", 0xFF5E35B1),
        Category("phone", "Phone & Laptop", "📱", 0xFF3949AB),
        Category("errands", "Errands", "🛵", 0xFF00897B),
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
}

data class Offer(val name: String, val phone: String, val price: Int, val message: String, val mine: Boolean = false)

data class TaskPost(
    val id: String,
    val title: String,
    val categoryId: String,
    val description: String,
    val budget: Int,
    val area: String,
    val day: String,
    val postedBy: String,
    val phone: String,
    val status: String, // Open, Assigned, Done
    val offers: List<Offer> = emptyList(),
    val assignedTo: String? = null,
    val createdAt: Long = 0L,
    val mine: Boolean = false,
)

object SeedTasks {
    private fun o(name: String, n: Int, price: Int, msg: String) = Offer(name, String.format("0880%06d", n), price, msg)

    val tasks = listOf(
        TaskPost("t1", "Fix leaking bathroom pipe", "plumbing", "Water is dripping from the pipe under the bathroom sink. Need it fixed today.",
            15, "Sinkor", "Today", "Musu K.", "0880000101", "Open",
            listOf(o("Moses Toe", 2, 14, "I can come in 1 hour with my tools."))),
        TaskPost("t2", "Deep clean 2-bedroom apartment", "cleaning", "Moving out this weekend. Need full cleaning: floors, kitchen, bathroom, windows.",
            30, "Congo Town", "This weekend", "David S.", "0880000102", "Open"),
        TaskPost("t3", "Install 3 ceiling fans", "electrical", "Fans already bought. Need someone to mount and wire them safely.",
            25, "Paynesville", "Tomorrow", "Grace N.", "0880000103", "Open",
            listOf(o("Abraham Kromah", 4, 25, "Done this many times, 2 hours max."))),
        TaskPost("t4", "Pick up documents from Broad Street", "errands", "Collect an envelope from an office on Broad Street and bring it to Old Road.",
            5, "Old Road", "Today", "Peter M.", "0880000104", "Open"),
        TaskPost("t5", "Paint the front gate and fence", "painting", "Metal gate and about 20m of fence. I will buy the paint.",
            40, "ELWA", "Next week", "Ruth G.", "0880000105", "Open"),
        TaskPost("t6", "Service my generator", "generator", "Tiger 3.5kVA generator, won't start properly. Needs servicing.",
            20, "Gardnersville", "Tomorrow", "Isaac W.", "0880000106", "Open"),
    )
}
