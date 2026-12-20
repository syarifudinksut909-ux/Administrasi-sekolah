package id.or.ciko.muhammadiyah.muh1bahagia.data.local

import id.or.ciko.muhammadiyah.muh1bahagia.helper.PasswordHasher
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

object SeedData {

    fun buildTeachers(): List<TeacherEntity> {
        val raw = listOf(
            Triple("Aip Syarifudin, S.Pd", UserRole.GURU, "Bahasa Indonesia"),
            Triple("Fagin Zaedan Yasfi, S.Pd", UserRole.GURU, "PJOK / Kesiswaan"),
            Triple("Dakum, S.Pd", UserRole.GURU, "Matematika"),
            Triple("Eka Afrilia Gumanti, S.Pd", UserRole.GURU, "IPA Terpadu"),
            Triple("Ikhwan Maulana, S.Pd", UserRole.KEPALA_SEKOLAH, "Kepala Sekolah"),
            Triple("Siti Yuliawati, S.Pd", UserRole.ADMIN_PENGGAJIAN, "Bendahara / Admin Penggajian"),
            Triple("Fauzi Syahrul Ramdhani", UserRole.GURU, "Pendidikan Agama Islam & ISMUBA"),
            Triple("Ucu Shofiyah, S.Pd", UserRole.GURU, "Bahasa Inggris"),
            Triple("Irma Maudyni, S.Pd", UserRole.GURU, "IPS Terpadu"),
            Triple("Rifki Jumanto, S.Pd", UserRole.GURU, "Informatika"),
            Triple("Teguh Riyanto, S.Pd", UserRole.GURU, "PPKn"),
            Triple("Farid, S.Pd", UserRole.GURU, "Tahsin & Tahfidz")
        )
        return raw.mapIndexed { index, (name, role, subject) ->
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hash(PasswordHasher.DEFAULT_PASSWORD, salt)
            val slug = name.lowercase()
                .replace(Regex("[^a-z0-9]+"), ".")
                .trim('.')
                .take(18)
            TeacherEntity(
                id = (index + 1).toLong(),
                name = name,
                role = role,
                nipOrNbm = "NBM.${124501 + index}",
                subject = subject,
                phone = "0812${21004400 + index}",
                email = "$slug@muhammadiyah.ciko.or.id",
                passwordHash = hash,
                passwordSalt = salt,
                mustChangePassword = true,
                biometricEnabled = false
            )
        }
    }

    fun buildStudents(): List<StudentEntity> {
        val kelas7 = listOf(
            "ABID BASS AZKA ALARIC",
            "AFIQAH ZAHRAA SYAKIRA",
            "ALESHA NAJLA MAHIRA",
            "ALFIN ABDILLAH",
            "ALVINO FABIAN PRATAMA",
            "ANA AFRIANI",
            "ANDRIYANI SAPUTRI",
            "ARSYAD MAULANA AZHARIE",
            "CANTIK PURNAMA RIZKY",
            "FATIMAH ZAHRANI SALSABILAH",
            "HANIF ABDUL FATTAH",
            "IKRAM HISYAM ALKATIRI",
            "JIHAN SEPTIYANI",
            "MUHAMMAD HANIF",
            "MUHAMMAD ILYASIN",
            "MUFIDATUL LAELI",
            "MUTIARA SEPTI NUR APRIANI",
            "QHEYLA BERLIAN RAMADHANI",
            "QUROTUN A'YUNI",
            "RAISSA NURUL RAMADHANI",
            "SHYNTA ASHIFA AZAHRA",
            "SHYNTIA ASHIFA AZAHRA",
            "VINO APRILLIAN",
            "ZABANULHAYY AL FARUQ",
            "CHELSEA AZZAHRA JAYUSMAN",
            "SALMAN NAUFAL"
        )
        val kelas8 = listOf(
            "AHMAD MAQQI MUQOBIL",
            "AHZA KHAIDAR ARYANDY",
            "JUSTIN MICHAEL",
            "KHOIRUN NISHA",
            "MIFTAHUL HUDA",
            "MUHAMMAD IQBAL",
            "MUHAMMAD JULIANDI RAMADHAN",
            "MUHAMMAD NUR FATTAH",
            "REZQI PUTRA PRATAMA",
            "SAINENDRA MUKTI ALI",
            "SATRIO WIJAYA",
            "VHINO ILMANSYAH",
            "YOGA NUGROHO",
            "ZIH AR RUMAIYSHA",
            "KEISHA HANIN ARUSYI",
            "CINTA RAHMATINA",
            "KAYLA AZ-ZAHRA ANASYAH",
            "ZHOFRON FADHIL",
            "EGI SANTOSO",
            "DZAKI PRAYOGA"
        )
        val kelas9 = listOf(
            "ALYA KAMILA NURAIN",
            "BELA SAGITA",
            "FARAH DEBA",
            "MOCHAMAD OKY",
            "MUHAMMAD REFIANO",
            "MUHAMMAD RIDHO PUTRANSYAH"
        )

        val result = mutableListOf<StudentEntity>()
        var idCounter = 1L
        kelas7.forEachIndexed { idx, name ->
            result += StudentEntity(
                id = idCounter++,
                name = name,
                grade = 7,
                nis = "2407${(idx + 1).toString().padStart(3, '0')}"
            )
        }
        kelas8.forEachIndexed { idx, name ->
            result += StudentEntity(
                id = idCounter++,
                name = name,
                grade = 8,
                nis = "2308${(idx + 1).toString().padStart(3, '0')}"
            )
        }
        kelas9.forEachIndexed { idx, name ->
            result += StudentEntity(
                id = idCounter++,
                name = name,
                grade = 9,
                nis = "2209${(idx + 1).toString().padStart(3, '0')}"
            )
        }
        return result
    }

