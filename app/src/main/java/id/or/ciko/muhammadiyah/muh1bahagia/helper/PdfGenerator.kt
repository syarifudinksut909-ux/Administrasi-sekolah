package id.or.ciko.muhammadiyah.muh1bahagia.helper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.AttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.MeetingAttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.MeetingEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.PayrollEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentAttendanceEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentExitPermitEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.StudentViolationEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.TahsinTahfidzEntity
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

data class MonthlyStudentStat(
    val student: StudentEntity,
    val hadir: Int,
    val izin: Int,
    val sakit: Int,
    val alpa: Int,
    val effectiveDays: Int,
    val percentage: Double
)

private class PdfWriter(
    private val context: Context,
    private val filePrefix: String
) {
    val pageWidth = 595
    val pageHeight = 842
    val marginLeft = 40f
    val marginRight = 555f
    val contentWidth = marginRight - marginLeft
    val bottomLimit = 785f

    private val document = PdfDocument()
    private var pageNumber = 0
    private var currentPage: PdfDocument.Page? = null
    lateinit var canvas: Canvas
    var y = 0f

    val paintTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#065F46")
        textSize = 14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val paintSubtitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 10.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val paintBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E293B")
        textSize = 9.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }
    val paintSmall = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#475569")
        textSize = 8f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }
    val paintSmallBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 8f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val paintWhiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 8f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val paintLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#065F46")
        strokeWidth = 1.8f
    }
    val paintThinLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        strokeWidth = 0.7f
    }
    val paintHeaderFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#065F46")
        style = Paint.Style.FILL
    }
    val paintStripeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F1F5F9")
        style = Paint.Style.FILL
    }
    val paintDangerFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FEE2E2")
        style = Paint.Style.FILL
    }
    val paintAccentGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D97706")
        textSize = 9f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    init {
        startNewPage(withLetterhead = true)
    }

    fun startNewPage(withLetterhead: Boolean = false) {
        currentPage?.let {
            drawFooter()
            document.finishPage(it)
        }
        pageNumber++
        val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        val page = document.startPage(info)
        currentPage = page
        canvas = page.canvas
        y = 36f
        if (withLetterhead) {
            drawLetterhead()
        } else {
            canvas.drawText(
                "SMP Muhammadiyah 1 Kota Cirebon — Lanjutan (Hal. $pageNumber)",
                marginLeft, y, paintSmall
            )
            y += 14f
            canvas.drawLine(marginLeft, y, marginRight, y, paintThinLine)
            y += 14f
        }
    }

    fun ensureSpace(neededHeight: Float) {
        if (y + neededHeight > bottomLimit) {
            startNewPage(withLetterhead = false)
        }
    }

    private fun drawLetterhead() {
        val centerX = pageWidth / 2f
        val p1 = Paint(paintSubtitle).apply {
            textAlign = Paint.Align.CENTER
            textSize = 9.5f
            color = Color.parseColor("#047857")
        }
        val p2 = Paint(paintTitle).apply {
            textAlign = Paint.Align.CENTER
            textSize = 15f
        }
        val p3 = Paint(paintSmall).apply {
            textAlign = Paint.Align.CENTER
            textSize = 8.5f
            color = Color.parseColor("#334155")
        }

        // Gold bar badge accent
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D97706") }
        canvas.drawRect(marginLeft, y - 6f, marginRight, y - 3f, badgePaint)
        y += 12f

        canvas.drawText("MAJELIS PENDIDIKAN DASAR DAN MENENGAH", centerX, y, p1)
        y += 18f
        canvas.drawText("SMP MUHAMMADIYAH 1 KOTA CIREBON", centerX, y, p2)
        y += 13f
        canvas.drawText("Terakreditasi B  •  Unggul, Berkemajuan & Berkarakter Islami", centerX, y, p3)
        y += 11f
        canvas.drawText("Website: muhammadiyah.ciko.or.id   |   Instagram & TikTok: @smpmkotacirebon", centerX, y, p3)
        y += 10f

        // Double underline kop surat
        paintLine.strokeWidth = 2.0f
        canvas.drawLine(marginLeft, y, marginRight, y, paintLine)
        y += 3.5f
        paintLine.strokeWidth = 0.8f
        canvas.drawLine(marginLeft, y, marginRight, y, paintLine)
        y += 18f
    }

    private fun drawFooter() {
        val lineY = 808f
        canvas.drawLine(marginLeft, lineY, marginRight, lineY, paintThinLine)
        canvas.drawText(
            "Dicetak melalui Aplikasi MUH1 BAHAGIA • ${TimeUtils.formatFullDate(TimeUtils.todayWib())} ${TimeUtils.currentTimeHm()} WIB",
            marginLeft, lineY + 13f, paintSmall
        )
        val pRight = Paint(paintSmall).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Hal. $pageNumber", marginRight, lineY + 13f, pRight)
    }

    fun drawDocTitle(title: String, subtitle: String? = null) {
        val pTitle = Paint(paintSubtitle).apply {
            textAlign = Paint.Align.CENTER
            textSize = 12f
        }
        canvas.drawText(title.uppercase(), pageWidth / 2f, y, pTitle)
        y += 14f
        if (!subtitle.isNullOrBlank()) {
            val pSub = Paint(paintSmall).apply {
                textAlign = Paint.Align.CENTER
                textSize = 9f
            }
            canvas.drawText(subtitle, pageWidth / 2f, y, pSub)
            y += 14f
        }
        y += 4f
    }

    fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isBlank()) return listOf("")
        val lines = mutableListOf<String>()
        text.split("\n").forEach { paragraph ->
            val words = paragraph.split(" ")
            var current = StringBuilder()
            for (word in words) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    current = StringBuilder(candidate)
                } else {
                    if (current.isNotEmpty()) lines.add(current.toString())
                    current = StringBuilder(word)
                }
            }
            if (current.isNotEmpty()) lines.add(current.toString())
        }
        return lines.ifEmpty { listOf("") }
    }

    fun drawParagraph(text: String, paint: Paint = paintBody, lineHeight: Float = 14f, indent: Float = 0f) {
        val lines = wrapText(text, paint, contentWidth - indent)
        lines.forEach { line ->
            ensureSpace(lineHeight + 2f)
            canvas.drawText(line, marginLeft + indent, y, paint)
            y += lineHeight
        }
    }

    fun drawKeyValue(label: String, value: String, labelWidth: Float = 130f) {
        val lines = wrapText(value, paintBody, contentWidth - labelWidth - 12f)
        ensureSpace(lines.size * 13f + 4f)
        canvas.drawText(label, marginLeft + 8f, y, paintSmallBold)
        canvas.drawText(":", marginLeft + labelWidth, y, paintSmallBold)
        lines.forEachIndexed { idx, line ->
            canvas.drawText(line, marginLeft + labelWidth + 10f, y + (idx * 13f), paintBody)
        }
        y += (lines.size * 13f) + 3f
    }

    fun drawTableHeader(columns: List<Pair<String, Float>>) {
        ensureSpace(24f)
        val startX = marginLeft
        canvas.drawRect(startX, y, marginRight, y + 20f, paintHeaderFill)
        var x = startX
        columns.forEach { (title, width) ->
            canvas.drawText(title, x + 4f, y + 13f, paintWhiteBold)
            x += width
        }
        y += 20f
    }

    fun drawTableRow(
        cells: List<Pair<String, Float>>,
        striped: Boolean = false,
        highlightDanger: Boolean = false
    ) {
        val cellLines = cells.map { (text, width) ->
            wrapText(text, paintSmall, width - 8f)
        }
        val maxLines = cellLines.maxOfOrNull { it.size } ?: 1
        val rowHeight = (maxLines * 11f + 8f).coerceAtLeast(18f)
        ensureSpace(rowHeight + 2f)

        val rect = RectF(marginLeft, y, marginRight, y + rowHeight)
        when {
            highlightDanger -> canvas.drawRect(rect, paintDangerFill)
            striped -> canvas.drawRect(rect, paintStripeFill)
        }
        canvas.drawLine(marginLeft, y + rowHeight, marginRight, y + rowHeight, paintThinLine)

        var x = marginLeft
        cellLines.forEachIndexed { idx, lines ->
            val width = cells[idx].second
            lines.forEachIndexed { lIdx, line ->
                canvas.drawText(line, x + 4f, y + 12f + (lIdx * 11f), paintSmall)
            }
            x += width
        }
        y += rowHeight
    }

    fun drawSignatureBlock(
        leftTitle: String? = null,
        leftName: String? = null,
        rightTitle: String = "Kepala Sekolah,",
        rightName: String = "Ikhwan Maulana, S.Pd",
        rightSub: String = "SMP Muhammadiyah 1 Kota Cirebon"
    ) {
        ensureSpace(105f)
        y += 20f
        val dateStr = "Cirebon, ${TimeUtils.formatShortDate(TimeUtils.todayIso())}"
        canvas.drawText(dateStr, 365f, y, paintBody)
        y += 14f
        if (!leftTitle.isNullOrBlank()) {
            canvas.drawText(leftTitle, marginLeft + 20f, y, paintBody)
        }
        canvas.drawText(rightTitle, 365f, y, paintBody)
        y += 52f
        if (!leftName.isNullOrBlank()) {
            canvas.drawText("( $leftName )", marginLeft + 20f, y, paintSmallBold)
        }
        val pName = Paint(paintSmallBold).apply {
            textSize = 9.5f
            isUnderlineText = true
        }
        canvas.drawText(rightName, 365f, y, pName)
        y += 13f
        canvas.drawText(rightSub, 365f, y, paintSmall)
    }

    fun finish(): File {
        currentPage?.let {
            drawFooter()
            document.finishPage(it)
        }
        val dir = File(context.filesDir, "pdfs").apply { mkdirs() }
        val file = File(dir, "${filePrefix}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { fos ->
            document.writeTo(fos)
        }
        document.close()
        return file
    }
}

