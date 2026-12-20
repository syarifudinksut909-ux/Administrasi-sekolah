package id.or.ciko.muhammadiyah.muh1bahagia.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TeacherDao {
    @Query("SELECT * FROM teachers ORDER BY id ASC")
    fun observeAll(): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers ORDER BY id ASC")
    suspend fun getAll(): List<TeacherEntity>

    @Query("SELECT * FROM teachers WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TeacherEntity?

    @Query("SELECT * FROM teachers WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<TeacherEntity?>

    @Query("SELECT COUNT(*) FROM teachers")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TeacherEntity>)

    @Update
    suspend fun update(teacher: TeacherEntity)
}

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY grade ASC, name ASC")
    fun observeAll(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE grade = :grade ORDER BY name ASC")
    fun observeByGrade(grade: Int): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students ORDER BY grade ASC, name ASC")
    suspend fun getAll(): List<StudentEntity>

    @Query("SELECT * FROM students WHERE grade = :grade ORDER BY name ASC")
    suspend fun getByGrade(grade: Int): List<StudentEntity>

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): StudentEntity?

    @Query("SELECT COUNT(*) FROM students")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StudentEntity>)
}

@Dao
interface SchoolConfigDao {
    @Query("SELECT * FROM school_config WHERE id = 1 LIMIT 1")
    fun observeConfig(): Flow<SchoolConfigEntity?>

    @Query("SELECT * FROM school_config WHERE id = 1 LIMIT 1")
    suspend fun getConfig(): SchoolConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: SchoolConfigEntity)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM teacher_attendances ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM teacher_attendances WHERE teacherId = :teacherId ORDER BY dateIso DESC, id DESC")
    fun observeByTeacher(teacherId: Long): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM teacher_attendances WHERE teacherId = :teacherId AND dateIso = :dateIso LIMIT 1")
    suspend fun getByTeacherAndDate(teacherId: Long, dateIso: String): AttendanceEntity?

    @Query("SELECT * FROM teacher_attendances WHERE teacherId = :teacherId AND dateIso BETWEEN :startDate AND :endDate ORDER BY dateIso DESC")
    suspend fun getByTeacherRange(teacherId: Long, startDate: String, endDate: String): List<AttendanceEntity>

    @Query("SELECT * FROM teacher_attendances WHERE dateIso BETWEEN :startDate AND :endDate ORDER BY dateIso DESC, teacherName ASC")
    suspend fun getAllInRange(startDate: String, endDate: String): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AttendanceEntity): Long

    @Update
    suspend fun update(entity: AttendanceEntity)
}

@Dao
interface PointLogDao {
    @Query("SELECT * FROM point_logs WHERE teacherId = :teacherId ORDER BY dateIso DESC, id DESC")
    fun observeByTeacher(teacherId: Long): Flow<List<PointLogEntity>>

    @Query("SELECT * FROM point_logs ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<PointLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PointLogEntity)
}

@Dao
interface LeaveRequestDao {
    @Query("SELECT * FROM leave_requests ORDER BY id DESC")
    fun observeAll(): Flow<List<LeaveRequestEntity>>

    @Query("SELECT * FROM leave_requests WHERE teacherId = :teacherId ORDER BY id DESC")
    fun observeByTeacher(teacherId: Long): Flow<List<LeaveRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: LeaveRequestEntity): Long

    @Update
    suspend fun update(entity: LeaveRequestEntity)
}

@Dao
interface MeetingDao {
    @Query("SELECT * FROM meetings ORDER BY dateIso DESC, id DESC")
    fun observeMeetings(): Flow<List<MeetingEntity>>

    @Query("SELECT * FROM meeting_attendances WHERE meetingId = :meetingId ORDER BY timestamp ASC")
    fun observeAttendanceForMeeting(meetingId: Long): Flow<List<MeetingAttendanceEntity>>

    @Query("SELECT * FROM meeting_attendances ORDER BY id DESC")
    fun observeAllAttendances(): Flow<List<MeetingAttendanceEntity>>

    @Query("SELECT * FROM meeting_attendances WHERE meetingId = :meetingId ORDER BY timestamp ASC")
    suspend fun getAttendanceForMeeting(meetingId: Long): List<MeetingAttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeeting(meeting: MeetingEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttendance(attendance: MeetingAttendanceEntity): Long
}

@Dao
interface PayrollDao {
    @Query("SELECT * FROM payrolls ORDER BY periodMonth DESC, teacherName ASC")
    fun observeAll(): Flow<List<PayrollEntity>>