    fun buildNews(): List<NewsEntity> {
        val today = TimeUtils.todayWib()
        return listOf(
            NewsEntity(
                title = "Semangat Gerakan Islam Berkemajuan di SMP Muhammadiyah 1 Kota Cirebon",
                category = "Muhammadiyah",
                summary = "Seluruh civitas akademika memperkuat budaya disiplin, literasi Al-Qur'an, dan pelayanan pendidikan terbaik.",
                content = "SMP Muhammadiyah 1 Kota Cirebon terus menguatkan implementasi nilai-nilai Islam Berkemajuan melalui pembiasaan sholat Dhuha, tadarus Al-Qur'an pagi, serta penguatan karakter mulia sesuai Himpunan Putusan Tarjih (HPT) Muhammadiyah. Kepala Sekolah Ikhwan Maulana, S.Pd menyampaikan bahwa aplikasi MUH1 BAHAGIA menjadi ikhtiar digitalisasi tata kelola sekolah agar lebih transparan, rapi, dan membahagiakan seluruh guru serta peserta didik.",
                dateIso = today.minusDays(1).toString(),
                author = "Redaksi MUH1"
            ),
            NewsEntity(
                title = "Peringatan Hari Besar Islam: Makna Hijrah dan Etos Kerja Itqan",
                category = "Hari Besar Islam",
                summary = "Refleksi nilai hijrah menuju pribadi muslim yang profesional, tepat waktu, dan tuntas dalam amanah.",
                content = "Momentum Hari Besar Islam mengingatkan kita pada teladan Rasulullah SAW tentang pentingnya itqan (kesungguhan dan ketuntasan) dalam setiap pekerjaan. Guru Muhammadiyah diharapkan menjadi teladan utama bagi siswa dalam kedisiplinan waktu, tutur kata, dan kepedulian sosial di lingkungan Kota Cirebon.",
                dateIso = today.minusDays(4).toString(),
                author = "Majelis Tabligh Sekolah"
            ),
            NewsEntity(
                title = "Jadwal Setoran Tahsin & Tahfidz Pekanan Setiap Hari Jum'at",
                category = "Info Sekolah",
                summary = "Rekapitulasi mingguan setoran Iqro dan Juz 30 siswa kelas 7–9 disahkan setiap akhir pekan.",
                content = "Kepada seluruh guru pendamping ISMUBA serta wali kelas 7, 8, dan 9 agar rutin mencatat perkembangan Tahsin dan Tahfidz peserta didik melalui modul Tahsin & Tahfidz pada aplikasi MUH1 BAHAGIA. Laporan rekap mingguan (Senin–Jum'at) wajib diekspor dalam format PDF sebagai arsip kurikulum dan laporan orang tua.",
                dateIso = today.minusDays(6).toString(),
                author = "Kurikulum & ISMUBA"
            ),
            NewsEntity(
                title = "Program Sekolah Sehat, Ramah Anak, dan Bebas Perundungan",
                category = "Info Sekolah",
                summary = "Kolaborasi orang tua dan guru dalam memantau kehadiran serta pembinaan karakter siswa secara berkala.",
                content = "Apabila persentase kehadiran bulanan siswa kurang dari 80% atau catatan pelanggaran mencapai 5 kali, sekolah akan mengirimkan surat pemanggilan resmi kepada orang tua/wali untuk bersinergi mencari solusi terbaik bagi perkembangan belajar siswa.",
                dateIso = today.minusDays(10).toString(),
                author = "Bagian Kesiswaan"
            ),
            NewsEntity(
                title = "Pedoman Hisab dan Kalender Islam Global Tunggal PP Muhammadiyah",
                category = "Muhammadiyah",
                summary = "Panduan penentuan awal bulan Hijriah dan jadwal waktu sholat berdasarkan keputusan Majelis Tarjih.",
                content = "Seluruh jadwal ibadah, waktu sholat fardhu wilayah Kota Cirebon, dan penanggalan Hijriah dalam aplikasi ini merujuk pada pendekatan hisab hakiki Muhammadiyah dengan opsi koreksi offset bagi pimpinan sekolah sesuai ketetapan resmi Pimpinan Pusat Muhammadiyah.",
                dateIso = today.minusDays(14).toString(),
                author = "PDM Kota Cirebon"
            )
        )
    }