object PdfGenerator {

    fun generateTahsinWeeklyPdf(
        context: Context,
        periodLabel: String,
        records: List<TahsinTahfidzEntity>
    ): File {
        val w = PdfWriter(context, "Rekap_Tahsin_Tahfidz")
        w.drawDocTitle(
            "REKAP MINGGUAN TAHSIN & TAHFIDZ",
            "Periode Senin–Jum'at: $periodLabel"
        )
        val cols = listOf(
            "No" to 26f,
            "Tanggal" to 62f,
            "Nama Siswa" to 125f,
            "Kls" to 28f,
            "Kategori" to 52f,
            "Surah / Iqro & Ayat" to 112f,
            "Status" to 58f,
            "Guru" to 52f
        )
        w.drawTableHeader(cols)
        if (records.isEmpty()) {
            w.drawParagraph("Belum ada catatan setoran Tahsin & Tahfidz pada periode ini.", w.paintBody)
        } else {
            records.forEachIndexed { idx, r ->
                w.drawTableRow(
                    listOf(
                        (idx + 1).toString() to 26f,
                        r.dateIso.takeLast(5) to 62f,
                        r.studentName to 125f,
                        r.grade.toString() to 28f,
                        r.category to 52f,
                        "${r.surahOrBook}\n${r.detailRange}" to 112f,
                        r.status to 58f,
                        r.teacherName.substringBefore(",") to 52f
                    ),
                    striped = idx % 2 == 1
                )
            }
        }
        w.drawSignatureBlock(
            leftTitle = "Koordinator Tahsin/Tahfidz,",
            leftName = "______________________",
            rightTitle = "Mengetahui, Kepala Sekolah,",
            rightName = "Ikhwan Maulana, S.Pd"
        )
        return w.finish()
    }

