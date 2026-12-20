package id.or.ciko.muhammadiyah.muh1bahagia.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = false)
data class EquranListResponse(
    val code: Int = 200,
    val message: String = "",
    val data: List<EquranSurahDto> = emptyList()
)

@JsonClass(generateAdapter = false)
data class EquranSurahDto(
    val nomor: Int = 0,
    val nama: String = "",
    val namaLatin: String = "",
    val jumlahAyat: Int = 0,
    val tempatTurun: String = "",
    val arti: String = ""
)

@JsonClass(generateAdapter = false)
data class EquranDetailResponse(
    val code: Int = 200,
    val data: EquranSurahDetailDto? = null
)

@JsonClass(generateAdapter = false)
data class EquranSurahDetailDto(
    val nomor: Int = 0,
    val nama: String = "",
    val namaLatin: String = "",
    val jumlahAyat: Int = 0,
    val tempatTurun: String = "",
    val arti: String = "",
    val ayat: List<EquranAyahDto> = emptyList()
)

@JsonClass(generateAdapter = false)
data class EquranAyahDto(
    val nomorAyat: Int = 0,
    val teksArab: String = "",
    val teksLatin: String = "",
    val teksIndonesia: String = ""
)

// Fallback API: api.alquran.cloud
@JsonClass(generateAdapter = false)
data class AlquranCloudListResponse(
    val code: Int = 200,
    val data: List<AlquranCloudSurahDto> = emptyList()
)

@JsonClass(generateAdapter = false)
data class AlquranCloudSurahDto(
    val number: Int = 0,
    val name: String = "",
    val englishName: String = "",
    val englishNameTranslation: String = "",
    val numberOfAyahs: Int = 0,
    val revelationType: String = ""
)

@JsonClass(generateAdapter = false)
data class AlquranCloudDetailResponse(
    val code: Int = 200,
    val data: AlquranCloudDetailData? = null
)

@JsonClass(generateAdapter = false)
data class AlquranCloudDetailData(
    val number: Int = 0,
    val name: String = "",
    val englishName: String = "",
    @Json(name = "ayahs") val ayahs: List<AlquranCloudAyahDto> = emptyList()
)

@JsonClass(generateAdapter = false)
data class AlquranCloudAyahDto(
    val numberInSurah: Int = 0,
    val text: String = ""
)

interface EquranApiService {
    @GET("api/v2/surat")
    suspend fun getSurahList(): EquranListResponse

    @GET("api/v2/surat/{number}")
    suspend fun getSurahDetail(@Path("number") number: Int): EquranDetailResponse
}

interface AlquranCloudApiService {
    @GET("v1/surah")
    suspend fun getSurahList(): AlquranCloudListResponse

    @GET("v1/surah/{number}")
    suspend fun getSurahDetail(@Path("number") number: Int): AlquranCloudDetailResponse
}

object QuranRetrofitFactory {
    val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    val equranApi: EquranApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://equran.id/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(EquranApiService::class.java)
    }

    val alquranCloudApi: AlquranCloudApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlquranCloudApiService::class.java)
    }
}
