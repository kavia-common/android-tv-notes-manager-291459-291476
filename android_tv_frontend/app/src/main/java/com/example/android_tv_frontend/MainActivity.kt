package com.example.android_tv_frontend

import android.os.Bundle
import android.view.KeyEvent
import androidx.fragment.app.FragmentActivity
import com.example.android_tv_frontend.ui.HomeFragment

/**
 * Main Activity hosting fragments for the Notes TV app.
 * Uses FragmentActivity per Leanback guidance and supports D-pad navigation.
 */
class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commitNow()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Allow fragments to handle keys where appropriate; fall back to default.
        return super.onKeyDown(keyCode, event)
    }
}