    fun generateStudentWeeklyAttendancePdf(
        context: Context,
        periodLabel: String,
        weekDates: List<LocalDate>,
        students: List<StudentEntity>,
        records: List<StudentAttendanceEntity>
    ): File {
        val w = PdfWriter(context, "Rekap_Absensi_Siswa_Mingguan")
        w.drawDocTitle(
            "REKAP MINGGUAN ABSENSI SISWA (KELAS 7–9)",
            "Periode Senin–Jum'at: $periodLabel"
        )
        val lookup = records.associateBy { "${it.studentId}_${it.dateIso}" }
        val dayLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum")
        val cols = listOf(
            "No" to 26f,
            "Nama Siswa" to 195f,
            "Kls" to 28f,
            dayLabels[0] to 34f,
            dayLabels[1] to 34f,
            dayLabels[2] to 34f,
            dayLabels[3] to 34f,
            dayLabels[4] to 34f,
            "H" to 24f,
            "I" to 24f,
            "S" to 24f,
            "A" to 24f
        )
        w.drawTableHeader(cols)
        students.forEachIndexed { idx, s ->
            var h = 0; var i = 0; var sk = 0; var a = 0
            val dayCodes = weekDates.map { d ->
                val st = lookup["${s.id}_$d"]?.status ?: "-"
                when (st) {
                    "HADIR" -> { h++; "H" }
                    "IZIN" -> { i++; "I" }
                    "SAKIT" -> { sk++; "S" }
                    "ALPA" -> { a++; "A" }
                    else -> "-"
                }
            }
            w.drawTableRow(
                listOf(
                    (idx + 1).toString() to 26f,
                    s.name to 195f,
                    s.grade.toString() to 28f,
                    dayCodes.getOrElse(0) { "-" } to 34f,
                    dayCodes.getOrElse(1) { "-" } to 34f,
                    dayCodes.getOrElse(2) { "-" } to 34f,
                    dayCodes.getOrElse(3) { "-" } to 34f,
                    dayCodes.getOrElse(4) { "-" } to 34f,
                    h.toString() to 24f,
                    i.toString() to 24f,
                    sk.toString() to 24f,
                    a.toString() to 24f
                ),
                striped = idx % 2 == 1,
                highlightDanger = a > 0
            )
        }
        w.drawSignatureBlock(
            leftTitle = "Bagian Kesiswaan,",
            leftName = "Fagin Zaedan Yasfi, S.Pd",
            rightTitle = "Mengetahui, Kepala Sekolah,",
            rightName = "Ikhwan Maulana, S.Pd"
        )
        return w.finish()
    }

