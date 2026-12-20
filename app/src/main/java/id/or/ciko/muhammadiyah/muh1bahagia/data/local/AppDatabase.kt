package id.or.ciko.muhammadiyah.muh1bahagia.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TeacherEntity::class,
        StudentEntity::class,
        SchoolConfigEntity::class,
        AttendanceEntity::class,
        PointLogEntity::class,
        LeaveRequestEntity::class,
        MeetingEntity::class,
        MeetingAttendanceEntity::class,
        PayrollEntity::class,
        TahsinTahfidzEntity::class,
        StudentAttendanceEntity::class,
        StudentViolationEntity::class,
        StudentExitPermitEntity::class,
        ParentSummonLetterEntity::class,
        NewsEntity::class,
        CachedSurahEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun teacherDao(): TeacherDao
    abstract fun studentDao(): StudentDao
    abstract fun schoolConfigDao(): SchoolConfigDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun pointLogDao(): PointLogDao
    abstract fun leaveRequestDao(): LeaveRequestDao
    abstract fun meetingDao(): MeetingDao
    abstract fun payrollDao(): PayrollDao
    abstract fun tahsinTahfidzDao(): TahsinTahfidzDao
    abstract fun studentAttendanceDao(): StudentAttendanceDao
    abstract fun studentViolationDao(): StudentViolationDao
    abstract fun studentExitPermitDao(): StudentExitPermitDao
    abstract fun parentSummonLetterDao(): ParentSummonLetterDao
    abstract fun newsDao(): NewsDao
    abstract fun cachedSurahDao(): CachedSurahDao

    suspend fun ensureSeeded() {
        if (schoolConfigDao().getConfig() == null) {
            schoolConfigDao().upsert(SchoolConfigEntity())
        }
        if (teacherDao().count() == 0) {
            val teachers = SeedData.buildTeachers()
            teacherDao().insertAll(teachers)
            val savedTeachers = teacherDao().getAll()
            val attendances = SeedData.buildInitialAttendances(savedTeachers)
            attendances.forEach { attendanceDao().insert(it) }
            SeedData.buildInitialPointLogs(attendances).forEach { pointLogDao().insert(it) }
            SeedData.buildInitialMeetings().forEach { meetingDao().insertMeeting(it) }
            SeedData.buildInitialPayrolls(savedTeachers).forEach { payrollDao().upsert(it) }
        }
        if (studentDao().count() == 0) {
            val students = SeedData.buildStudents()
            studentDao().insertAll(students)
            val savedStudents = studentDao().getAll()
            val savedTeachers = teacherDao().getAll()
            SeedData.buildInitialTahsin(savedStudents, savedTeachers).forEach {
                tahsinTahfidzDao().insert(it)
            }
            studentAttendanceDao().upsertAll(SeedData.buildInitialStudentAttendance(savedStudents))
        }
        if (newsDao().count() == 0) {
            newsDao().insertAll(SeedData.buildNews())
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "muh1_bahagia.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).ensureSeeded()
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
