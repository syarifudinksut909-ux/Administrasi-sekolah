package id.or.ciko.muhammadiyah.muh1bahagia.data.model

data class DzikirItem(
    val id: Int,
    val category: String,
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val targetCount: Int,
    val reference: String
)

data class IslamicMilestone(
    val hijriMonth: Int,
    val hijriDay: Int,
    val title: String,
    val category: String // "Hari Besar Islam" or "Muhammadiyah"
)

object IslamicContent {

    val HADITH_ITQAN_ARAB = "إِنَّ اللَّهَ تَعَالَى يُحِبُّ إِذَا عَمِلَ أَحَدُكُمْ عَمَلًا أَنْ يُتْقِنَهُ"
    val HADITH_ITQAN_LATIN = "\"Innallāha ta‘ālā yuḥibbu idzā ‘amila aḥadukum ‘amalan an yutqinahu.\""
    val HADITH_ITQAN_MEANING = "\"Sesungguhnya Allah Ta'ala mencintai apabila salah seorang di antara kalian mengerjakan suatu pekerjaan, ia melakukannya dengan sungguh-sungguh dan tuntas (itqan).\" (HR. Al-Baihaqi dan Ath-Thabrani)"

    val dzikirCategories = listOf(
        "Setelah Sholat",
        "Dzikir Pagi",
        "Dzikir Petang",
        "Sebelum Tidur",
        "Doa Sehari-hari"
    )