    fun buildInitialAttendances(teachers: List<TeacherEntity>): List<AttendanceEntity> {
        val today = TimeUtils.todayWib()
        val recentWorkdays = mutableListOf<LocalDate>()
        var cursor = today.minusDays(1)
        while (recentWorkdays.size < 4) {
            if (cursor.dayOfWeek != DayOfWeek.SATURDAY && cursor.dayOfWeek != DayOfWeek.SUNDAY) {
                recentWorkdays.add(cursor)
            }
            cursor = cursor.minusDays(1)
        }
        val list = mutableListOf<AttendanceEntity>()
        teachers.take(6).forEachIndexed { tIdx, teacher ->
            recentWorkdays.forEachIndexed { dIdx, date ->
                val isLate = (tIdx == 2 && dIdx == 0) || (tIdx == 0 && dIdx == 2)
                list += AttendanceEntity(
                    teacherId = teacher.id,
                    teacherName = teacher.name,
                    dateIso = date.toString(),
                    checkInTime = if (isLate) "07:24" else "06:${52 + (tIdx % 7)}",
                    checkOutTime = if (dIdx == 3) "13:50" else "15:${10 + (tIdx % 9)}",
                    status = when {
                        isLate -> "TERLAMBAT"
                        dIdx == 3 -> "PULANG_CEPAT"
                        else -> "TEPAT_WAKTU"
                    },
                    lateReason = if (isLate) "Terjebak kemacetan di jalan menuju sekolah" else null,
                    pointsEarned = if (isLate) -5 else 10,
                    latitude = -6.716102,
                    longitude = 108.556718,
                    distanceMeters = 18.0 + tIdx * 4.5,
                    isTestingBypass = false
                )
            }
        }
        return list
    }

    fun buildInitialPointLogs(attendances: List<AttendanceEntity>): List<PointLogEntity> {
        return attendances.map { att ->
            PointLogEntity(
                teacherId = att.teacherId,
                teacherName = att.teacherName,
                dateIso = att.dateIso,
                timeHm = att.checkInTime ?: "07:00",
                pointsDelta = att.pointsEarned,
                category = if (att.pointsEarned >= 0) "TEPAT_WAKTU" else "TERLAMBAT",
                description = if (att.pointsEarned >= 0) "Presensi masuk tepat waktu" else "Terlambat: ${att.lateReason ?: "Tanpa keterangan"}"
            )
        }
    }

