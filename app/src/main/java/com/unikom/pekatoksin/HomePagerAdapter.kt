package com.unikom.pekatoksin

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter


class HomePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeFragment()      // fragment_home.xml
            1 -> ProfilTimFragment() // fragment_profil_tim.xml
            else -> HomeFragment()
        }
    }
}