    fun generateMonthlyStudentAttendancePdf(
        context: Context,
        monthLabel: String,
        stats: List<MonthlyStudentStat>,
        overallAverage: Double,
        classAverages: Map<Int, Double>
    ): File {
        val w = PdfWriter(context, "Rekap_Bulanan_Absensi_52_Siswa")
        w.drawDocTitle(
            "REKAP BULANAN ABSENSI & RATA-RATA KEHADIRAN",
            "Bulan: $monthLabel  •  Total ${stats.size} Siswa"
        )
        w.drawParagraph(
            "Rata-rata Seluruh Siswa: %.1f%%   |   Kelas 7: %.1f%%   |   Kelas 8: %.1f%%   |   Kelas 9: %.1f%%".format(
                overallAverage,
                classAverages[7] ?: 0.0,
                classAverages[8] ?: 0.0,
                classAverages[9] ?: 0.0
            ),
            w.paintSubtitle
        )
        w.y += 6f
        val cols = listOf(
            "No" to 28f,
            "Nama Siswa" to 205f,
            "Kls" to 30f,
            "Hadir" to 44f,
            "Izin" to 40f,
            "Sakit" to 40f,
            "Alpa" to 40f,
            "% Hadir" to 48f,
            "Ket" to 40f
        )
        w.drawTableHeader(cols)
        stats.forEachIndexed { idx, st ->
            val low = st.percentage < 80.0
            w.drawTableRow(
                listOf(
                    (idx + 1).toString() to 28f,
                    st.student.name to 205f,
                    st.student.grade.toString() to 30f,
                    st.hadir.toString() to 44f,
                    st.izin.toString() to 40f,
                    st.sakit.toString() to 40f,
                    st.alpa.toString() to 40f,
                    "%.1f%%".format(st.percentage) to 48f,
                    (if (low) "SP" else "Baik") to 40f
                ),
                striped = idx % 2 == 1,
                highlightDanger = low
            )
        }
        w.drawSignatureBlock(
            leftTitle = "Bagian Kesiswaan,",
            leftName = "Fagin Zaedan Yasfi, S.Pd",
            rightTitle = "Mengetahui, Kepala Sekolah,",
            rightName = "Ikhwan Maulana, S.Pd"
        )
        return w.finish()
    }