    fun buildInitialTahsin(students: List<StudentEntity>, teachers: List<TeacherEntity>): List<TahsinTahfidzEntity> {
        val teacher = teachers.lastOrNull() ?: return emptyList()
        val weekDays = TimeUtils.getWeekMondayToFriday(TimeUtils.todayWib())
        val refDate = weekDays.first().toString()
        val refDate2 = weekDays.getOrElse(1) { weekDays.first() }.toString()
        val samples = mutableListOf<TahsinTahfidzEntity>()
        val s7 = students.filter { it.grade == 7 }.take(3)
        val s8 = students.filter { it.grade == 8 }.take(2)
        val s9 = students.filter { it.grade == 9 }.take(1)

        s7.forEachIndexed { idx, s ->
            samples += TahsinTahfidzEntity(
                studentId = s.id,
                studentName = s.name,
                grade = 7,
                dateIso = if (idx == 0) refDate else refDate2,
                category = if (idx % 2 == 0) "TAHFIDZ" else "TAHSIN",
                surahOrBook = if (idx % 2 == 0) "An-Naba'" else "Iqro 4",
                detailRange = if (idx % 2 == 0) "Ayat 1–15" else "Hal 14, baris 1–6",
                memorizationType = if (idx % 2 == 0) "Hafalan Baru" else "Tahsin",
                status = if (idx == 2) "Kurang Lancar" else "Lancar",
                notes = if (idx == 2) "Perhatikan mad thabi'i" else "Makhraj jelas dan tartil",
                teacherId = teacher.id,
                teacherName = teacher.name
            )
        }
        s8.forEachIndexed { idx, s ->
            samples += TahsinTahfidzEntity(
                studentId = s.id,
                studentName = s.name,
                grade = 8,
                dateIso = refDate,
                category = "TAHFIDZ",
                surahOrBook = if (idx == 0) "Al-Mulk" else "Ad-Dhuha",
                detailRange = if (idx == 0) "Ayat 1–10" else "Ayat 1–11",
                memorizationType = if (idx == 0) "Hafalan Baru" else "Murojaah",
                status = "Lancar",
                notes = "Pertahankan murajaah ba'da maghrib",
                teacherId = teacher.id,
                teacherName = teacher.name
            )
        }
        s9.forEach { s ->
            samples += TahsinTahfidzEntity(
                studentId = s.id,
                studentName = s.name,
                grade = 9,
                dateIso = refDate2,
                category = "TAHSIN",
                surahOrBook = "Al-Qur'an",
                detailRange = "QS. Al-Kahfi ayat 1–10",
                memorizationType = "Tahsin",
                status = "Lancar",
                notes = "Tajwid ghunnah dan idgham sudah tepat",
                teacherId = teacher.id,
                teacherName = teacher.name
            )
        }
        return samples
    }

    fun buildInitialMeetings(): List<MeetingEntity> {
        val today = TimeUtils.todayWib()
        return listOf(
            MeetingEntity(
                title = "Rapat Evaluasi KBM & Pembiasaan ISMUBA Bulanan",
                dateIso = today.toString(),
                timeHm = "13:30",
                location = "Ruang Guru SMP Muhammadiyah 1 Kota Cirebon",
                agenda = "Evaluasi absensi guru & siswa, capaian tahfidz pekanan, dan persiapan UTS.",
                createdBy = "Ikhwan Maulana, S.Pd"
            )
        )
    }

    fun buildInitialPayrolls(teachers: List<TeacherEntity>): List<PayrollEntity> {
        val period = YearMonth.from(TimeUtils.todayWib()).toString()
        val admin = teachers.firstOrNull { it.role == UserRole.ADMIN_PENGGAJIAN }?.name ?: "Siti Yuliawati, S.Pd"
        return teachers.take(3).mapIndexed { idx, t ->
            val base = 2_800_000L + (idx * 250_000L)
            val allow = 550_000L
            val deduct = if (idx == 1) 100_000L else 0L
            PayrollEntity(
                teacherId = t.id,
                teacherName = t.name,
                periodMonth = period,
                baseSalary = base,
                allowance = allow,
                deduction = deduct,
                netSalary = base + allow - deduct,
                note = "Slip gaji periode ${TimeUtils.formatMonthYear(period)}",
                published = true,
                updatedBy = admin,
                updatedAtIso = TimeUtils.todayIso()
            )
        }
    }

    fun buildInitialStudentAttendance(students: List<StudentEntity>): List<StudentAttendanceEntity> {
        val today = TimeUtils.todayWib()
        val days = TimeUtils.getWeekMondayToFriday(today).filter { !it.isAfter(today) }
        val effectiveDays = if (days.isEmpty()) listOf(today.minusDays(1)) else days
        val list = mutableListOf<StudentAttendanceEntity>()
        effectiveDays.forEachIndexed { dIdx, date ->
            students.forEachIndexed { sIdx, s ->
                val status = when {
                    sIdx % 19 == 3 && dIdx == 0 -> "IZIN"
                    sIdx % 23 == 5 && dIdx == 0 -> "SAKIT"
                    sIdx == 2 && dIdx == 0 -> "ALPA"
                    else -> "HADIR"
                }
                list += StudentAttendanceEntity(
                    studentId = s.id,
                    studentName = s.name,
                    grade = s.grade,
                    dateIso = date.toString(),
                    status = status,
                    recordedBy = "Fagin Zaedan Yasfi, S.Pd"
                )
            }
        }
        return list
    }
}
