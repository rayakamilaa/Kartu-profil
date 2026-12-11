package com.example.belajarmobile

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Pertemuan 11 — Pemrograman Asinkron Dasar dengan Coroutine:
// 1. Mengubah proses Callback (enqueue) menjadi Coroutine (`suspend fun`).
// 2. Menggunakan `lifecycleScope.launch` & `withContext(Dispatchers.IO)`.
// 3. Menerapkan `try-catch-finally` dengan penanganan `CancellationException` terpisah.
// 4. Mencegah klik ganda & mendukung cancellation saat tombol Kembali ditekan tanpa pesan error palsu.
// 5. Menyediakan tombol "Muat Ulang" (langsung) dan "Simulasi (3 Detik)" yang disembunyikan saat loading dan ditampilkan kembali di `finally`.
class UserListActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatusUser: TextView
    private lateinit var layoutTombolAksi: View
    private lateinit var btnMuatUlang: Button
    private lateinit var btnSimulasi: Button

    private var fetchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        rvUsers = findViewById(R.id.rvUsers)
        progressBar = findViewById(R.id.progressBar)
        tvStatusUser = findViewById(R.id.tvStatusUser)
        layoutTombolAksi = findViewById(R.id.layoutTombolAksi)
        btnMuatUlang = findViewById(R.id.btnMuatUlang)
        btnSimulasi = findViewById(R.id.btnSimulasi)

        rvUsers.layoutManager = LinearLayoutManager(this)

        // Muat data API otomatis saat activity pertama kali dibuka
        muatDataUserCoroutine()

        // Tombol Muat Ulang API secara langsung tanpa delay
        btnMuatUlang.setOnClickListener {
            muatDataUserCoroutine()
        }

        // Pertemuan 11 — Tugas Eksplorasi: Simulasi proses lama 3 detik lalu panggil API JSONPlaceholder
        btnSimulasi.setOnClickListener {
            jalankanSimulasiCoroutine()
        }
    }

    /**
     * Pertemuan 11 — Mengambil data pengguna secara langsung menggunakan Coroutine (tanpa delay)
     */
    private fun muatDataUserCoroutine() {
        // Cegah eksekusi ganda jika coroutine sebelumnya masih berjalan
        if (fetchJob?.isActive == true) return

        fetchJob = lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            layoutTombolAksi.visibility = View.GONE // Sembunyikan kedua tombol selama proses loading
            rvUsers.visibility = View.GONE
            rvUsers.adapter = null
            tvStatusUser.text = "Memuat data..."

            try {
                // Memanggil suspend fun di Dispatchers.IO (Thread Latar Belakang)
                val users = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getUsers()
                }

                if (users.isNotEmpty()) {
                    tvStatusUser.text = ""
                    rvUsers.adapter = UserAdapter(users)
                    rvUsers.visibility = View.VISIBLE
                } else {
                    tvStatusUser.text = "Data pengguna tidak ditemukan"
                    rvUsers.visibility = View.GONE
                }
            } catch (e: CancellationException) {
                // Tangani CancellationException secara terpisah & lempar kembali agar coroutine cancellation berjalan normal
                throw e
            } catch (e: Exception) {
                // Penanganan kondisi offline / error jaringan nyata
                rvUsers.visibility = View.GONE
                rvUsers.adapter = null
                tvStatusUser.text = "Gagal memuat data: ${e.message}"
                Toast.makeText(this@UserListActivity, "Periksa koneksi internet", Toast.LENGTH_SHORT).show()
            } finally {
                // Dipastikan SELALU dieksekusi: sembunyikan ProgressBar & tampilkan kembali kedua tombol
                progressBar.visibility = View.GONE
                layoutTombolAksi.visibility = View.VISIBLE
            }
        }
    }

    /**
     * Pertemuan 11 — Tugas Eksplorasi: Simulasi jaringan lambat (delay 3 detik) menggunakan Coroutine,
     * kemudian secara nyata memanggil API JSONPlaceholder untuk mengambil daftar pengguna.
     */
    private fun jalankanSimulasiCoroutine() {
        // Cegah eksekusi ganda jika coroutine sebelumnya masih berjalan
        if (fetchJob?.isActive == true) return

        fetchJob = lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            layoutTombolAksi.visibility = View.GONE // Sembunyikan kedua tombol selama proses simulasi
            rvUsers.visibility = View.GONE
            rvUsers.adapter = null
            tvStatusUser.text = "Simulasi jaringan lambat (3 detik)..."

            try {
                // 1. Jalankan delay 3 detik di background thread (Dispatchers.IO) tanpa membekukan UI
                withContext(Dispatchers.IO) {
                    delay(3000)
                }

                // 2. Update status & panggil API JSONPlaceholder secara nyata
                tvStatusUser.text = "Memuat data..."
                val users = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getUsers()
                }

                // 3. Jika API berhasil, tampilkan data pengguna di RecyclerView & Toast persis sesuai instruksi
                if (users.isNotEmpty()) {
                    tvStatusUser.text = ""
                    rvUsers.adapter = UserAdapter(users)
                    rvUsers.visibility = View.VISIBLE
                    Toast.makeText(this@UserListActivity, "Simulasi selesai, data berhasil dimuat!", Toast.LENGTH_SHORT).show()
                } else {
                    tvStatusUser.text = "Data pengguna tidak ditemukan"
                    rvUsers.visibility = View.GONE
                }

            } catch (e: CancellationException) {
                // Tangani CancellationException secara terpisah & lempar kembali saat tombol Back ditekan saat loading
                throw e
            } catch (e: Exception) {
                // 4. Jika internet mati atau API gagal
                rvUsers.visibility = View.GONE
                rvUsers.adapter = null
                tvStatusUser.text = "Gagal memuat data: ${e.message}"
                Toast.makeText(this@UserListActivity, "Periksa koneksi internet", Toast.LENGTH_SHORT).show()
            } finally {
                // 5. Dipastikan SELALU dieksekusi untuk menyembunyikan ProgressBar & menampilkan kembali kedua tombol
                progressBar.visibility = View.GONE
                layoutTombolAksi.visibility = View.VISIBLE
            }
        }
    }
}
