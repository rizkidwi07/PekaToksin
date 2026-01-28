package com.unikom.pekatoksin.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.unikom.pekatoksin.R

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var spinnerRole: Spinner
    private lateinit var etNama: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etNoHP: EditText
    private lateinit var spinnerRW: Spinner
    private lateinit var etJabatanKT: EditText
    private lateinit var etJabatanKD: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvGoToLogin: TextView // Deklarasi sudah benar

    private lateinit var layoutWarga: LinearLayout
    private lateinit var layoutKarangTaruna: LinearLayout
    private lateinit var layoutKantorDesa: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        spinnerRole = findViewById(R.id.spinnerRole)
        etNama = findViewById(R.id.etNama)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etNoHP = findViewById(R.id.etNoHP)
        spinnerRW = findViewById(R.id.spinnerRW)
        etJabatanKT = findViewById(R.id.etJabatanKT)
        etJabatanKD = findViewById(R.id.etJabatanKD)
        btnRegister = findViewById(R.id.btnRegister)
        tvGoToLogin = findViewById(R.id.tvGoToLogin) // Inisialisasi sudah benar

        layoutWarga = findViewById(R.id.layoutWarga)
        layoutKarangTaruna = findViewById(R.id.layoutKarangTaruna)
        layoutKantorDesa = findViewById(R.id.layoutKantorDesa)

        spinnerRole.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                when (spinnerRole.selectedItem.toString()) {
                    "Warga" -> {
                        layoutWarga.visibility = View.VISIBLE
                        layoutKarangTaruna.visibility = View.GONE
                        layoutKantorDesa.visibility = View.GONE
                    }
                    "Karang Taruna" -> {
                        layoutWarga.visibility = View.GONE
                        layoutKarangTaruna.visibility = View.VISIBLE
                        layoutKantorDesa.visibility = View.GONE
                    }
                    "Kantor Desa" -> {
                        layoutWarga.visibility = View.GONE
                        layoutKarangTaruna.visibility = View.GONE
                        layoutKantorDesa.visibility = View.VISIBLE
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        btnRegister.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val nohp = etNoHP.text.toString().trim()

            val selectedRole = spinnerRole.selectedItem.toString()
            val roleKey = selectedRole.lowercase().replace(" ", "_")

            val rw = if (selectedRole == "Warga") spinnerRW.selectedItem.toString() else null
            val jabatan = when (selectedRole) {
                "Karang Taruna" -> etJabatanKT.text.toString().trim()
                "Kantor Desa" -> etJabatanKD.text.toString().trim()
                else -> null
            }

            if (nama.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid
                    val userData = hashMapOf(
                        "uid" to uid,
                        "nama" to nama,
                        "email" to email,
                        "peran" to roleKey,
                        "rw" to rw,
                        "no_hp" to nohp,
                        "jabatan" to jabatan,
                        "created_at" to System.currentTimeMillis()
                    )

                    db.collection("users").document(uid!!).set(userData).addOnSuccessListener {
                        Toast.makeText(this, "Registrasi Berhasil", Toast.LENGTH_SHORT).show()
                        finish()
                    }.addOnFailureListener {
                        Toast.makeText(this, "Gagal menyimpan data: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        tvGoToLogin.setOnClickListener {
            // Pindah ke LoginActivity saat teks diklik
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            // Tutup halaman register agar tidak bisa kembali dengan tombol back
            finish()
        }
    }
}