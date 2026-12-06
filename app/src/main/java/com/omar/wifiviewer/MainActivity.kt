package com.omar.wifiviewer

import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private lateinit var resultView: TextView
    private var userService: IUserService? = null
    private val REQUEST_CODE = 1001

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) bindUserService()
            else Toast.makeText(this, "الصلاحية اتمنعت", Toast.LENGTH_SHORT).show()
        }
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            userService = IUserService.Stub.asInterface(binder)
            try {
                resultView.text = userService?.readWifiConfig() ?: "فشل القراءة"
            } catch (e: Exception) {
                resultView.text = "خطأ: ${e.message}"
            }
        }
        override fun onServiceDisconnected(name: ComponentName) { userService = null }
    }

    private val userServiceArgs = Shizuku.UserServiceArgs(
        ComponentName(BuildConfig.APPLICATION_ID, UserService::class.java.name)
    ).daemon(false).processNameSuffix("service").debuggable(false).version(1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        resultView = findViewById(R.id.resultView)
        findViewById<Button>(R.id.showButton).setOnClickListener { checkPermissionAndRun() }
    }

    private fun checkPermissionAndRun() {
        if (Shizuku.isPreV11()) {
            Toast.makeText(this, "نسخة شيزوكو قديمة", Toast.LENGTH_SHORT).show()
            return
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) bindUserService()
        else {
            Shizuku.addRequestPermissionResultListener(permissionListener)
            Shizuku.requestPermission(REQUEST_CODE)
        }
    }

    private fun bindUserService() {
        Shizuku.bindUserService(userServiceArgs, connection)
    }
}