    fun generateParentSummonAttendancePdf(
        context: Context,
        letterNumber: String,
        student: StudentEntity,
        monthLabel: String,
        stat: MonthlyStudentStat,
        summonDate: String,
        summonTime: String
    ): File {
        val w = PdfWriter(context, "Surat_Pemanggilan_Absensi_${student.id}")
        w.drawDocTitle("SURAT PEMANGGILAN ORANG TUA / WALI MURID", "Nomor: $letterNumber")
        w.drawKeyValue("Lampiran", "1 (satu) lembar rekap kehadiran")
        w.drawKeyValue("Perihal", "Pemanggilan Orang Tua / Wali (Kehadiran < 80%)")
        w.y += 10f
        w.drawParagraph("Assalamu'alaikum Warahmatullahi Wabarakatuh,", w.paintSubtitle)
        w.y += 4f
        w.drawParagraph(
            "Dengan hormat, sehubungan dengan pemantauan kedisiplinan kehadiran peserta didik di SMP Muhammadiyah 1 Kota Cirebon pada bulan $monthLabel, bersama ini kami sampaikan data kehadiran putra/putri Bapak/Ibu:"
        )
        w.y += 6f
        w.drawKeyValue("Nama Siswa", student.name)
        w.drawKeyValue("NIS / Kelas", "${student.nis} / Kelas ${student.grade}")
        w.drawKeyValue("Rekap Kehadiran", "Hadir: ${stat.hadir} | Izin: ${stat.izin} | Sakit: ${stat.sakit} | Alpa: ${stat.alpa} (dari ${stat.effectiveDays} hari efektif)")
        w.drawKeyValue("Persentase", "%.1f%% (Di bawah batas minimal 80%%)".format(stat.percentage))
        w.y += 8f
        w.drawParagraph(
            "Mengingat pentingnya kehadiran dalam proses pembelajaran, kami mengharap kehadiran Bapak/Ibu Orang Tua/Wali Murid pada:"
        )
        w.y += 4f
        w.drawKeyValue("Hari / Tanggal", summonDate)
        w.drawKeyValue("Waktu", "$summonTime WIB")
        w.drawKeyValue("Tempat", "Ruang Kepala Sekolah / BK SMP Muhammadiyah 1 Kota Cirebon")
        w.y += 8f
        w.drawParagraph(
            "Demikian surat pemanggilan ini kami sampaikan. Atas perhatian dan kerja sama Bapak/Ibu kami ucapkan terima kasih. Wassalamu'alaikum Warahmatullahi Wabarakatuh."
        )
        w.drawSignatureBlock(
            leftTitle = "Orang Tua / Wali Murid,",
            leftName = "______________________",
            rightTitle = "Kepala Sekolah,",
            rightName = "Ikhwan Maulana, S.Pd"
        )
        return w.finish()
    }

    fun generateParentSummonViolationPdf(
        context: Context,
        letterNumber: String,
        student: StudentEntity,
        violations: List<StudentViolationEntity>,
        summonDate: String,
        summonTime: String
    ): File {
        val w = PdfWriter(context, "Surat_Pemanggilan_Pelanggaran_${student.id}")
        w.drawDocTitle("SURAT PEMANGGILAN ORANG TUA / WALI MURID", "Nomor: $letterNumber")
        w.drawKeyValue("Lampiran", "Rekap Kronologis Pelanggaran Siswa")
        w.drawKeyValue("Perihal", "Pembinaan Disiplin Siswa (${violations.size}/5 Pelanggaran)")
        w.y += 8f
        w.drawParagraph("Assalamu'alaikum Warahmatullahi Wabarakatuh,", w.paintSubtitle)
        w.y += 4f
        w.drawParagraph(
            "Dengan hormat, berdasarkan catatan pembinaan kesiswaan SMP Muhammadiyah 1 Kota Cirebon, siswa berikut telah mencapai batas catatan pelanggaran tata tertib sekolah:"
        )
        w.y += 4f
        w.drawKeyValue("Nama Siswa", student.name)
        w.drawKeyValue("NIS / Kelas", "${student.nis} / Kelas ${student.grade}")
        w.y += 6f

        val cols = listOf(
            "No" to 26f,
            "Hari/Tgl/Bln" to 105f,
            "Jenis Pelanggaran" to 130f,
            "Kronologi Singkat" to 174f,
            "Pelapor" to 80f
        )
        w.drawTableHeader(cols)
        violations.forEachIndexed { idx, v ->
            w.drawTableRow(
                listOf(
                    (idx + 1).toString() to 26f,
                    "${v.dayName}, ${v.dateIso}\n(${v.monthName})" to 105f,
                    v.violationType to 130f,
                    v.chronology to 174f,
                    v.reportedByName.substringBefore(",") to 80f
                ),
                striped = idx % 2 == 1,
                highlightDanger = idx >= 4
            )
        }
        w.y += 8f
        w.drawParagraph("Sehubungan dengan hal tersebut, kami mengharap kehadiran Bapak/Ibu Orang Tua/Wali Murid pada:")
        w.drawKeyValue("Hari / Tanggal", summonDate)
        w.drawKeyValue("Waktu", "$summonTime WIB")
        w.drawKeyValue("Tempat", "Ruang Kepala Sekolah SMP Muhammadiyah 1 Kota Cirebon")
        w.y += 6f
        w.drawParagraph("Wassalamu'alaikum Warahmatullahi Wabarakatuh.")
        w.drawSignatureBlock(
            leftTitle = "Orang Tua / Wali Murid,",
            leftName = "______________________",
            rightTitle = "Kepala Sekolah,",
            rightName = "Ikhwan Maulana, S.Pd"
        )
        return w.finish()
    }

