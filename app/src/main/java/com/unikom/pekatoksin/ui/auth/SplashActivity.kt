package com.unikom.pekatoksin.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.unikom.pekatoksin.ui.utils.FirebaseUtils
import com.unikom.pekatoksin.MainActivity
import com.unikom.pekatoksin.ui.karangtaruna.KarangTarunaActivity
import com.unikom.pekatoksin.ui.kantordesa.KantorDesaActivity
import com.unikom.pekatoksin.ui.auth.LoginActivity

class SplashActivity : AppCompatActivity() {
    private val auth = FirebaseUtils.auth
    private val db = FirebaseUtils.db

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val user = auth.currentUser
        if (user != null) {
            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { doc ->
                    val peran = doc.getString("peran")?.lowercase()
                    val intent = when (peran) {
                        "warga" -> Intent(this, MainActivity::class.java)
                        "karang_taruna" -> Intent(this, KarangTarunaActivity::class.java)
                        "kantor_desa" -> Intent(this, KantorDesaActivity::class.java)
                        else -> Intent(this, LoginActivity::class.java)
                    }
                    startActivity(intent)
                    // PINDAHKAN finish() KE SINI
                    finish()
                }
                .addOnFailureListener {
                    // Jika gagal ambil data, lempar ke Login
                    Toast.makeText(this, "Gagal memuat data pengguna, silakan login kembali.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    // DAN finish() DI SINI JUGA
                    finish()
                }
        } else {
            // Jika tidak ada user, langsung ke Login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}