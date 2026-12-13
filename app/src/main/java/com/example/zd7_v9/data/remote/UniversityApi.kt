package com.example.zd7_v9.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import com.google.gson.annotations.SerializedName

// Модель данных, которая приходит от API
data class UniversityDto(
    @SerializedName("name") val name: String,
    @SerializedName("country") val country: String,
    @SerializedName("web_pages") val webPages: List<String>?,
    @SerializedName("domains") val domains: List<String>?
)

// Интерфейс запросов
interface UniversityApi {
    @GET("search")
    suspend fun getUniversities(
        @Query("country") country: String = "Belarus"
    ): List<UniversityDto>
}

// Настройка Retrofit
object RetrofitClient {
    private const val BASE_URL = "http://universities.hipolabs.com/"

    val api: UniversityApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UniversityApi::class.java)
    }
}