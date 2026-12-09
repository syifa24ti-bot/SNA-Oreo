package com.example.snaoreo.golaundry.scanner

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class LaundryScannerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> LaundryCaptureFragment()
            1 -> LaundryQrGenerateFragment()
            else -> LaundryQrScanFragment()
        }
    }
}