    fun generatePayrollSlipPdf(context: Context, payroll: PayrollEntity): File {
        val w = PdfWriter(context, "Slip_Gaji_${payroll.teacherId}_${payroll.periodMonth}")
        w.drawDocTitle(
            "SLIP GAJI RESMI GURU & TENAGA KEPENDIDIKAN",
            "Periode: ${TimeUtils.formatMonthYear(payroll.periodMonth)}"
        )
        w.drawKeyValue("Nama Lengkap", payroll.teacherName)
        w.drawKeyValue("Unit Kerja", "SMP Muhammadiyah 1 Kota Cirebon")
        w.drawKeyValue("Status Dokumen", if (payroll.published) "Diterbitkan / Sah" else "Draf Internal")
        w.y += 12f
        val cols = listOf("Komponen Penghasilan" to 335f, "Nominal (IDR)" to 180f)
        w.drawTableHeader(cols)
        w.drawTableRow(listOf("Gaji Pokok" to 335f, TimeUtils.formatCurrencyIdr(payroll.baseSalary) to 180f))
        w.drawTableRow(listOf("Tunjangan (Fungsional / Kinerja)" to 335f, TimeUtils.formatCurrencyIdr(payroll.allowance) to 180f), striped = true)
        w.drawTableRow(listOf("Potongan" to 335f, "- ${TimeUtils.formatCurrencyIdr(payroll.deduction)}" to 180f))
        w.drawTableRow(listOf("TOTAL GAJI BERSIH DITERIMA" to 335f, TimeUtils.formatCurrencyIdr(payroll.netSalary) to 180f), striped = true)
        w.y += 10f
        if (payroll.note.isNotBlank()) {
            w.drawKeyValue("Catatan", payroll.note)
        }
        w.drawSignatureBlock(
            leftTitle = "Penerima,",
            leftName = payroll.teacherName,
            rightTitle = "Bendahara / Admin Penggajian,",
            rightName = payroll.updatedBy,
            rightSub = "SMP Muhammadiyah 1 Kota Cirebon"
        )
        return w.finish()
    }

    fun generateMeetingAttendancePdf(
        context: Context,
        meeting: MeetingEntity,
        attendees: List<MeetingAttendanceEntity>
    ): File {
        val w = PdfWriter(context, "Daftar_Hadir_Rapat_${meeting.id}")
        w.drawDocTitle("DAFTAR HADIR RAPAT / EVALUASI BULANAN", meeting.title)
        w.drawKeyValue("Hari / Tanggal", TimeUtils.formatFullDate(meeting.dateIso))
        w.drawKeyValue("Waktu / Lokasi", "${meeting.timeHm} WIB — ${meeting.location}")
        w.drawKeyValue("Agenda", meeting.agenda)
        w.y += 8f
        val cols = listOf("No" to 32f, "Nama Guru / Tendik" to 253f, "Waktu Hadir" to 110f, "Keterangan" to 120f)
        w.drawTableHeader(cols)
        attendees.forEachIndexed { idx, a ->
            w.drawTableRow(
                listOf(
                    (idx + 1).toString() to 32f,
                    a.teacherName to 253f,
                    a.timestamp to 110f,
                    a.note to 120f
                ),
                striped = idx % 2 == 1
            )
        }
        w.drawSignatureBlock(
            rightTitle = "Pimpinan Rapat / Kepala Sekolah,",
            rightName = "Ikhwan Maulana, S.Pd"
        )
        return w.finish()
    }