    val dzikirList = listOf(
        // Setelah Sholat (HPT Muhammadiyah)
        DzikirItem(
            1, "Setelah Sholat", "Istighfar",
            "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ",
            "Astaghfirullāhal ‘aẓīm",
            "Aku memohon ampun kepada Allah Yang Maha Agung.",
            3, "HR. Muslim — HPT Muhammadiyah"
        ),
        DzikirItem(
            2, "Setelah Sholat", "Doa Keselamatan (Allahumma Antas Salam)",
            "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            "Allāhumma antas-salām wa minkas-salām, tabārakta yā dzal-jalāli wal-ikrām",
            "Ya Allah, Engkaulah Maha Sejahtera, dan dari-Mu lah kesejahteraan. Maha Suci Engkau wahai Pemilik keagungan dan kemuliaan.",
            1, "HR. Muslim"
        ),
        DzikirItem(
            3, "Setelah Sholat", "Tasbih",
            "سُبْحَانَ اللَّهِ",
            "Subḥānallāh",
            "Maha Suci Allah.",
            33, "HR. Muslim"
        ),
        DzikirItem(
            4, "Setelah Sholat", "Tahmid",
            "الْحَمْدُ لِلَّهِ",
            "Alḥamdulillāh",
            "Segala puji bagi Allah.",
            33, "HR. Muslim"
        ),
        DzikirItem(
            5, "Setelah Sholat", "Takbir",
            "اللَّهُ أَكْبَرُ",
            "Allāhu Akbar",
            "Allah Maha Besar.",
            33, "HR. Muslim"
        ),
        DzikirItem(
            6, "Setelah Sholat", "Tahlil Penggenap 100",
            "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            "Lā ilāha illallāhu waḥdahu lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa ‘alā kulli syai’in qadīr",
            "Tiada Tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya. Milik-Nya kerajaan dan segala pujian, dan Dia Maha Kuasa atas segala sesuatu.",
            1, "HR. Muslim"
        ),
        // Dzikir Pagi
        DzikirItem(
            7, "Dzikir Pagi", "Doa Pagi (Ashbahna)",
            "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            "Aṣbaḥnā wa aṣbaḥal-mulku lillāh, wal-ḥamdulillāh, lā ilāha illallāhu waḥdahu lā syarīka lah",
            "Kami telah memasuki waktu pagi dan kerajaan hanya milik Allah. Segala puji bagi Allah, tiada Tuhan selain Allah Yang Maha Esa.",
            1, "HR. Muslim"
        ),
        DzikirItem(
            8, "Dzikir Pagi", "Sayyidul Istighfar",
            "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ",
            "Allāhumma anta rabbī lā ilāha illā anta, khalaqtanī wa anā ‘abduka wa anā ‘alā ‘ahdika wa wa‘dika mastatha‘tu",
            "Ya Allah, Engkau adalah Tuhanku, tiada Tuhan selain Engkau. Engkau menciptakanku dan aku adalah hamba-Mu, aku berada di atas perjanjian dan janji-Mu semampuku.",
            1, "HR. Bukhari"
        ),
        DzikirItem(
            9, "Dzikir Pagi", "Ridha kepada Allah, Islam & Nabi",
            "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            "Raḍītu billāhi rabbā, wa bil-islāmi dīnā, wa bimuḥammadin ṣallallāhu ‘alaihi wa sallama nabiyyā",
            "Aku ridha Allah sebagai Tuhanku, Islam sebagai agamaku, dan Muhammad SAW sebagai nabiku.",
            3, "HR. Abu Dawud & Tirmidzi"
        ),
        // Dzikir Petang
        DzikirItem(
            10, "Dzikir Petang", "Doa Petang (Amsaina)",
            "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            "Amsainā wa amsal-mulku lillāh, wal-ḥamdulillāh, lā ilāha illallāhu waḥdahu lā syarīka lah",
            "Kami telah memasuki waktu petang dan kerajaan hanya milik Allah. Segala puji bagi Allah, tiada Tuhan selain Allah Yang Maha Esa.",
            1, "HR. Muslim"
        ),
        DzikirItem(
            11, "Dzikir Petang", "Tasbih wa Bihamdihi",
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            "Subḥānallāhi wa biḥamdih",
            "Maha Suci Allah dan segala puji bagi-Nya.",
            100, "HR. Muslim"
        ),
        DzikirItem(
            12, "Dzikir Petang", "Doa Perlindungan Petang",
            "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            "Bismillāhil-lażī lā yaḍurru ma‘asmihi syai’un fil-arḍi wa lā fis-samā’i wa huwas-samī‘ul-‘alīm",
            "Dengan nama Allah yang bersama nama-Nya tiada sesuatu pun di bumi maupun di langit dapat membahayakan, dan Dia Maha Mendengar lagi Maha Mengetahui.",
            3, "HR. Abu Dawud & Tirmidzi"
        ),
        // Sebelum Tidur
        DzikirItem(
            13, "Sebelum Tidur", "Doa Sebelum Tidur",
            "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            "Bismikallāhumma amūtu wa aḥyā",
            "Dengan nama-Mu ya Allah aku mati dan aku hidup.",
            1, "HR. Bukhari"
        ),
        DzikirItem(
            14, "Sebelum Tidur", "Tasbih Fathimiyah",
            "سُبْحَانَ اللَّهِ (33×) • الْحَمْدُ لِلَّهِ (33×) • اللَّهُ أَكْبَرُ (34×)",
            "Subḥānallāh (33x), Alḥamdulillāh (33x), Allāhu Akbar (34x)",
            "Bertasbih, bertahmid, dan bertakbir sebelum beristirahat malam.",
            1, "HR. Bukhari & Muslim"
        ),
        // Doa Sehari-hari
        DzikirItem(
            15, "Doa Sehari-hari", "Doa Memohon Ilmu Bermanfaat (Pagi/Mengajar)",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            "Allāhumma innī as’aluka ‘ilman nāfi‘an, wa rizqan ṭayyiban, wa ‘amalan mutaqabbalan",
            "Ya Allah, sesungguhnya aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang baik, dan amal yang diterima.",
            1, "HR. Ibnu Majah"
        ),
        DzikirItem(
            16, "Doa Sehari-hari", "Doa Kafaratul Majelis (Usai Rapat/KBM)",
            "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ",
            "Subḥānakallāhumma wa biḥamdika, asyhadu an lā ilāha illā anta, astaghfiruka wa atūbu ilaik",
            "Maha Suci Engkau ya Allah dan dengan memuji-Mu, aku bersaksi tiada Tuhan selain Engkau, aku memohon ampun dan bertaubat kepada-Mu.",
            1, "HR. Tirmidzi"
        ),
        DzikirItem(
            17, "Doa Sehari-hari", "Doa Kebaikan Dunia & Akhirat",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā ‘ażāban-nār",
            "Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, serta peliharalah kami dari siksa neraka.",
            1, "QS. Al-Baqarah: 201"
        )
    )

