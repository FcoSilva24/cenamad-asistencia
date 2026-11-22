package com.example.myapp.repository

import com.example.myapp.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Crea una sola instancia de Retrofit para toda la app. */
object ApiCliente {

    val servicio: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.API_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
