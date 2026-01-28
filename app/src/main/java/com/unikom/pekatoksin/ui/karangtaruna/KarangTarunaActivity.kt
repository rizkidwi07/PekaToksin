package com.unikom.pekatoksin.ui.karangtaruna

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.unikom.pekatoksin.HomeContainerFragment // BARU: import HomeContainerFragment
import com.unikom.pekatoksin.R
import com.unikom.pekatoksin.ui.auth.LoginActivity
import com.unikom.pekatoksin.ui.common.datamaster.DataMasterFragment
import com.unikom.pekatoksin.ui.common.laporan.LaporanFragment
// HAPUS: import com.unikom.pekatoksin.ui.karangtaruna.fragments.HomeKarangTarunaFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class KarangTarunaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_karang_taruna)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav_karang_taruna)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                // DIUBAH: Muat HomeContainerFragment, bukan HomeKarangTarunaFragment
                R.id.navigation_home_karang_taruna -> loadFragment(HomeContainerFragment())
                R.id.navigation_data_master -> loadFragment(DataMasterFragment())
                R.id.navigation_laporan -> loadFragment(LaporanFragment())
                R.id.navigation_logout -> {
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }
            true
        }

        // DIUBAH: Muat HomeContainerFragment sebagai default
        loadFragment(HomeContainerFragment())
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container_karang_taruna, fragment)
            .commit()
    }
}