    fun generateTeacherAttendanceRecapPdf(
        context: Context,
        rangeLabel: String,
        teacherLabel: String,
        records: List<AttendanceEntity>
    ): File {
        val w = PdfWriter(context, "Rekap_Kehadiran_Guru")
        w.drawDocTitle("REKAP KEHADIRAN & POIN KINERJA GURU", "$teacherLabel • $rangeLabel")
        val tepat = records.count { it.status == "TEPAT_WAKTU" }
        val telat = records.count { it.status == "TERLAMBAT" }
        val pulangCepat = records.count { it.status == "PULANG_CEPAT" }
        val totalPoin = records.sumOf { it.pointsEarned }
        w.drawParagraph(
            "Total Hadir: ${records.size}  |  Tepat Waktu: $tepat  |  Terlambat: $telat  |  Pulang Cepat: $pulangCepat  |  Total Poin: $totalPoin",
            w.paintSubtitle
        )
        w.y += 6f
        val cols = listOf(
            "No" to 26f,
            "Tanggal" to 72f,
            "Nama Guru" to 145f,
            "Masuk" to 48f,
            "Pulang" to 48f,
            "Status" to 82f,
            "Poin" to 38f,
            "Ket" to 56f
        )
        w.drawTableHeader(cols)
        records.forEachIndexed { idx, r ->
            w.drawTableRow(
                listOf(
                    (idx + 1).toString() to 26f,
                    r.dateIso to 72f,
                    r.teacherName to 145f,
                    (r.checkInTime ?: "-") to 48f,
                    (r.checkOutTime ?: "-") to 48f,
                    r.status.replace("_", " ") to 82f,
                    (if (r.pointsEarned >= 0) "+${r.pointsEarned}" else r.pointsEarned.toString()) to 38f,
                    (r.lateReason ?: "-") to 56f
                ),
                striped = idx % 2 == 1,
                highlightDanger = r.status == "TERLAMBAT"
            )
        }
        w.drawSignatureBlock(
            rightTitle = "Kepala Sekolah,",
            rightName = "Ikhwan Maulana, S.Pd"
        )
        return w.finish()
    }

    fun generateExitPermitPdf(
        context: Context,
        monthLabel: String,
        permits: List<StudentExitPermitEntity>
    ): File {
        val w = PdfWriter(context, "Riwayat_Izin_Keluar_Siswa")
        w.drawDocTitle("LAPORAN RIWAYAT IZIN KELUAR SISWA", "Periode: $monthLabel")
        val cols = listOf(
            "No" to 26f,
            "Tanggal" to 68f,
            "Nama Siswa" to 125f,
            "Kls" to 28f,
            "Alasan" to 105f,
            "Keluar/Kembali" to 70f,
            "Status" to 55f,
            "Guru" to 38f
        )
        w.drawTableHeader(cols)
        permits.forEachIndexed { idx, p ->
            w.drawTableRow(
                listOf(
                    (idx + 1).toString() to 26f,
                    p.dateIso to 68f,
                    p.studentName to 125f,
                    p.grade.toString() to 28f,
                    p.reason to 105f,
                    "${p.exitTimeHm} / ${p.returnTimeHm ?: "-"}" to 70f,
                    p.status.replace("_", " ") to 55f,
                    p.grantedByName.substringBefore(" ") to 38f
                ),
                striped = idx % 2 == 1
            )
        }
        w.drawSignatureBlock(
            leftTitle = "Bagian Kesiswaan,",
            leftName = "Fagin Zaedan Yasfi, S.Pd",
            rightTitle = "Mengetahui, Kepala Sekolah,",
            rightName = "Ikhwan Maulana, S.Pd"
        )
        return w.finish()
    }
}