    val islamicMilestones = listOf(
        IslamicMilestone(1, 1, "Tahun Baru Islam (1 Muharram)", "Hari Besar Islam"),
        IslamicMilestone(1, 10, "Hari Asyura (Puasa Sunnah)", "Hari Besar Islam"),
        IslamicMilestone(3, 12, "Maulid Nabi Muhammad SAW", "Hari Besar Islam"),
        IslamicMilestone(7, 27, "Isra' Mi'raj Nabi Muhammad SAW", "Hari Besar Islam"),
        IslamicMilestone(8, 8, "Milad Muhammadiyah (8 Dzulhijjah 1330 H)", "Muhammadiyah"),
        IslamicMilestone(9, 1, "Awal Ramadhan", "Hari Besar Islam"),
        IslamicMilestone(9, 17, "Nuzulul Qur'an", "Hari Besar Islam"),
        IslamicMilestone(10, 1, "Hari Raya Idul Fitri 1 Syawal", "Hari Besar Islam"),
        IslamicMilestone(12, 9, "Hari Arafah (Puasa Sunnah)", "Hari Besar Islam"),
        IslamicMilestone(12, 10, "Hari Raya Idul Adha", "Hari Besar Islam")
    )

    val hijriMonths = listOf(
        "Muharram", "Safar", "Rabi'ul Awal", "Rabi'ul Akhir",
        "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
        "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
    )

    val offlineSurahNames = listOf(
        "Al-Fatihah", "Al-Baqarah", "Ali 'Imran", "An-Nisa'", "Al-Ma'idah", "Al-An'am",
        "Al-A'raf", "Al-Anfal", "At-Taubah", "Yunus", "Hud", "Yusuf", "Ar-Ra'd", "Ibrahim",
        "Al-Hijr", "An-Nahl", "Al-Isra'", "Al-Kahfi", "Maryam", "Taha", "Al-Anbiya'",
        "Al-Hajj", "Al-Mu'minun", "An-Nur", "Al-Furqan", "Asy-Syu'ara'", "An-Naml",
        "Al-Qasas", "Al-'Ankabut", "Ar-Rum", "Luqman", "As-Sajdah", "Al-Ahzab", "Saba'",
        "Fatir", "Yasin", "As-Saffat", "Sad", "Az-Zumar", "Gafir", "Fussilat", "Asy-Syura",
        "Az-Zukhruf", "Ad-Dukhan", "Al-Jasiyah", "Al-Ahqaf", "Muhammad", "Al-Fath",
        "Al-Hujurat", "Qaf", "Az-Zariyat", "At-Tur", "An-Najm", "Al-Qamar", "Ar-Rahman",
        "Al-Waqi'ah", "Al-Hadid", "Al-Mujadalah", "Al-Hasyr", "Al-Mumtahanah", "As-Saff",
        "Al-Jumu'ah", "Al-Munafiqun", "At-Tagabun", "At-Talaq", "At-Tahrim", "Al-Mulk",
        "Al-Qalam", "Al-Haqqah", "Al-Ma'arij", "Nuh", "Al-Jinn", "Al-Muzzammil",
        "Al-Muddassir", "Al-Qiyamah", "Al-Insan", "Al-Mursalat", "An-Naba'", "An-Nazi'at",
        "'Abasa", "At-Takwir", "Al-Infitar", "Al-Mutaffifin", "Al-Insyiqaq", "Al-Buruj",
        "At-Tariq", "Al-A'la", "Al-Gasyiyah", "Al-Fajr", "Al-Balad", "Asy-Syams", "Al-Lail",
        "Ad-Duha", "Asy-Syarh", "At-Tin", "Al-'Alaq", "Al-Qadr", "Al-Bayyinah", "Az-Zalzalah",
        "Al-'Adiyat", "Al-Qari'ah", "At-Takasur", "Al-'Asr", "Al-Humazah", "Al-Fil",
        "Quraisy", "Al-Ma'un", "Al-Kausar", "Al-Kafirun", "An-Nasr", "Al-Lahab",
        "Al-Ikhlas", "Al-Falaq", "An-Nas"
    )
}
