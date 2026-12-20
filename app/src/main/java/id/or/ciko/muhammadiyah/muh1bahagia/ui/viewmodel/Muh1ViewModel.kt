package id.or.ciko.muhammadiyah.muh1bahagia.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.AttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.LeaveRequestEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.MeetingAttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.MeetingEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.NewsEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.ParentSummonLetterEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.PayrollEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.PointLogEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.SchoolConfigEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.SessionPrefs
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentAttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentExitPermitEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentViolationEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TahsinTahfidzEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TeacherEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.UserRole
import id.or.ciko.muhammadiyah.muh1bahagia.data.repository.AyahItem
import id.or.ciko.muhammadiyah.muh1bahagia.data.repository.Muh1Repository
import id.or.ciko.muhammadiyah.muh1bahagia.data.repository.QuranRepository
import id.or.ciko.muhammadiyah.muh1bahagia.data.repository.SurahSummary
import id.or.ciko.muhammadiyah.muh1bahagia.helper.LocationCheckResult
import id.or.ciko.muhammadiyah.muh1bahagia.helper.LocationHelper
import id.or.ciko.muhammadiyah.muh1bahagia.helper.MonthlyStudentStat
import id.or.ciko.muhammadiyah.muh1bahagia.helper.PdfGenerator
import id.or.ciko.muhammadiyah.muh1bahagia.helper.PdfShareHelper
import id.or.ciko.muhammadiyah.muh1bahagia.helper.PrayerAlarmScheduler
import id.or.ciko.muhammadiyah.muh1bahagia.helper.PrayerTimeCalculator
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

data class AuthUiState(
    val isReady: Boolean = false,
    val currentUser: TeacherEntity? = null,
    val lastTeacher: TeacherEntity? = null,
    val mustShowChangePassword: Boolean = false,
    val loginError: String? = null
)

data class QuranUiState(
    val isLoadingList: Boolean = false,
    val isLoadingDetail: Boolean = false,
    val surahs: List<SurahSummary> = emptyList(),
    val selectedSurah: SurahSummary? = null,
    val ayahs: List<AyahItem> = emptyList(),
    val errorMessage: String? = null
)

