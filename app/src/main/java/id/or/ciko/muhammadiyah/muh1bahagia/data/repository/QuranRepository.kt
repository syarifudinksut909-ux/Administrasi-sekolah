package id.or.ciko.muhammadiyah.muh1bahagia.data.repository

import com.squareup.moshi.Types
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.CachedSurahDao
import id.or.ciko.muhammadiyah.muh1bahagia.data.local.CachedSurahEntity
import id.or.ciko.muhammadiyah.muh1bahagia.data.model.IslamicContent
import id.or.ciko.muhammadiyah.muh1bahagia.data.remote.EquranAyahDto
import id.or.ciko.muhammadiyah.muh1bahagia.data.remote.QuranRetrofitFactory
import kotlinx.coroutines.flow.Flow

data class SurahSummary(
    val number: Int,
    val nameArabic: String,
    val nameLatin: String,
    val translationId: String,
    val revelationPlace: String,
    val numberOfAyahs: Int
)

data class AyahItem(
    val number: Int,
    val arabic: String,
    val latin: String,
    val translation: String
)

class QuranRepository(
    private val cachedSurahDao: CachedSurahDao
) {
    private val ayahListType = Types.newParameterizedType(List::class.java, EquranAyahDto::class.java)
    private val ayahAdapter = QuranRetrofitFactory.moshi.adapter<List<EquranAyahDto>>(ayahListType)

    val cachedSurahsFlow: Flow<List<CachedSurahEntity>> = cachedSurahDao.observeAll()

    suspend fun fetchSurahList(): Result<List<SurahSummary>> {
        val local = cachedSurahDao.getAll()
        val remotePrimary = runCatching {
            val res = QuranRetrofitFactory.equranApi.getSurahList()
            res.data.map {
                SurahSummary(
                    number = it.nomor,
                    nameArabic = it.nama,
                    nameLatin = it.namaLatin,
                    translationId = it.arti,
                    revelationPlace = it.tempatTurun,
                    numberOfAyahs = it.jumlahAyat
                )
            }
        }
        if (remotePrimary.isSuccess && remotePrimary.getOrThrow().isNotEmpty()) {
            val list = remotePrimary.getOrThrow()
            val existingDetails = local.associate { it.number to it.detailJson }
            cachedSurahDao.upsertAll(
                list.map {
                    CachedSurahEntity(
                        number = it.number,
                        nameArabic = it.nameArabic,
                        nameLatin = it.nameLatin,
                        translationId = it.translationId,
                        revelationPlace = it.revelationPlace,
                        numberOfAyahs = it.numberOfAyahs,
                        detailJson = existingDetails[it.number] ?: ""
                    )
                }
            )
            return Result.success(list)
        }

        val remoteFallback = runCatching {
            val res = QuranRetrofitFactory.alquranCloudApi.getSurahList()
            res.data.map {
                SurahSummary(
                    number = it.number,
                    nameArabic = it.name,
                    nameLatin = it.englishName,
                    translationId = it.englishNameTranslation,
                    revelationPlace = it.revelationType,
                    numberOfAyahs = it.numberOfAyahs
                )
            }
        }
        if (remoteFallback.isSuccess && remoteFallback.getOrThrow().isNotEmpty()) {
            val list = remoteFallback.getOrThrow()
            val existingDetails = local.associate { it.number to it.detailJson }
            cachedSurahDao.upsertAll(
                list.map {
                    CachedSurahEntity(
                        number = it.number,
                        nameArabic = it.nameArabic,
                        nameLatin = it.nameLatin,
                        translationId = it.translationId,
                        revelationPlace = it.revelationPlace,
                        numberOfAyahs = it.numberOfAyahs,
                        detailJson = existingDetails[it.number] ?: ""
                    )
                }
            )
            return Result.success(list)
        }

        if (local.isNotEmpty()) {
            return Result.success(
                local.map {
                    SurahSummary(
                        it.number, it.nameArabic, it.nameLatin,
                        it.translationId, it.revelationPlace, it.numberOfAyahs
                    )
                }
            )
        }

        // Offline fallback using bundled 114 surah names
        val fallbackList = IslamicContent.offlineSurahNames.mapIndexed { idx, name ->
            SurahSummary(
                number = idx + 1,
                nameArabic = "",
                nameLatin = name,
                translationId = "Mode Offline — hubungkan internet untuk mengunduh ayat",
                revelationPlace = "Al-Qur'an",
                numberOfAyahs = 0
            )
        }
        return Result.success(fallbackList)
    }

    suspend fun fetchSurahDetail(surahNumber: Int): Result<List<AyahItem>> {
        val cached = cachedSurahDao.getByNumber(surahNumber)
        if (cached != null && cached.detailJson.isNotBlank()) {
            val parsed = runCatching { ayahAdapter.fromJson(cached.detailJson) }.getOrNull()
            if (!parsed.isNullOrEmpty()) {
                return Result.success(parsed.map { AyahItem(it.nomorAyat, it.teksArab, it.teksLatin, it.teksIndonesia) })
            }
        }

        val primary = runCatching {
            val res = QuranRetrofitFactory.equranApi.getSurahDetail(surahNumber)
            val data = res.data ?: throw IllegalStateException("Data surah kosong")
            val json = ayahAdapter.toJson(data.ayat)
            cachedSurahDao.upsert(
                CachedSurahEntity(
                    number = data.nomor,
                    nameArabic = data.nama,
                    nameLatin = data.namaLatin,
                    translationId = data.arti,
                    revelationPlace = data.tempatTurun,
                    numberOfAyahs = data.jumlahAyat,
                    detailJson = json
                )
            )
            data.ayat.map { AyahItem(it.nomorAyat, it.teksArab, it.teksLatin, it.teksIndonesia) }
        }
        if (primary.isSuccess) return primary

        val fallback = runCatching {
            val res = QuranRetrofitFactory.alquranCloudApi.getSurahDetail(surahNumber)
            val data = res.data ?: throw IllegalStateException("Data surah fallback kosong")
            val mapped = data.ayahs.map {
                EquranAyahDto(it.numberInSurah, it.text, "", "Terjemahan Bahasa Indonesia memerlukan akses equran.id")
            }
            if (cached != null) {
                cachedSurahDao.upsert(cached.copy(detailJson = ayahAdapter.toJson(mapped)))
            }
            mapped.map { AyahItem(it.nomorAyat, it.teksArab, it.teksLatin, it.teksIndonesia) }
        }
        if (fallback.isSuccess) return fallback

        return Result.failure(
            IllegalStateException("Gagal memuat ayat. Pastikan perangkat terhubung internet untuk pengunduhan pertama.")
        )
    }
}
