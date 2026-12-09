package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class SupabaseConfigurationException(message: String) : IllegalStateException(message)

object SupabaseClient {

  @Volatile private var cachedConfig: Pair<String, String>? = null
  @Volatile private var cachedService: SupabaseApiService? = null

  fun normalizeBaseUrl(rawUrl: String): String {
    var clean = rawUrl.trim().trim('"', '\'').trim().trimEnd('/')
    if (clean.endsWith("/rest/v1", ignoreCase = true)) {
      clean = clean.dropLast("/rest/v1".length).trimEnd('/')
    }
    return clean
  }

  fun createService(
    rawUrl: String = BuildConfig.SUPABASE_URL,
    rawKey: String = BuildConfig.SUPABASE_KEY,
  ): Result<SupabaseApiService> {
    val cleanUrl = normalizeBaseUrl(rawUrl)
    val cleanKey = rawKey.trim().trim('"', '\'').trim()

    if (
      cleanUrl.isEmpty() ||
        cleanKey.isEmpty() ||
        cleanUrl == "SUPABASE_URL_DEFAULT_VALUE" ||
        cleanKey == "SUPABASE_KEY_DEFAULT_VALUE"
    ) {
      return Result.failure(
        SupabaseConfigurationException(
          "Supabase configuration is missing. Add SUPABASE_URL and SUPABASE_KEY in AI Studio Secrets (or local .env) and rebuild.",
        ),
      )
    }

    val parsedUrl = cleanUrl.toHttpUrlOrNull()
    if (
      parsedUrl == null ||
        parsedUrl.scheme != "https" ||
        parsedUrl.host.isBlank() ||
        parsedUrl.query != null ||
        parsedUrl.fragment != null
    ) {
      return Result.failure(
        SupabaseConfigurationException(
          "Invalid SUPABASE_URL. Expected a valid https://<project-ref>.supabase.co base URL.",
        ),
      )
    }

    if (parsedUrl.host.equals("supabase.com", ignoreCase = true) ||
      parsedUrl.host.equals("app.supabase.com", ignoreCase = true)
    ) {
      return Result.failure(
        SupabaseConfigurationException(
          "SUPABASE_URL points to the Supabase Dashboard. Use your Project API URL (https://<project-ref>.supabase.co) from Project Settings → Data API.",
        ),
      )
    }

    val configKey = cleanUrl to cleanKey
    cachedService?.let { existing ->
      if (cachedConfig == configKey) {
        return Result.success(existing)
      }
    }

    synchronized(this) {
      cachedService?.let { existing ->
        if (cachedConfig == configKey) {
          return Result.success(existing)
        }
      }

      val authInterceptor = Interceptor { chain ->
        val request =
          chain
            .request()
            .newBuilder()
            .header("apikey", cleanKey)
            .header("Authorization", "Bearer $cleanKey")
            .header("Accept", "application/json")
            .build()
        chain.proceed(request)
      }

      val okHttpClient =
        OkHttpClient.Builder()
          .addInterceptor(authInterceptor)
          .connectTimeout(15, TimeUnit.SECONDS)
          .readTimeout(20, TimeUnit.SECONDS)
          .build()

      val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

      val retrofit =
        Retrofit.Builder()
          .baseUrl("$cleanUrl/")
          .client(okHttpClient)
          .addConverterFactory(MoshiConverterFactory.create(moshi))
          .build()

      val service = retrofit.create(SupabaseApiService::class.java)
      cachedConfig = configKey
      cachedService = service
      return Result.success(service)
    }
  }
}
