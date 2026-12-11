package com.example.belajarmobile

import retrofit2.http.GET

// Pertemuan 11 — Penggunaan Coroutine (`suspend fun`)
// Mengubah pengambilan data dari Call<List<User>> (Callback) menjadi `suspend fun`
// sehingga Retrofit secara otomatis mendukung eksekusi asynchronous Coroutine.
interface ApiService {
    @GET("users")
    suspend fun getUsers(): List<User>
}
