package id.or.ciko.muhammadiyah.muh1bahagia.data.repository

import id.or.ciko.muhammadiyah.muh1bahagia.data.local.AppDatabase
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.AttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.LeaveRequestEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.MeetingAttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.MeetingEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.NewsEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.ParentSummonLetterEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.PayrollEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.PointLogEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.PreferencesManager
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.SchoolConfigEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.SessionPrefs
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentAttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentExitPermitEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentViolationEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TahsinTahfidzEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TeacherEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.UserRole
import id.or.ciko.muhammadiyah.muh1bahagia.helper.PasswordHasher
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class Muh1Repository(
    private val db: AppDatabase,
    val prefs: PreferencesManager
) {
    val sessionPrefs: Flow<SessionPrefs> = prefs.prefsFlow
    val teachersFlow: Flow<List<TeacherEntity>> = db.teacherDao().observeAll()
    val studentsFlow: Flow<List<StudentEntity>> = db.studentDao().observeAll()
    val schoolConfigFlow: Flow<SchoolConfigEntity> =
        db.schoolConfigDao().observeConfig().map { it ?: SchoolConfigEntity() }

    val attendancesFlow: Flow<List<AttendanceEntity>> = db.attendanceDao().observeAll()
    val pointLogsFlow: Flow<List<PointLogEntity>> = db.pointLogDao().observeAll()
    val leaveRequestsFlow: Flow<List<LeaveRequestEntity>> = db.leaveRequestDao().observeAll()
    val meetingsFlow: Flow<List<MeetingEntity>> = db.meetingDao().observeMeetings()
    val meetingAttendancesFlow: Flow<List<MeetingAttendanceEntity>> = db.meetingDao().observeAllAttendances()
    val payrollsFlow: Flow<List<PayrollEntity>> = db.payrollDao().observeAll()
    val tahsinFlow: Flow<List<TahsinTahfidzEntity>> = db.tahsinTahfidzDao().observeAll()
    val studentAttendancesFlow: Flow<List<StudentAttendanceEntity>> = db.studentAttendanceDao().observeAll()
    val violationsFlow: Flow<List<StudentViolationEntity>> = db.studentViolationDao().observeAll()
    val exitPermitsFlow: Flow<List<StudentExitPermitEntity>> = db.studentExitPermitDao().observeAll()
    val summonLettersFlow: Flow<List<ParentSummonLetterEntity>> = db.parentSummonLetterDao().observeAll()
    val newsFlow: Flow<List<NewsEntity>> = db.newsDao().observeAll()

    suspend fun ensureSeeded() {
        db.ensureSeeded()
    }

    suspend fun getTeacherById(id: Long): TeacherEntity? = db.teacherDao().getById(id)

    suspend fun getSchoolConfig(): SchoolConfigEntity = db.schoolConfigDao().getConfig() ?: SchoolConfigEntity()

    suspend fun verifyTeacherLogin(teacherId: Long, password: String): Result<TeacherEntity> {
        val teacher = db.teacherDao().getById(teacherId)
            ?: return Result.failure(IllegalArgumentException("Akun guru tidak ditemukan."))
        val valid = PasswordHasher.verify(password, teacher.passwordSalt, teacher.passwordHash)
        return if (valid) {
            Result.success(teacher)
        } else {
            Result.failure(IllegalArgumentException("Password salah. Gunakan password aktif atau password awal MUH1bahagia."))
        }
    }

    suspend fun changePassword(teacherId: Long, newPassword: String): Result<TeacherEntity> {
        if (newPassword.length < 8) {
            return Result.failure(IllegalArgumentException("Password baru minimal 8 karakter."))
        }
        val teacher = db.teacherDao().getById(teacherId)
            ?: return Result.failure(IllegalArgumentException("Akun tidak ditemukan."))
        val newSalt = PasswordHasher.generateSalt()
        val newHash = PasswordHasher.hash(newPassword, newSalt)
        val updated = teacher.copy(
            passwordSalt = newSalt,
            passwordHash = newHash,
            mustChangePassword = false
        )
        db.teacherDao().update(updated)
        prefs.saveLoginSession(updated.id, updated.biometricEnabled)
        return Result.success(updated)
    }

    suspend fun setBiometricEnabled(teacherId: Long, enabled: Boolean) {
        val teacher = db.teacherDao().getById(teacherId) ?: return
        db.teacherDao().update(teacher.copy(biometricEnabled = enabled))
        prefs.setBiometricEnabled(enabled)
    }

    suspend fun updateSchoolConfig(actor: TeacherEntity, config: SchoolConfigEntity): Result<Unit> {
        if (actor.role != UserRole.KEPALA_SEKOLAH) {
            return Result.failure(SecurityException("Hanya Kepala Sekolah yang dapat mengubah konfigurasi sekolah."))
        }
        db.schoolConfigDao().upsert(config.copy(id = 1))
        return Result.success(Unit)
    }

    // ABSENSI GURU
    suspend fun getTodayAttendance(teacherId: Long, dateIso: String = TimeUtils.todayIso()): AttendanceEntity? {
        return db.attendanceDao().getByTeacherAndDate(teacherId, dateIso)
    }

    suspend fun recordCheckIn(
        teacher: TeacherEntity,
        lateReason: String?,
        latitude: Double,
        longitude: Double,
        distanceMeters: Double,
        isTestingBypass: Boolean
    ): Result<AttendanceEntity> {
        val todayIso = TimeUtils.todayIso()
        val existing = db.attendanceDao().getByTeacherAndDate(teacher.id, todayIso)
        if (existing?.checkInTime != null) {
            return Result.failure(IllegalStateException("Anda sudah melakukan absen masuk hari ini."))
        }
        val cfg = getSchoolConfig()
        val nowTime = TimeUtils.currentTimeWib()
        val nowHm = nowTime.format(TimeUtils.TIME_HM)
        val lateLimit = runCatching { java.time.LocalTime.parse(cfg.lateAfterTime) }
            .getOrDefault(java.time.LocalTime.of(7, 15))
        val isLate = nowTime.isAfter(lateLimit)

        if (isLate && lateReason.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Karena terlambat, kolom Alasan Terlambat wajib diisi."))
        }

        val points = if (isLate) -5 else 10
        val status = if (isLate) "TERLAMBAT" else "TEPAT_WAKTU"
        val entity = AttendanceEntity(
            teacherId = teacher.id,
            teacherName = teacher.name,
            dateIso = todayIso,
            checkInTime = nowHm,
            checkOutTime = null,
            status = status,
            lateReason = if (isLate) lateReason?.trim() else null,
            pointsEarned = points,
            latitude = latitude,
            longitude = longitude,
            distanceMeters = distanceMeters,
            isTestingBypass = isTestingBypass
        )
        val id = db.attendanceDao().insert(entity)
        db.pointLogDao().insert(
            PointLogEntity(
                teacherId = teacher.id,
                teacherName = teacher.name,
                dateIso = todayIso,
                timeHm = nowHm,
                pointsDelta = points,
                category = status,
                description = if (isLate) "Terlambat masuk: ${lateReason?.trim()}" else "Absen masuk tepat waktu"
            )
        )
        return Result.success(entity.copy(id = id))
    }

    suspend fun recordCheckOut(teacher: TeacherEntity): Result<AttendanceEntity> {
        val todayIso = TimeUtils.todayIso()
        val existing = db.attendanceDao().getByTeacherAndDate(teacher.id, todayIso)
            ?: return Result.failure(IllegalStateException("Belum ada absen masuk hari ini."))
        if (existing.checkOutTime != null) {
            return Result.failure(IllegalStateException("Anda sudah melakukan absen pulang hari ini."))
        }
        val cfg = getSchoolConfig()
        val nowTime = TimeUtils.currentTimeWib()
        val earlyLimit = runCatching { java.time.LocalTime.parse(cfg.earlyLeaveBeforeTime) }
            .getOrDefault(java.time.LocalTime.of(14, 0))
        val newStatus = if (existing.status == "TERLAMBAT") {
            "TERLAMBAT"
        } else if (nowTime.isBefore(earlyLimit)) {
            "PULANG_CEPAT"
        } else {
            existing.status
        }
        val updated = existing.copy(
            checkOutTime = nowTime.format(TimeUtils.TIME_HM),
            status = newStatus
        )
        db.attendanceDao().update(updated)
        return Result.success(updated)
    }

    // IZIN KERJA
    suspend fun submitLeaveRequest(request: LeaveRequestEntity): Result<Long> {
        if (request.reason.isBlank()) {
            return Result.failure(IllegalArgumentException("Alasan izin wajib diisi."))
        }
        if (request.evidencePath.isBlank()) {
            return Result.failure(IllegalArgumentException("Foto bukti izin wajib dilampirkan."))
        }
        return Result.success(db.leaveRequestDao().insert(request))
    }

    suspend fun reviewLeaveRequest(
        actor: TeacherEntity,
        request: LeaveRequestEntity,
        approve: Boolean
    ): Result<Unit> {
        if (actor.role != UserRole.KEPALA_SEKOLAH) {
            return Result.failure(SecurityException("Hanya Kepala Sekolah yang dapat menyetujui/menolak izin."))
        }
        db.leaveRequestDao().update(
            request.copy(
                status = if (approve) "DISETUJUI" else "DITOLAK",
                reviewedBy = actor.name
            )
        )
        return Result.success(Unit)
    }

    // RAPAT
    suspend fun createMeeting(actor: TeacherEntity, meeting: MeetingEntity): Result<Long> {
        if (actor.role != UserRole.KEPALA_SEKOLAH) {
            return Result.failure(SecurityException("Hanya Kepala Sekolah yang dapat membuat sesi rapat."))
        }
        return Result.success(db.meetingDao().insertMeeting(meeting))
    }

    suspend fun checkInMeeting(meetingId: Long, teacher: TeacherEntity, note: String = "Hadir"): Result<Unit> {
        val ts = "${TimeUtils.todayIso()} ${TimeUtils.currentTimeHm()} WIB"
        db.meetingDao().insertAttendance(
            MeetingAttendanceEntity(
                meetingId = meetingId,
                teacherId = teacher.id,
                teacherName = teacher.name,
                timestamp = ts,
                note = note.ifBlank { "Hadir" }
            )
        )
        return Result.success(Unit)
    }

    suspend fun getMeetingAttendees(meetingId: Long): List<MeetingAttendanceEntity> {
        return db.meetingDao().getAttendanceForMeeting(meetingId)
    }

    // PENGGAJIAN — STRICT RBAC ENFORCEMENT!
    suspend fun upsertPayroll(actor: TeacherEntity, payroll: PayrollEntity): Result<Long> {
        if (actor.role != UserRole.ADMIN_PENGGAJIAN) {
            return Result.failure(
                SecurityException("Akses ditolak. Hanya Siti Yuliawati, S.Pd (Admin Penggajian) yang berhak menginput atau mengubah data gaji.")
            )
        }
        val net = payroll.baseSalary + payroll.allowance - payroll.deduction
        return Result.success(
            db.payrollDao().upsert(
                payroll.copy(
                    netSalary = net,
                    updatedBy = actor.name,
                    updatedAtIso = TimeUtils.todayIso()
                )
            )
        )
    }

    suspend fun deletePayroll(actor: TeacherEntity, payroll: PayrollEntity): Result<Unit> {
        if (actor.role != UserRole.ADMIN_PENGGAJIAN) {
            return Result.failure(
                SecurityException("Akses ditolak. Hanya Admin Penggajian yang berhak menghapus data gaji.")
            )
        }
        db.payrollDao().delete(payroll)
        return Result.success(Unit)
    }

    fun canViewPayroll(actor: TeacherEntity, payroll: PayrollEntity): Boolean {
        return actor.role == UserRole.ADMIN_PENGGAJIAN || payroll.teacherId == actor.id
    }

    // BERITA
    suspend fun saveNews(actor: TeacherEntity, news: NewsEntity): Result<Long> {
        if (actor.role != UserRole.KEPALA_SEKOLAH) {
            return Result.failure(SecurityException("Hanya Kepala Sekolah yang dapat mengelola berita."))
        }
        return Result.success(db.newsDao().insert(news))
    }

    suspend fun deleteNews(actor: TeacherEntity, news: NewsEntity): Result<Unit> {
        if (actor.role != UserRole.KEPALA_SEKOLAH) {
            return Result.failure(SecurityException("Hanya Kepala Sekolah yang dapat menghapus berita."))
        }
        db.newsDao().delete(news)
        return Result.success(Unit)
    }

    // TAHSIN & TAHFIDZ
    suspend fun saveTahsinRecord(entity: TahsinTahfidzEntity): Long = db.tahsinTahfidzDao().insert(entity)
    suspend fun deleteTahsinRecord(entity: TahsinTahfidzEntity) = db.tahsinTahfidzDao().delete(entity)
    suspend fun getTahsinInRange(start: String, end: String): List<TahsinTahfidzEntity> =
        db.tahsinTahfidzDao().getInRange(start, end)

    // ABSENSI SISWA
    suspend fun saveStudentAttendances(items: List<StudentAttendanceEntity>) =
        db.studentAttendanceDao().upsertAll(items)

    suspend fun saveSingleStudentAttendance(item: StudentAttendanceEntity) =
        db.studentAttendanceDao().upsert(item)

    suspend fun getStudentAttendancesInRange(start: String, end: String): List<StudentAttendanceEntity> =
        db.studentAttendanceDao().getInRange(start, end)

    suspend fun getStudentAttendancesByMonth(yearMonth: String): List<StudentAttendanceEntity> =
        db.studentAttendanceDao().getByMonthPrefix("$yearMonth%")

    // PELANGGARAN SISWA
    suspend fun saveViolation(entity: StudentViolationEntity): Long = db.studentViolationDao().insert(entity)
    suspend fun deleteViolation(entity: StudentViolationEntity) = db.studentViolationDao().delete(entity)
    suspend fun getViolationsByStudent(studentId: Long): List<StudentViolationEntity> =
        db.studentViolationDao().getByStudent(studentId)

    // IZIN KELUAR SISWA
    suspend fun saveExitPermit(entity: StudentExitPermitEntity): Long = db.studentExitPermitDao().insert(entity)
    suspend fun markStudentReturned(permit: StudentExitPermitEntity) {
        db.studentExitPermitDao().update(
            permit.copy(
                returnTimeHm = TimeUtils.currentTimeHm(),
                status = "SUDAH_KEMBALI"
            )
        )
    }
    suspend fun markStudentWentHome(permit: StudentExitPermitEntity) {
        db.studentExitPermitDao().update(
            permit.copy(
                returnTimeHm = TimeUtils.currentTimeHm(),
                status = "IZIN_PULANG"
            )
        )
    }
    suspend fun getExitPermitsByMonth(yearMonth: String): List<StudentExitPermitEntity> =
        db.studentExitPermitDao().getByMonthPrefix("$yearMonth%")

    // SURAT PEMANGGILAN
    suspend fun nextLetterNumber(prefix: String = "SP"): String {
        val count = db.parentSummonLetterDao().count() + 1
        val now = TimeUtils.todayWib()
        return "${count.toString().padStart(3, '0')}/$prefix/SMPM1/${now.monthValue.toString().padStart(2, '0')}/${now.year}"
    }

    suspend fun saveSummonLetter(entity: ParentSummonLetterEntity): Long =
        db.parentSummonLetterDao().insert(entity)
}