    @Query("SELECT * FROM payrolls WHERE teacherId = :teacherId ORDER BY periodMonth DESC")
    fun observeByTeacher(teacherId: Long): Flow<List<PayrollEntity>>

    @Query("SELECT * FROM payrolls WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PayrollEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(payroll: PayrollEntity): Long

    @Delete
    suspend fun delete(payroll: PayrollEntity)
}

@Dao
interface TahsinTahfidzDao {
    @Query("SELECT * FROM tahsin_tahfidz ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<TahsinTahfidzEntity>>

    @Query("SELECT * FROM tahsin_tahfidz WHERE dateIso BETWEEN :startDate AND :endDate ORDER BY grade ASC, studentName ASC, dateIso ASC")
    suspend fun getInRange(startDate: String, endDate: String): List<TahsinTahfidzEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TahsinTahfidzEntity): Long

    @Delete
    suspend fun delete(entity: TahsinTahfidzEntity)
}

@Dao
interface StudentAttendanceDao {
    @Query("SELECT * FROM student_attendances ORDER BY dateIso DESC, grade ASC, studentName ASC")
    fun observeAll(): Flow<List<StudentAttendanceEntity>>

    @Query("SELECT * FROM student_attendances WHERE dateIso = :dateIso AND grade = :grade ORDER BY studentName ASC")
    suspend fun getByDateAndGrade(dateIso: String, grade: Int): List<StudentAttendanceEntity>

    @Query("SELECT * FROM student_attendances WHERE dateIso BETWEEN :startDate AND :endDate ORDER BY grade ASC, studentName ASC, dateIso ASC")
    suspend fun getInRange(startDate: String, endDate: String): List<StudentAttendanceEntity>

    @Query("SELECT * FROM student_attendances WHERE dateIso LIKE :monthPrefix ORDER BY grade ASC, studentName ASC")
    suspend fun getByMonthPrefix(monthPrefix: String): List<StudentAttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(list: List<StudentAttendanceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: StudentAttendanceEntity)
}

@Dao
interface StudentViolationDao {
    @Query("SELECT * FROM student_violations ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<StudentViolationEntity>>

    @Query("SELECT * FROM student_violations WHERE studentId = :studentId ORDER BY dateIso ASC, id ASC")
    suspend fun getByStudent(studentId: Long): List<StudentViolationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: StudentViolationEntity): Long

    @Delete
    suspend fun delete(entity: StudentViolationEntity)
}

@Dao
interface StudentExitPermitDao {
    @Query("SELECT * FROM student_exit_permits ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<StudentExitPermitEntity>>

    @Query("SELECT * FROM student_exit_permits WHERE dateIso LIKE :monthPrefix ORDER BY dateIso ASC, exitTimeHm ASC")
    suspend fun getByMonthPrefix(monthPrefix: String): List<StudentExitPermitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: StudentExitPermitEntity): Long

    @Update
    suspend fun update(entity: StudentExitPermitEntity)
}

@Dao
interface ParentSummonLetterDao {
    @Query("SELECT * FROM parent_summon_letters ORDER BY id DESC")
    fun observeAll(): Flow<List<ParentSummonLetterEntity>>

    @Query("SELECT COUNT(*) FROM parent_summon_letters")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ParentSummonLetterEntity): Long
}

@Dao
interface NewsDao {
    @Query("SELECT * FROM news ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<NewsEntity>>

    @Query("SELECT COUNT(*) FROM news")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: NewsEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<NewsEntity>)

    @Update
    suspend fun update(entity: NewsEntity)

    @Delete
    suspend fun delete(entity: NewsEntity)
}

@Dao
interface CachedSurahDao {
    @Query("SELECT * FROM cached_surahs ORDER BY number ASC")
    fun observeAll(): Flow<List<CachedSurahEntity>>

    @Query("SELECT * FROM cached_surahs ORDER BY number ASC")
    suspend fun getAll(): List<CachedSurahEntity>

    @Query("SELECT * FROM cached_surahs WHERE number = :number LIMIT 1")
    suspend fun getByNumber(number: Int): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(list: List<CachedSurahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CachedSurahEntity)
}