class Muh1ViewModel(
    val repository: Muh1Repository,
    val quranRepository: QuranRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    val teachers: StateFlow<List<TeacherEntity>> = repository.teachersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val students: StateFlow<List<StudentEntity>> = repository.studentsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schoolConfig: StateFlow<SchoolConfigEntity> = repository.schoolConfigFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SchoolConfigEntity())

    val sessionPrefs: StateFlow<SessionPrefs> = repository.sessionPrefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionPrefs())

    val attendances: StateFlow<List<AttendanceEntity>> = repository.attendancesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pointLogs: StateFlow<List<PointLogEntity>> = repository.pointLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaveRequests: StateFlow<List<LeaveRequestEntity>> = repository.leaveRequestsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val meetings: StateFlow<List<MeetingEntity>> = repository.meetingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val meetingAttendances: StateFlow<List<MeetingAttendanceEntity>> = repository.meetingAttendancesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payrolls: StateFlow<List<PayrollEntity>> = repository.payrollsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tahsinRecords: StateFlow<List<TahsinTahfidzEntity>> = repository.tahsinFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studentAttendances: StateFlow<List<StudentAttendanceEntity>> = repository.studentAttendancesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val violations: StateFlow<List<StudentViolationEntity>> = repository.violationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exitPermits: StateFlow<List<StudentExitPermitEntity>> = repository.exitPermitsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summonLetters: StateFlow<List<ParentSummonLetterEntity>> = repository.summonLettersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val newsList: StateFlow<List<NewsEntity>> = repository.newsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _pendingChangePassword = MutableStateFlow(false)
    private val _loginError = MutableStateFlow<String?>(null)

    val authState: StateFlow<AuthUiState> = combine(
        teachers,
        sessionPrefs,
        _pendingChangePassword,
        _loginError
    ) { teacherList, prefs, pendingPwd, err ->
        val current = teacherList.firstOrNull { it.id == prefs.loggedInTeacherId }
        val last = teacherList.firstOrNull { it.id == prefs.lastTeacherId }
        AuthUiState(
            isReady = teacherList.isNotEmpty(),
            currentUser = current,
            lastTeacher = last,
            mustShowChangePassword = pendingPwd || (current?.mustChangePassword == true),
            loginError = err
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AuthUiState())

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _showLateHadithDialog = MutableStateFlow(false)
    val showLateHadithDialog: StateFlow<Boolean> = _showLateHadithDialog.asStateFlow()

    private val _locationResult = MutableStateFlow(LocationCheckResult())
    val locationResult: StateFlow<LocationCheckResult> = _locationResult.asStateFlow()

    private val _isCheckingLocation = MutableStateFlow(false)
    val isCheckingLocation: StateFlow<Boolean> = _isCheckingLocation.asStateFlow()

    private val _quranState = MutableStateFlow(QuranUiState())
    val quranState: StateFlow<QuranUiState> = _quranState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun notify(message: String) {
        _toastMessage.value = message
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun dismissLateHadithDialog() {
        _showLateHadithDialog.value = false
    }

    // AUTH
    fun loginWithPassword(teacherId: Long, password: String) {
        viewModelScope.launch {
            _loginError.value = null
            repository.verifyTeacherLogin(teacherId, password)
                .onSuccess { teacher ->
                    repository.prefs.saveLoginSession(teacher.id, teacher.biometricEnabled)
                    _pendingChangePassword.value = teacher.mustChangePassword
                }
                .onFailure { err ->
                    _loginError.value = err.message ?: "Login gagal."
                }
        }
    }

    fun completeBiometricLogin(teacherId: Long) {
        viewModelScope.launch {
            val teacher = repository.getTeacherById(teacherId)
            if (teacher != null) {
                repository.prefs.saveLoginSession(teacher.id, teacher.biometricEnabled)
                _pendingChangePassword.value = teacher.mustChangePassword
            }
        }
    }

    fun changePassword(newPassword: String, onDone: (Boolean) -> Unit = {}) {
        val user = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.changePassword(user.id, newPassword)
                .onSuccess {
                    _pendingChangePassword.value = false
                    notify("Password berhasil diperbarui.")
                    onDone(true)
                }
                .onFailure {
                    notify(it.message ?: "Gagal mengubah password.")
                    onDone(false)
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _pendingChangePassword.value = false
            repository.prefs.clearLoginSessionKeepLast()
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        val user = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.setBiometricEnabled(user.id, enabled)
            notify(if (enabled) "Login biometrik & kunci layar aktif." else "Login biometrik dinonaktifkan.")
        }
    }

    fun toggleTestingBypass(enabled: Boolean) {
        viewModelScope.launch {
            repository.prefs.setTestingBypass(enabled)
        }
    }

    // LOCATION & ATTENDANCE
    fun refreshLocation() {
        viewModelScope.launch {
            _isCheckingLocation.value = true
            val cfg = schoolConfig.value
            val loc = locationHelper.getCurrentLocation()
            _locationResult.value = if (loc != null) {
                locationHelper.checkAgainstSchool(loc, cfg.latitude, cfg.longitude, cfg.radiusMeters)
            } else {
                LocationCheckResult(errorMessage = "Tidak dapat mengambil lokasi GPS. Pastikan GPS aktif.")
            }
            _isCheckingLocation.value = false
        }
    }

    fun checkIn(lateReason: String?) {
        val user = authState.value.currentUser ?: return
        val bypass = sessionPrefs.value.testingBypassEnabled
        val locRes = _locationResult.value
        val cfg = schoolConfig.value
        viewModelScope.launch {
            if (!bypass) {
                if (!TimeUtils.isSchoolDay()) {
                    notify("Hari Libur Operasional Sekolah (Sabtu/Ahad).")
                    return@launch
                }
                if (!TimeUtils.isWithinOperationalHours(openTimeStr = cfg.openTime, closeTimeStr = cfg.closeTime)) {
                    notify("Di luar jam operasional absen (${cfg.openTime}–${cfg.closeTime} WIB).")
                    return@launch
                }
                if (locRes.isMockLocation) {
                    notify("Fake GPS terdeteksi! Absensi ditolak.")
                    return@launch
                }
                if (!locRes.isInsideRadius) {
                    notify("Anda berada di luar radius ${cfg.radiusMeters.toInt()} m sekolah.")
                    return@launch
                }
            }
            repository.recordCheckIn(
                teacher = user,
                lateReason = lateReason,
                latitude = if (bypass && locRes.latitude == 0.0) cfg.latitude else locRes.latitude,
                longitude = if (bypass && locRes.longitude == 0.0) cfg.longitude else locRes.longitude,
                distanceMeters = if (bypass && locRes.distanceMeters > 100000) 0.0 else locRes.distanceMeters,
                isTestingBypass = bypass
            ).onSuccess { att ->
                if (att.status == "TERLAMBAT") {
                    _showLateHadithDialog.value = true
                    notify("Absen masuk terlambat tercatat (-5 poin).")
                } else {
                    notify("Alhamdulillah! Absen masuk tepat waktu (+10 poin).")
                }
            }.onFailure {
                notify(it.message ?: "Gagal menyimpan absen masuk.")
            }
        }
    }

    fun checkOut() {
        val user = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.recordCheckOut(user)
                .onSuccess { notify("Absen pulang tercatat pukul ${it.checkOutTime} WIB.") }
                .onFailure { notify(it.message ?: "Gagal mencatat absen pulang.") }
        }
    }

    // SCHOOL CONFIG (PRINCIPAL ONLY)
    fun saveSchoolConfig(config: SchoolConfigEntity) {
        val user = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.updateSchoolConfig(user, config)
                .onSuccess { notify("Pengaturan sekolah berhasil disimpan.") }
                .onFailure { notify(it.message ?: "Akses ditolak.") }
        }
    }

    // PRAYER ALARM
    fun togglePrayerAlarm(context: Context, prayerName: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.prefs.setPrayerAlarm(prayerName, enabled)
            val cfg = schoolConfig.value
            val schedule = PrayerTimeCalculator.calculate(
                latitude = cfg.latitude,
                longitude = cfg.longitude,
                subuhOffsetMin = cfg.subuhOffsetMin,
                dzuhurOffsetMin = cfg.dzuhurOffsetMin,
                asharOffsetMin = cfg.asharOffsetMin,
                maghribOffsetMin = cfg.maghribOffsetMin,
                isyaOffsetMin = cfg.isyaOffsetMin
            )
            val time = schedule.toOrderedEntries().firstOrNull {
                it.first.equals(prayerName, ignoreCase = true)
            }?.second
            if (enabled && time != null) {
                PrayerAlarmScheduler.schedulePrayer(context, prayerName, time)
                notify("Alarm $prayerName diaktifkan (${time.format(TimeUtils.TIME_HM)} WIB).")
            } else {
                PrayerAlarmScheduler.cancelPrayer(context, prayerName)
                notify("Alarm $prayerName dinonaktifkan.")
            }
        }
    }

    // QURAN
    fun loadSurahList() {
        if (_quranState.value.surahs.isNotEmpty() || _quranState.value.isLoadingList) return
        viewModelScope.launch {
            _quranState.update { it.copy(isLoadingList = true, errorMessage = null) }
            quranRepository.fetchSurahList()
                .onSuccess { list ->
                    _quranState.update { it.copy(isLoadingList = false, surahs = list) }
                }
                .onFailure { err ->
                    _quranState.update { it.copy(isLoadingList = false, errorMessage = err.message) }
                }
        }
    }

    fun openSurah(surah: SurahSummary) {
        viewModelScope.launch {
            _quranState.update {
                it.copy(isLoadingDetail = true, selectedSurah = surah, ayahs = emptyList(), errorMessage = null)
            }
            quranRepository.fetchSurahDetail(surah.number)
                .onSuccess { ayahs ->
                    _quranState.update { it.copy(isLoadingDetail = false, ayahs = ayahs) }
                }
                .onFailure { err ->
                    _quranState.update { it.copy(isLoadingDetail = false, errorMessage = err.message) }
                }
        }
    }

    fun closeSurahDetail() {
        _quranState.update { it.copy(selectedSurah = null, ayahs = emptyList(), errorMessage = null) }
    }

    fun bookmarkAyah(surah: SurahSummary, ayahNumber: Int) {
        viewModelScope.launch {
            repository.prefs.saveQuranBookmark(surah.number, surah.nameLatin, ayahNumber)
            notify("Bookmark disimpan: QS. ${surah.nameLatin} ayat $ayahNumber.")
        }
    }

    // LEAVE REQUESTS
    fun submitLeaveRequest(
        leaveType: String,
        startDateIso: String,
        endDateIso: String,
        startTimeHm: String?,
        endTimeHm: String?,
        reason: String,
        evidencePath: String
    ) {
        val user = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.submitLeaveRequest(
                LeaveRequestEntity(
                    teacherId = user.id,
                    teacherName = user.name,
                    leaveType = leaveType,
                    startDateIso = startDateIso,
                    endDateIso = endDateIso,
                    startTimeHm = startTimeHm,
                    endTimeHm = endTimeHm,
                    reason = reason.trim(),
                    evidencePath = evidencePath,
                    createdAtIso = TimeUtils.todayIso()
                )
            ).onSuccess { notify("Pengajuan izin berhasil dikirim.") }
                .onFailure { notify(it.message ?: "Gagal mengirim izin.") }
        }
    }

    fun reviewLeave(request: LeaveRequestEntity, approve: Boolean) {
        val user = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.reviewLeaveRequest(user, request, approve)
                .onSuccess { notify("Status izin diperbarui.") }
                .onFailure { notify(it.message ?: "Akses ditolak.") }
        }
    }

    // MEETINGS
    fun createMeeting(title: String, dateIso: String, timeHm: String, location: String, agenda: String) {
        val user = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.createMeeting(
                user,
                MeetingEntity(
                    title = title.trim(),
                    dateIso = dateIso,
                    timeHm = timeHm,
                    location = location.trim(),
                    agenda = agenda.trim(),
                    createdBy = user.name
                )
            ).onSuccess { notify("Sesi rapat berhasil dibuat.") }
                .onFailure { notify(it.message ?: "Akses ditolak.") }
        }
    }

    fun attendMeeting(meetingId: Long) {
        val user = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.checkInMeeting(meetingId, user)
            notify("Kehadiran rapat berhasil dicatat.")
        }
    }

    // PAYROLL — STRICT RBAC!
    fun savePayroll(
        id: Long = 0,
        targetTeacher: TeacherEntity,
        periodMonth: String,
        baseSalary: Long,
        allowance: Long,
        deduction: Long,
        note: String,
        published: Boolean
    ) {
        val actor = authState.value.currentUser ?: return
        if (actor.role != UserRole.ADMIN_PENGGAJIAN) {
            notify("Akses ditolak. Hanya Siti Yuliawati, S.Pd yang berwenang mengelola gaji.")
            return
        }
        viewModelScope.launch {
            repository.upsertPayroll(
                actor,
                PayrollEntity(
                    id = id,
                    teacherId = targetTeacher.id,
                    teacherName = targetTeacher.name,
                    periodMonth = periodMonth,
                    baseSalary = baseSalary,
                    allowance = allowance,
                    deduction = deduction,
                    netSalary = baseSalary + allowance - deduction,
                    note = note.trim(),
                    published = published,
                    updatedBy = actor.name,
                    updatedAtIso = TimeUtils.todayIso()
                )
            ).onSuccess { notify("Data gaji ${targetTeacher.name} berhasil disimpan.") }
                .onFailure { notify(it.message ?: "Gagal menyimpan gaji.") }
        }
    }

    fun deletePayroll(payroll: PayrollEntity) {
        val actor = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.deletePayroll(actor, payroll)
                .onSuccess { notify("Data gaji berhasil dihapus.") }
                .onFailure { notify(it.message ?: "Akses ditolak.") }
        }
    }

    // NEWS
    fun saveNews(id: Long = 0, title: String, category: String, summary: String, content: String) {
        val actor = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.saveNews(
                actor,
                NewsEntity(
                    id = id,
                    title = title.trim(),
                    category = category,
                    summary = summary.trim(),
                    content = content.trim(),
                    dateIso = TimeUtils.todayIso(),
                    author = actor.name
                )
            ).onSuccess { notify("Berita berhasil disimpan.") }
                .onFailure { notify(it.message ?: "Akses ditolak.") }
        }
    }

    fun deleteNews(news: NewsEntity) {
        val actor = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.deleteNews(actor, news)
                .onSuccess { notify("Berita dihapus.") }
                .onFailure { notify(it.message ?: "Akses ditolak.") }
        }
    }

    // TAHSIN & TAHFIDZ
    fun saveTahsin(
        student: StudentEntity,
        dateIso: String,
        category: String,
        surahOrBook: String,
        detailRange: String,
        memorizationType: String,
        status: String,
        notes: String
    ) {
        val actor = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.saveTahsinRecord(
                TahsinTahfidzEntity(
                    studentId = student.id,
                    studentName = student.name,
                    grade = student.grade,
                    dateIso = dateIso,
                    category = category,
                    surahOrBook = surahOrBook,
                    detailRange = detailRange.trim(),
                    memorizationType = memorizationType,
                    status = status,
                    notes = notes.trim(),
                    teacherId = actor.id,
                    teacherName = actor.name
                )
            )
            notify("Setoran ${student.name} berhasil dicatat.")
        }
    }

    // STUDENT ATTENDANCE
    fun saveSingleStudentAttendance(student: StudentEntity, dateIso: String, status: String) {
        val actor = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.saveSingleStudentAttendance(
                StudentAttendanceEntity(
                    studentId = student.id,
                    studentName = student.name,
                    grade = student.grade,
                    dateIso = dateIso,
                    status = status,
                    recordedBy = actor.name
                )
            )
            notify("Absensi ${student.name} ($status) tersimpan.")
        }
    }

    fun saveBulkStudentAttendance(dateIso: String, items: List<Pair<StudentEntity, String>>) {
        val actor = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.saveStudentAttendances(
                items.map { (student, status) ->
                    StudentAttendanceEntity(
                        studentId = student.id,
                        studentName = student.name,
                        grade = student.grade,
                        dateIso = dateIso,
                        status = status,
                        recordedBy = actor.name
                    )
                }
            )
            notify("Absensi massal ${items.size} siswa tersimpan.")
        }
    }

    fun computeMonthlyStats(yearMonth: String): Triple<List<MonthlyStudentStat>, Double, Map<Int, Double>> {
        val allStudents = students.value
        val monthRecords = studentAttendances.value.filter { it.dateIso.startsWith(yearMonth) }
        val grouped = monthRecords.groupBy { it.studentId }
        val effectiveDays = TimeUtils.countEffectiveSchoolDaysInMonth(yearMonth)

        val stats = allStudents.map { student ->
            val recs = grouped[student.id].orEmpty()
            val h = recs.count { it.status == "HADIR" }
            val i = recs.count { it.status == "IZIN" }
            val s = recs.count { it.status == "SAKIT" }
            val a = recs.count { it.status == "ALPA" }
            val pct = (h.toDouble() / effectiveDays.toDouble()) * 100.0
            MonthlyStudentStat(student, h, i, s, a, effectiveDays, pct.coerceAtMost(100.0))
        }

        val overall = if (stats.isEmpty()) 0.0 else stats.map { it.percentage }.average()
        val classAvg = listOf(7, 8, 9).associateWith { g ->
            val gs = stats.filter { it.student.grade == g }
            if (gs.isEmpty()) 0.0 else gs.map { it.percentage }.average()
        }
        return Triple(stats, overall, classAvg)
    }

    // VIOLATIONS
    fun saveViolation(student: StudentEntity, type: String, chronology: String, photoPath: String?) {
        val actor = authState.value.currentUser ?: return
        val today = TimeUtils.todayWib()
        viewModelScope.launch {
            repository.saveViolation(
                StudentViolationEntity(
                    studentId = student.id,
                    studentName = student.name,
                    grade = student.grade,
                    dayName = TimeUtils.dayNameId(today),
                    dateIso = today.toString(),
                    monthName = TimeUtils.monthNameId(today.monthValue),
                    violationType = type,
                    chronology = chronology.trim(),
                    photoPath = photoPath,
                    reportedById = actor.id,
                    reportedByName = actor.name
                )
            )
            val total = repository.getViolationsByStudent(student.id).size
            if (total >= 5) {
                notify("PERINGATAN! ${student.name} mencapai $total/5 pelanggaran. Wajib cetak surat pemanggilan.")
            } else {
                notify("Pelanggaran ${student.name} dicatat ($total/5).")
            }
        }
    }

    // EXIT PERMITS
    fun saveExitPermit(student: StudentEntity, reason: String, guardianName: String) {
        val actor = authState.value.currentUser ?: return
        viewModelScope.launch {
            repository.saveExitPermit(
                StudentExitPermitEntity(
                    studentId = student.id,
                    studentName = student.name,
                    grade = student.grade,
                    dateIso = TimeUtils.todayIso(),
                    reason = reason.trim(),
                    guardianName = guardianName.trim(),
                    exitTimeHm = TimeUtils.currentTimeHm(),
                    returnTimeHm = null,
                    status = "SEDANG_DI_LUAR",
                    grantedById = actor.id,
                    grantedByName = actor.name
                )
            )
            notify("Izin keluar ${student.name} aktif.")
        }
    }

    fun markExitPermitReturned(permit: StudentExitPermitEntity) {
        viewModelScope.launch {
            repository.markStudentReturned(permit)
            notify("${permit.studentName} dicatat sudah kembali.")
        }
    }

    fun markExitPermitWentHome(permit: StudentExitPermitEntity) {
        viewModelScope.launch {
            repository.markStudentWentHome(permit)
            notify("${permit.studentName} dicatat izin pulang.")
        }
    }

    // PDF EXPORT HELPERS
    fun exportAndOpen(context: Context, generator: suspend () -> File) {
        viewModelScope.launch {
            runCatching { generator() }
                .onSuccess { file ->
                    notify("PDF berhasil dibuat: ${file.name}")
                    PdfShareHelper.openOrSharePdf(context, file, shareOnly = false)
                }
                .onFailure {
                    notify("Gagal membuat PDF: ${it.message}")
                }
        }
    }

    fun exportTahsinWeeklyPdf(context: Context, referenceDate: LocalDate = TimeUtils.todayWib()) {
        val week = TimeUtils.getWeekMondayToFriday(referenceDate)
        val start = week.first().toString()
        val end = week.last().toString()
        val label = "${TimeUtils.formatShortDate(start)} – ${TimeUtils.formatShortDate(end)}"
        exportAndOpen(context) {
            val recs = repository.getTahsinInRange(start, end)
            PdfGenerator.generateTahsinWeeklyPdf(context, label, recs)
        }
    }

    fun exportStudentWeeklyPdf(context: Context, referenceDate: LocalDate = TimeUtils.todayWib()) {
        val week = TimeUtils.getWeekMondayToFriday(referenceDate)
        val start = week.first().toString()
        val end = week.last().toString()
        val label = "${TimeUtils.formatShortDate(start)} – ${TimeUtils.formatShortDate(end)}"
        exportAndOpen(context) {
            val recs = repository.getStudentAttendancesInRange(start, end)
            PdfGenerator.generateStudentWeeklyAttendancePdf(context, label, week, students.value, recs)
        }
    }

    fun exportMonthlyStudentPdf(context: Context, yearMonth: String) {
        val (stats, overall, classAvg) = computeMonthlyStats(yearMonth)
        exportAndOpen(context) {
            PdfGenerator.generateMonthlyStudentAttendancePdf(
                context, TimeUtils.formatMonthYear(yearMonth), stats, overall, classAvg
            )
        }
    }

    fun exportSummonAttendancePdf(
        context: Context,
        student: StudentEntity,
        yearMonth: String,
        stat: MonthlyStudentStat,
        summonDate: String,
        summonTime: String
    ) {
        exportAndOpen(context) {
            val num = repository.nextLetterNumber("SP-ABS")
            val file = PdfGenerator.generateParentSummonAttendancePdf(
                context, num, student, TimeUtils.formatMonthYear(yearMonth), stat, summonDate, summonTime
            )
            repository.saveSummonLetter(
                ParentSummonLetterEntity(
                    letterNumber = num,
                    studentId = student.id,
                    studentName = student.name,
                    grade = student.grade,
                    letterType = "ABSENSI_80",
                    summary = "Kehadiran %.1f%% (< 80%%)".format(stat.percentage),
                    summonDate = summonDate,
                    summonTime = summonTime,
                    pdfPath = file.absolutePath,
                    createdAtIso = TimeUtils.todayIso()
                )
            )
            file
        }
    }

    fun exportSummonViolationPdf(
        context: Context,
        student: StudentEntity,
        summonDate: String,
        summonTime: String
    ) {
        exportAndOpen(context) {
            val list = repository.getViolationsByStudent(student.id)
            val num = repository.nextLetterNumber("SP-PEL")
            val file = PdfGenerator.generateParentSummonViolationPdf(
                context, num, student, list, summonDate, summonTime
            )
            repository.saveSummonLetter(
                ParentSummonLetterEntity(
                    letterNumber = num,
                    studentId = student.id,
                    studentName = student.name,
                    grade = student.grade,
                    letterType = "PELANGGARAN_5",
                    summary = "${list.size}/5 pelanggaran tata tertib",
                    summonDate = summonDate,
                    summonTime = summonTime,
                    pdfPath = file.absolutePath,
                    createdAtIso = TimeUtils.todayIso()
                )
            )
            file
        }
    }

    fun exportPayrollSlipPdf(context: Context, payroll: PayrollEntity) {
        val actor = authState.value.currentUser ?: return
        if (!repository.canViewPayroll(actor, payroll)) {
            notify("Akses ditolak. Anda hanya dapat mencetak slip gaji milik sendiri.")
            return
        }
        exportAndOpen(context) { PdfGenerator.generatePayrollSlipPdf(context, payroll) }
    }

    fun exportMeetingPdf(context: Context, meeting: MeetingEntity) {
        exportAndOpen(context) {
            val attendees = repository.getMeetingAttendees(meeting.id)
            PdfGenerator.generateMeetingAttendancePdf(context, meeting, attendees)
        }
    }

    fun exportTeacherAttendancePdf(context: Context, startDate: String, endDate: String, teacherOnly: Boolean) {
        val actor = authState.value.currentUser ?: return
        val filtered = attendances.value.filter {
            it.dateIso in startDate..endDate && (!teacherOnly || it.teacherId == actor.id)
        }
        val label = if (teacherOnly) actor.name else "Seluruh Guru (12 Akun)"
        exportAndOpen(context) {
            PdfGenerator.generateTeacherAttendanceRecapPdf(
                context, "$startDate s.d $endDate", label, filtered
            )
        }
    }

    fun exportExitPermitPdf(context: Context, yearMonth: String) {
        exportAndOpen(context) {
            val list = repository.getExitPermitsByMonth(yearMonth)
            PdfGenerator.generateExitPermitPdf(context, TimeUtils.formatMonthYear(yearMonth), list)
        }
    }

    class Factory(
        private val repository: Muh1Repository,
        private val quranRepository: QuranRepository,
        private val locationHelper: LocationHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return Muh1ViewModel(repository, quranRepository, locationHelper) as T
        }
    }
}
