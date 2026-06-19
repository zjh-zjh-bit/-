package com.taskmanager.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.taskmanager.ui.AllTasksFragment
import com.taskmanager.ui.TodayTasksFragment

/**
 * ViewPager2 适配器
 * 用于切换当天任务和全部任务两个页面
 */
class ViewPagerAdapter(fragmentActivity: FragmentActivity) :
    FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TodayTasksFragment()
            1 -> AllTasksFragment()
            else -> TodayTasksFragment()
        }
    }
}
