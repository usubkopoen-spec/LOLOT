package com.sontoloyo.lolot.data

/**
 * Data demo untuk pengujian tanpa backend.
 * Video memakai berkas contoh publik milik Google (butuh internet saat diputar).
 * Nama kreator dan deskripsi adalah fiksi.
 */
object SeedData {
    private const val BASE = "https://storage.googleapis.com/gtv-videos-bucket/sample/"

    val defaultProfile = UserProfile(
        username = "pengguna.lolot",
        displayName = "Pengguna LOLOT",
        bio = ""
    )

    val defaultFollowed: Set<String> = setOf("kopi.senja")

    val videos: List<Video> = listOf(
        seed("s1", "kopi.senja", "Kopi Senja", "Kopi sore di teras, hujan turun pelan ☕ #kopi #santai", "ForBiggerBlazes.mp4", 1240, 12),
        seed("s2", "jalan.jalan.id", "Jalan Jalan ID", "Petualangan seru di jalanan berdebu 🚙 #petualangan", "ForBiggerJoyrides.mp4", 3410, 60),
        seed("s3", "kopi.senja", "Kopi Senja", "Tips seduh kopi di rumah tanpa alat mahal #kopi #tips", "ForBiggerFun.mp4", 870, 7),
        seed("s4", "animasi.kita", "Animasi Kita", "Kelinci besar bangun dari tidurnya 🐰 #animasi", "BigBuckBunny.mp4", 5120, 130),
        seed("s5", "jalan.jalan.id", "Jalan Jalan ID", "Pelarian dramatis, jangan berkedip! #seru", "ForBiggerEscapes.mp4", 640, 5),
        seed("s6", "animasi.kita", "Animasi Kita", "Mimpi gajah yang aneh dan indah #animasi #seni", "ElephantsDream.mp4", 2980, 41),
        seed("s7", "lensa.kota", "Lensa Kota", "Kota dari balik kaca mobil, sore ini cerah 🌇 #kota", "SubaruOutbackOnStreetAndDirt.mp4", 1530, 19),
        seed("s8", "lensa.kota", "Lensa Kota", "Ledakan warna di layar lebar #sinema", "ForBiggerMeltdowns.mp4", 720, 3)
    )

    private fun seed(
        id: String,
        username: String,
        name: String,
        caption: String,
        file: String,
        likes: Int,
        shares: Int
    ) = Video(
        id = id,
        authorUsername = username,
        authorName = name,
        caption = caption,
        videoUrl = BASE + file,
        likeCount = likes,
        commentCount = 0,
        shareCount = shares,
        isLocal = false,
        createdAt = 1_700_000_000_000L - id.hashCode().toLong().let { if (it < 0) -it else it }
    )
}
