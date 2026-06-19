package com.taskmanager.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.taskmanager.R
import com.taskmanager.adapter.ViewPagerAdapter

/**
 * 主 Activity
 * 包含两个 Tab：今日任务、全部任务
 */
class MainActivity : AppCompatActivity() {

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
    private lateinit var viewPagerAdapter: ViewPagerAdapter

    private val tabTitles = arrayOf("今日任务", "全部任务")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupViewPager()
        setupTabLayout()
    }

    private fun initViews() {
        tabLayout = findViewById(R.id.tabLayout)
        viewPager = findViewById(R.id.viewPager)
    }

    private fun setupViewPager() {
        viewPagerAdapter = ViewPagerAdapter(this)
        viewPager.adapter = viewPagerAdapter

        // 页面切换时刷新对应页面的数据
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                refreshCurrentFragment(position)
            }
        })
    }

    private fun setupTabLayout() {
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
    }

    /**
     * 刷新当前页面的任务数据
     */
    private fun refreshCurrentFragment(position: Int) {
        val fragment = supportFragmentManager.findFragmentByTag("f$position")
        when (fragment) {
            is TodayTasksFragment -> fragment.refreshTasks()
            is AllTasksFragment -> fragment.refreshTasks()
        }
    }
}
