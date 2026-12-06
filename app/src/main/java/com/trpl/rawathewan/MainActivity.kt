package com.trpl.rawathewan

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.trpl.rawathewan.databinding.ActivityMainBinding
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.trpl.rawathewan.notifikasi.Pengingat
import com.trpl.rawathewan.ui.jadwal.JadwalViewModel

class MainActivity : AppCompatActivity() {

    companion object {
        private val TUJUAN_TAB = setOf(
            R.id.daftarHewanFragment,
            R.id.daftarJadwalFragment,
            R.id.hariIniFragment,
            R.id.cariPakanFragment
        )
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var appBarConfig: AppBarConfiguration

    private val vmJadwal: JadwalViewModel by viewModels()

    private val izinNotifikasi =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private fun siapkanPengingat() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            izinNotifikasi.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        vmJadwal.daftar.observe(this) { Pengingat.sinkron(this, it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bar.left, 0, bar.right, bar.bottom)
            binding.toolbar.setPadding(0, bar.top, 0, 0)
            insets
        }

        val navHost = supportFragmentManager
            .findFragmentById(R.id.navHost) as NavHostFragment
        val navController = navHost.navController

        appBarConfig = AppBarConfiguration(TUJUAN_TAB)
        setupActionBarWithNavController(navController, appBarConfig)
        binding.bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, tujuan, _ ->
            binding.bottomNav.visibility =
                if (tujuan.id in TUJUAN_TAB) View.VISIBLE else View.GONE
        }

        siapkanPengingat()
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = (supportFragmentManager
            .findFragmentById(R.id.navHost) as NavHostFragment).navController
        return navController.navigateUp(appBarConfig) || super.onSupportNavigateUp()
    }
}