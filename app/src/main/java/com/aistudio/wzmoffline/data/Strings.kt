package com.aistudio.wzmoffline.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object L10n {
    fun t(zh: Boolean, en: String, cn: String): String = if (zh) cn else en

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    fun formatCount(zh: Boolean, n: Int): String = when {
        zh && n >= 10000 -> String.format(Locale.US, "%.1f万", n / 10000.0)
        !zh && n >= 1000 -> String.format(Locale.US, "%.1fk", n / 1000.0)
        else -> n.toString()
    }

    fun formatAgo(zh: Boolean, epochSec: Long): String {
        if (epochSec <= 0L) return ""
        val diff = ((System.currentTimeMillis() / 1000L) - epochSec).coerceAtLeast(0L)
        return when {
            diff < 60 -> t(zh, "just now", "刚刚")
            diff < 3600 -> t(zh, "${diff / 60}m ago", "${diff / 60} 分钟前")
            diff < 86400 -> t(zh, "${diff / 3600}h ago", "${diff / 3600} 小时前")
            else -> t(zh, "${diff / 86400}d ago", "${diff / 86400} 天前")
        }
    }

    fun formatDateTime(epochSec: Long): String {
        if (epochSec <= 0L) return ""
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return fmt.format(Date(epochSec * 1000L))
    }

    fun formatTimer(sec: Int): String {
        val m = sec / 60
        val s = sec % 60
        return String.format(Locale.US, "%02d:%02d", m, s)
    }
}
