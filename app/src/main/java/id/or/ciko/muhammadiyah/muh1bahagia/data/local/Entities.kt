package id.or.ciko.muhammadiyah.muh1bahagia.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object UserRole {
    const val GURU = "GURU"
    const val KEPALA_SEKOLAH = "KEPALA_SEKOLAH"
    const val ADMIN_PENGGAJIAN = "ADMIN_PENGGAJIAN"
}

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String,
    val nipOrNbm: String,
    val subject: String,
    val phone: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val mustChangePassword: Boolean = true,
    val biometricEnabled: Boolean = false
)

@Entity(
    tableName = "students",
    indices = [Index(value = ["grade", "name"])]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val grade: Int, // 7, 8, or 9
    val nis: String,
    val parentName: String = "Orang Tua / Wali Murid",
    val parentPhone: String = ""
)

@Entity(tableName = "school_config")
data class SchoolConfigEntity(
    @PrimaryKey val id: Int = 1,
    val schoolName: String = "SMP Muhammadiyah 1 Kota Cirebon",
    val latitude: Double = -6.716102,
    val longitude: Double = 108.556718,
    val radiusMeters: Double = 100.0,
    val openTime: String = "06:45",
    val lateAfterTime: String = "07:15",
    val earlyLeaveBeforeTime: String = "14:00",
    val closeTime: String = "16:00",
    val hijriOffsetDays: Int = 0,
    val subuhOffsetMin: Int = 2,
    val dzuhurOffsetMin: Int = 2,
    val asharOffsetMin: Int = 2,
    val maghribOffsetMin: Int = 2,
    val isyaOffsetMin: Int = 2
)

@Entity(
    tableName = "teacher_attendances",
    indices = [Index(value = ["teacherId", "dateIso"])]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teacherId: Long,
    val teacherName: String,
    val dateIso: String,
    val checkInTime: String? = null,
    val checkOutTime: String? = null,
    val status: String, // TEPAT_WAKTU, TERLAMBAT, PULANG_CEPAT
    val lateReason: String? = null,
    val pointsEarned: Int = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val distanceMeters: Double = 0.0,
    val isTestingBypass: Boolean = false
)

@Entity(tableName = "point_logs")
data class PointLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teacherId: Long,
    val teacherName: String,
    val dateIso: String,
    val timeHm: String,
    val pointsDelta: Int,
    val category: String,
    val description: String
)

@Entity(tableName = "leave_requests")
data class LeaveRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teacherId: Long,
    val teacherName: String,
    val leaveType: String, // JAM or HARIAN
    val startDateIso: String,
    val endDateIso: String,
    val startTimeHm: String? = null,
    val endTimeHm: String? = null,
    val reason: String,
    val evidencePath: String,
    val status: String = "MENUNGGU", // MENUNGGU, DISETUJUI, DITOLAK
    val reviewedBy: String? = null,
    val createdAtIso: String
)

@Entity(tableName = "meetings")
data class MeetingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateIso: String,
    val timeHm: String,
    val location: String,
    val agenda: String,
    val createdBy: String
)

@Entity(
    tableName = "meeting_attendances",
    indices = [Index(value = ["meetingId", "teacherId"], unique = true)]
)
data class MeetingAttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val meetingId: Long,
    val teacherId: Long,
    val teacherName: String,
    val timestamp: String,
    val note: String = "Hadir"
)

@Entity(
    tableName = "payrolls",
    indices = [Index(value = ["teacherId", "periodMonth"], unique = true)]
)
data class PayrollEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teacherId: Long,
    val teacherName: String,
    val periodMonth: String, // YYYY-MM
    val baseSalary: Long,
    val allowance: Long,
    val deduction: Long,
    val netSalary: Long,
    val note: String = "",
    val published: Boolean = true,
    val updatedBy: String,
    val updatedAtIso: String
)

@Entity(
    tableName = "tahsin_tahfidz",
    indices = [Index(value = ["dateIso", "grade"])]
)
data class TahsinTahfidzEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val grade: Int,
    val dateIso: String,
    val category: String, // TAHFIDZ or TAHSIN
    val surahOrBook: String, // Nama surah or Iqro 1-6 / Al-Qur'an
    val detailRange: String, // Ayat 1-10 or Hal 12 baris 3
    val memorizationType: String, // Hafalan Baru / Murojaah / Tahsin
    val status: String, // Lancar / Kurang Lancar / Mengulang
    val notes: String,
    val teacherId: Long,
    val teacherName: String
)

@Entity(
    tableName = "student_attendances",
    indices = [Index(value = ["studentId", "dateIso"], unique = true)]
)
data class StudentAttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val grade: Int,
    val dateIso: String,
    val status: String, // HADIR, IZIN, SAKIT, ALPA
    val recordedBy: String
)

@Entity(
    tableName = "student_violations",
    indices = [Index(value = ["studentId", "dateIso"])]
)
data class StudentViolationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val grade: Int,
    val dayName: String,
    val dateIso: String,
    val monthName: String,
    val violationType: String,
    val chronology: String,
    val photoPath: String? = null,
    val reportedById: Long,
    val reportedByName: String
)

@Entity(
    tableName = "student_exit_permits",
    indices = [Index(value = ["dateIso", "studentId"])]
)
data class StudentExitPermitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val grade: Int,
    val dateIso: String,
    val reason: String,
    val guardianName: String = "",
    val exitTimeHm: String,
    val returnTimeHm: String? = null,
    val status: String, // SEDANG_DI_LUAR, SUDAH_KEMBALI, IZIN_PULANG
    val grantedById: Long,
    val grantedByName: String
)

@Entity(tableName = "parent_summon_letters")
data class ParentSummonLetterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val letterNumber: String,
    val studentId: Long,
    val studentName: String,
    val grade: Int,
    val letterType: String, // ABSENSI_80 or PELANGGARAN_5
    val summary: String,
    val summonDate: String,
    val summonTime: String,
    val pdfPath: String,
    val createdAtIso: String
)

@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Muhammadiyah, Hari Besar Islam, Info Sekolah
    val summary: String,
    val content: String,
    val dateIso: String,
    val author: String
)

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val number: Int,
    val nameArabic: String,
    val nameLatin: String,
    val translationId: String,
    val revelationPlace: String,
    val numberOfAyahs: Int,
    val detailJson: String = ""
)
