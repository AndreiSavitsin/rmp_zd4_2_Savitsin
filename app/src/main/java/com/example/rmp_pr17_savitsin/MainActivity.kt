package com.example.rmp_pr17_savitsin

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)

        if (currentFragment == null)
        {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, InfoFragment())
                .commit()
        }

    }
}