package com.taskmanager.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 日期工具类
 */
object DateUtil {

    private const val DATE_FORMAT = "yyyy-MM-dd"
    private const val DISPLAY_DATE_FORMAT = "yyyy年MM月dd日"
    private const val DISPLAY_DATE_FORMAT_WITH_WEEK = "MM月dd日 EEEE"

    /**
     * 获取今天的日期字符串（yyyy-MM-dd 格式）
     */
    fun getTodayDate(): String {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return sdf.format(Date())
    }

    /**
     * 格式化日期为显示格式
     */
    fun formatDateForDisplay(dateStr: String): String {
        return try {
            val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
            val date = sdf.parse(dateStr)
            val displaySdf = SimpleDateFormat(DISPLAY_DATE_FORMAT, Locale.CHINA)
            displaySdf.format(date ?: Date())
        } catch (e: Exception) {
            dateStr
        }
    }

    /**
     * 格式化日期为带星期的显示格式
     */
    fun formatDateWithWeek(dateStr: String): String {
        return try {
            val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
            val date = sdf.parse(dateStr)
            val displaySdf = SimpleDateFormat(DISPLAY_DATE_FORMAT_WITH_WEEK, Locale.CHINA)
            displaySdf.format(date ?: Date())
        } catch (e: Exception) {
            dateStr
        }
    }

    /**
     * 判断是否是今天
     */
    fun isToday(dateStr: String): Boolean {
        return dateStr == getTodayDate()
    }

    /**
     * 获取昨天的日期
     */
    fun getYesterdayDate(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return sdf.format(calendar.time)
    }

    /**
     * 获取明天的日期
     */
    fun getTomorrowDate(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return sdf.format(calendar.time)
    }

    /**
     * 计算距离今天的天数
     * @param dateStr 日期字符串（yyyy-MM-dd格式）
     * @return 天数差（负数表示过去，正数表示未来，0表示今天）
     */
    fun getDaysFromToday(dateStr: String): Long {
        return try {
            val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
            val targetDate = sdf.parse(dateStr)
            val today = sdf.parse(getTodayDate())
            if (targetDate != null && today != null) {
                val diff = targetDate.time - today.time
                diff / (24 * 60 * 60 * 1000)
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }

    /**
     * 获取日期倒计时文本
     * @param dateStr 日期字符串
     * @return 倒计时文本（如"3天后"、"明天"、"今天"、"2天前"）
     */
    fun getCountdownText(dateStr: String): String {
        val days = getDaysFromToday(dateStr)
        return when {
            days > 1 -> "${days}天后"
            days == 1L -> "明天"
            days == 0L -> "今天"
            days == -1L -> "昨天"
            else -> "${-days}天前"
        }
    }
}
