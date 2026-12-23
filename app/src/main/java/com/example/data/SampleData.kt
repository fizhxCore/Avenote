package com.example.data

object SampleData {
    val inspirationQuotes = listOf(
        "Satu kalimat jujur selalu lebih kuat dari seribu kata kosong.",
        "Cerita besar selalu dimulai dari satu halaman kecil.",
        "Tulis dulu dengan bebas, rapikan kemudian dengan tenang.",
        "Setiap karakter punya rahasia yang menunggu diceritakan.",
        "Pelan-pelan saja, kata demi kata akan jadi dunia."
    )

    fun createSampleProject(now: Long): ProjectEntity = ProjectEntity(
        title = "Senja di Kota Pelabuhan",
        genre = "Fantasi Ringan",
        synopsis = "Di kota pesisir tempat surat-surat dikirim menumpang angin laut, seorang penjaga mercusuar muda menemukan amplop biru tanpa nama pengirim.",
        colorHex = "#4A86F7",
        targetWordCount = 3000,
        createdAt = now - 86_400_000L * 2,
        updatedAt = now - 1_800_000L
    )

    fun createSampleChapters(projectId: Long, now: Long): List<ChapterEntity> {
        val ch1Text = buildString {
            appendLine("Lampu mercusuar baru saja menyala ketika langit berubah sewarna teh hangat. Naya membuka jendela kaca yang berembun dan mendengar bunyi lonceng kecil dari arah dermaga.")
            appendLine()
            appendLine("Di ambang jendela, terselip sepucuk amplop biru pucat. Tidak ada prangko, tidak ada nama pengirim—hanya satu kalimat singkat yang ditulis miring dengan tinta laut:")
            appendLine()
            appendLine("“Temui aku di Gerbang Angin sebelum pasang tertinggi malam ini.”")
            appendLine()
            append("Naya menatap laut yang perlahan menggelap. Selama tiga tahun menjaga mercusuar ini, belum pernah ada surat yang mampir tanpa diketahui Raka.")
        }
        val quoteLine = "“Temui aku di Gerbang Angin sebelum pasang tertinggi malam ini.”"
        val quoteStart = ch1Text.indexOf(quoteLine)
        val ch1Spans = buildList {
            if (quoteStart >= 0) {
                add(FormatSpan(quoteStart, quoteStart + quoteLine.length, italic = true))
            }
            val titleWord = "amplop biru pucat"
            val titleStart = ch1Text.indexOf(titleWord)
            if (titleStart >= 0) {
                add(FormatSpan(titleStart, titleStart + titleWord.length, bold = true))
            }
        }

        val ch2Text = buildString {
            appendLine("Raka menunggu di bawah atap kayu dermaga sambil merapikan tas kulitnya yang penuh gulungan pesan. Angin malam membawa aroma garam dan kayu basah.")
            appendLine()
            appendLine("“Kau yakin surat itu tidak jatuh dari kapal niaga?” tanya Raka sambil menyipitkan mata.")
            appendLine()
            append("Naya menggeleng. “Tinta ini masih basah ketika kupegang. Artinya, penulisnya ada di sekitar kota.”")
        }
        val ch2Quote = "“Tinta ini masih basah ketika kupegang. Artinya, penulisnya ada di sekitar kota.”"
        val ch2Start = ch2Text.indexOf(ch2Quote)
        val ch2Spans = if (ch2Start >= 0) {
            listOf(FormatSpan(ch2Start, ch2Start + ch2Quote.length, italic = true))
        } else {
            emptyList()
        }

        return listOf(
            ChapterEntity(
                projectId = projectId,
                title = "Bab 1: Surat dari Mercusuar",
                content = ch1Text,
                formattingJson = RichTextCodec.encode(ch1Spans),
                wordCount = RichTextCodec.countWords(ch1Text),
                orderIndex = 0,
                updatedAt = now - 3_600_000L
            ),
            ChapterEntity(
                projectId = projectId,
                title = "Bab 2: Gerbang Angin",
                content = ch2Text,
                formattingJson = RichTextCodec.encode(ch2Spans),
                wordCount = RichTextCodec.countWords(ch2Text),
                orderIndex = 1,
                updatedAt = now - 1_800_000L
            )
        )
    }

    fun createSampleNotes(projectId: Long, now: Long): List<NoteEntity> = listOf(
        NoteEntity(
            projectId = projectId,
            title = "Asal amplop biru",
            content = "Nanti terungkap bahwa surat biru berasal dari arsip lama milik kakek Naya yang tersimpan di ruang bawah mercusuar.",
            category = NoteCategory.IDE.name,
            isPinned = true,
            updatedAt = now - 2_400_000L
        ),
        NoteEntity(
            projectId = projectId,
            title = "Potongan dialog Naya & Raka",
            content = "“Kalau semua rahasia disimpan di laut, bagaimana orang bisa berdamai dengan masa lalu?”\n“Dengan mulai menuliskannya satu per satu.”",
            category = NoteCategory.DIALOG.name,
            isPinned = false,
            updatedAt = now - 5_400_000L
        ),
        NoteEntity(
            projectId = projectId,
            title = "Suasana pasar lentera",
            content = "Lampu kertas berwarna biru muda dan kuning pucat bergantung di sepanjang gang sempit menuju pelabuhan.",
            category = NoteCategory.ADEGAN.name,
            isPinned = false,
            updatedAt = now - 9_600_000L
        )
    )

    fun createSampleCharacters(projectId: Long, now: Long): List<CharacterEntity> = listOf(
        CharacterEntity(
            projectId = projectId,
            name = "Naya Kirana",
            role = "Tokoh Utama",
            age = "21 tahun",
            appearance = "Rambut sebahu diikat pita biru, sering memakai sweter rajut krem dan membawa buku catatan kecil.",
            personality = "Teliti, tenang, sedikit keras kepala saat penasaran, dan sangat menyukai hujan sore.",
            backstory = "Mewarisi tugas menjaga mercusuar tua di ujung pelabuhan setelah kakeknya pindah ke kota atas.",
            notes = "Selalu menyimpan pena cadangan di saku kanan.",
            avatarColorHex = "#4A86F7",
            updatedAt = now - 2_000_000L
        ),
        CharacterEntity(
            projectId = projectId,
            name = "Raka Mahendra",
            role = "Sahabat & Kurir",
            age = "22 tahun",
            appearance = "Jaket kanvas biru laut, senyum ramah, dan tas selempang kulit penuh gulungan surat.",
            personality = "Humornis, mudah akrab dengan semua warga dermaga, namun sangat serius ketika menyangkut keselamatan sahabatnya.",
            backstory = "Sejak kecil bertugas mengantar pesan antar pulau menggunakan perahu layar kecil.",
            notes = "Takut sedikit pada kabut pagi yang terlalu tebal.",
            avatarColorHex = "#2E9E7A",
            updatedAt = now - 4_000_000L
        )
    )
}
