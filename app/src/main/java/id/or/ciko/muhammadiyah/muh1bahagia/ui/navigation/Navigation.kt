package id.or.ciko.muhammadiyah.muh1bahagia.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.UserRole
import id.or.ciko.muhammadiyah.muh1bahagia.helper.TimeUtils
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.AbsenGuruScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.BerandaScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.BeritaScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.ChangePasswordDialog
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.DzikirScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.GeneralMenuScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.IslamicHubScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.KinerjaScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.LeaveRequestScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.LoginScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.MeetingScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.MuhammadiyahCalendarScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.PayrollScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.PdfCenterScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.PrayerTimeScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.ProfilScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.QiblaScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.QuranScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.StudentAttendanceScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.StudentExitPermitScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.TahsinTahfidzScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.TeacherAttendanceRecapScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.screens.ViolationScreen
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldContainer
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.EmeraldPrimary
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.SurfaceWhite
import id.or.ciko.muhammadiyah.muh1bahagia.ui.viewmodel.Muh1ViewModel

private data class BottomTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab("tab_beranda", "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    BottomTab("tab_berita", "Berita", Icons.Filled.Newspaper, Icons.Outlined.Newspaper),
    BottomTab("tab_kinerja", "Kinerja", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    BottomTab("tab_profil", "Profil", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun Muh1AppRoot(viewModel: Muh1ViewModel) {
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val teachers by viewModel.teachers.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val schoolConfig by viewModel.schoolConfig.collectAsStateWithLifecycle()
    val prefs by viewModel.sessionPrefs.collectAsStateWithLifecycle()
    val attendances by viewModel.attendances.collectAsStateWithLifecycle()
    val pointLogs by viewModel.pointLogs.collectAsStateWithLifecycle()
    val leaveRequests by viewModel.leaveRequests.collectAsStateWithLifecycle()
    val meetings by viewModel.meetings.collectAsStateWithLifecycle()
    val meetingAttendances by viewModel.meetingAttendances.collectAsStateWithLifecycle()
    val payrolls by viewModel.payrolls.collectAsStateWithLifecycle()
    val tahsinRecords by viewModel.tahsinRecords.collectAsStateWithLifecycle()
    val studentAttendances by viewModel.studentAttendances.collectAsStateWithLifecycle()
    val violations by viewModel.violations.collectAsStateWithLifecycle()
    val exitPermits by viewModel.exitPermits.collectAsStateWithLifecycle()
    val summonLetters by viewModel.summonLetters.collectAsStateWithLifecycle()
    val newsList by viewModel.newsList.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val showHadith by viewModel.showLateHadithDialog.collectAsStateWithLifecycle()
    val locationResult by viewModel.locationResult.collectAsStateWithLifecycle()
    val isCheckingLoc by viewModel.isCheckingLocation.collectAsStateWithLifecycle()
    val quranState by viewModel.quranState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    if (!authState.isReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = EmeraldPrimary)
        }
        return
    }

    val currentUser = authState.currentUser
    if (currentUser == null) {
        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { _ ->
            LoginScreen(
                teachers = teachers,
                lastTeacher = authState.lastTeacher,
                biometricEnabled = prefs.biometricEnabled,
                errorMessage = authState.loginError,
                onClearError = viewModel::clearLoginError,
                onLoginPassword = viewModel::loginWithPassword,
                onBiometricSuccess = viewModel::completeBiometricLogin,
                onNotify = viewModel::notify
            )
        }
        return
    }

    var showManualChangePassword by remember { mutableStateOf(false) }

    if (authState.mustShowChangePassword || showManualChangePassword) {
        ChangePasswordDialog(
            mandatory = authState.mustShowChangePassword,
            teacherName = currentUser.name,
            onDismiss = { showManualChangePassword = false },
            onSubmit = { pwd ->
                viewModel.changePassword(pwd) { ok ->
                    if (ok) showManualChangePassword = false
                }
            }
        )
    }

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "tab_beranda"
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    val todayIso = TimeUtils.todayIso()
    val todayAttendance = remember(attendances, currentUser.id, todayIso) {
        attendances.firstOrNull { it.teacherId == currentUser.id && it.dateIso == todayIso }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SurfaceWhite,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(tab.route) {
                                        popUpTo("tab_beranda") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "tab_beranda",
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable("tab_beranda") {
                BerandaScreen(
                    user = currentUser,
                    todayAttendance = todayAttendance,
                    pointLogs = pointLogs,
                    schoolConfig = schoolConfig,
                    latestNews = newsList,
                    totalStudents = students.size,
                    onNavigate = { route ->
                        if (route.startsWith("tab_")) {
                            navController.navigate(route) {
                                popUpTo("tab_beranda") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        } else {
                            navController.navigate(route)
                        }
                    }
                )
            }
            composable("tab_berita") {
                BeritaScreen(
                    user = currentUser,
                    newsList = newsList,
                    onSaveNews = viewModel::saveNews,
                    onDeleteNews = viewModel::deleteNews
                )
            }
            composable("tab_kinerja") {
                KinerjaScreen(
                    user = currentUser,
                    teachers = teachers,
                    attendances = attendances,
                    pointLogs = pointLogs
                )
            }
            composable("tab_profil") {
                ProfilScreen(
                    user = currentUser,
                    schoolConfig = schoolConfig,
                    biometricEnabled = currentUser.biometricEnabled || prefs.biometricEnabled,
                    onToggleBiometric = viewModel::toggleBiometric,
                    onRequestChangePassword = { showManualChangePassword = true },
                    onOpenPrayerSettings = { navController.navigate("prayer_times") },
                    onSaveSchoolConfig = viewModel::saveSchoolConfig,
                    onLogout = viewModel::logout
                )
            }

            composable("absen_guru") {
                AbsenGuruScreen(
                    todayAttendance = todayAttendance,
                    schoolConfig = schoolConfig,
                    locationResult = locationResult,
                    isCheckingLocation = isCheckingLoc,
                    testingBypassEnabled = prefs.testingBypassEnabled,
                    showLateHadithDialog = showHadith,
                    onDismissHadithDialog = viewModel::dismissLateHadithDialog,
                    onToggleBypass = viewModel::toggleTestingBypass,
                    onRefreshLocation = viewModel::refreshLocation,
                    onCheckIn = viewModel::checkIn,
                    onCheckOut = viewModel::checkOut,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("islamic_hub") {
                IslamicHubScreen(
                    bookmarkLabel = "${prefs.bookmarkSurahName}:${prefs.bookmarkAyahNumber}",
                    onNavigate = { navController.navigate(it) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("quran") {
                QuranScreen(
                    state = quranState,
                    prefs = prefs,
                    onLoadList = viewModel::loadSurahList,
                    onOpenSurah = viewModel::openSurah,
                    onCloseDetail = viewModel::closeSurahDetail,
                    onBookmark = viewModel::bookmarkAyah,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("dzikir") {
                DzikirScreen(onBack = { navController.popBackStack() })
            }
            composable("qibla") {
                QiblaScreen(
                    schoolConfig = schoolConfig,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("calendar_muh") {
                MuhammadiyahCalendarScreen(
                    schoolConfig = schoolConfig,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("prayer_times") {
                PrayerTimeScreen(
                    schoolConfig = schoolConfig,
                    prefs = prefs,
                    onToggleAlarm = { name, enabled ->
                        viewModel.togglePrayerAlarm(context, name, enabled)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("general_menu") {
                GeneralMenuScreen(
                    onNavigate = { navController.navigate(it) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("leave_requests") {
                LeaveRequestScreen(
                    user = currentUser,
                    requests = leaveRequests,
                    onSubmit = viewModel::submitLeaveRequest,
                    onReview = viewModel::reviewLeave,
                    onNotify = viewModel::notify,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("meetings") {
                MeetingScreen(
                    user = currentUser,
                    meetings = meetings,
                    meetingAttendances = meetingAttendances,
                    onCreateMeeting = viewModel::createMeeting,
                    onAttendMeeting = viewModel::attendMeeting,
                    onExportPdf = { m -> viewModel.exportMeetingPdf(context, m) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("payroll") {
                PayrollScreen(
                    user = currentUser,
                    teachers = teachers,
                    payrolls = payrolls,
                    onSavePayroll = viewModel::savePayroll,
                    onDeletePayroll = viewModel::deletePayroll,
                    onExportSlipPdf = { p -> viewModel.exportPayrollSlipPdf(context, p) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("teacher_recap") {
                TeacherAttendanceRecapScreen(
                    user = currentUser,
                    attendances = attendances,
                    onExportPdf = { s, e, selfOnly ->
                        viewModel.exportTeacherAttendancePdf(context, s, e, selfOnly)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("tahsin_tahfidz") {
                TahsinTahfidzScreen(
                    students = students,
                    records = tahsinRecords,
                    onSave = viewModel::saveTahsin,
                    onExportWeeklyPdf = { viewModel.exportTahsinWeeklyPdf(context) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("student_attendance") {
                StudentAttendanceScreen(
                    students = students,
                    attendances = studentAttendances,
                    onSaveSingle = viewModel::saveSingleStudentAttendance,
                    onSaveBulk = viewModel::saveBulkStudentAttendance,
                    computeMonthly = viewModel::computeMonthlyStats,
                    onExportWeeklyPdf = { viewModel.exportStudentWeeklyPdf(context) },
                    onExportMonthlyPdf = { ym -> viewModel.exportMonthlyStudentPdf(context, ym) },
                    onExportSummonPdf = { s, ym, st, d, t ->
                        viewModel.exportSummonAttendancePdf(context, s, ym, st, d, t)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("violations") {
                ViolationScreen(
                    students = students,
                    violations = violations,
                    onSaveViolation = viewModel::saveViolation,
                    onExportSummonPdf = { s, d, t ->
                        viewModel.exportSummonViolationPdf(context, s, d, t)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("exit_permits") {
                StudentExitPermitScreen(
                    students = students,
                    permits = exitPermits,
                    onSavePermit = viewModel::saveExitPermit,
                    onMarkReturned = viewModel::markExitPermitReturned,
                    onMarkWentHome = viewModel::markExitPermitWentHome,
                    onExportMonthlyPdf = { ym -> viewModel.exportExitPermitPdf(context, ym) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("pdf_center") {
                PdfCenterScreen(
                    summonLetters = summonLetters,
                    onExportTahsinWeekly = { viewModel.exportTahsinWeeklyPdf(context) },
                    onExportStudentWeekly = { viewModel.exportStudentWeeklyPdf(context) },
                    onExportMonthlyStudents = { viewModel.exportMonthlyStudentPdf(context, TimeUtils.currentYearMonth()) },
                    onExportTeacherRecap = {
                        val today = TimeUtils.todayWib()
                        viewModel.exportTeacherAttendancePdf(
                            context,
                            today.minusDays(30).toString(),
                            today.toString(),
                            currentUser.role != UserRole.KEPALA_SEKOLAH
                        )
                    },
                    onExportExitPermits = { viewModel.exportExitPermitPdf(context, TimeUtils.currentYearMonth()) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
