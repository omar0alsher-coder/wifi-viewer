package com.omar.wifiviewer

class UserService : IUserService.Stub() {
    override fun readWifiConfig(): String {
        return try {
            val paths = listOf(
                "/data/misc/wifi/WifiConfigStore.xml",
                "/data/misc/apexdata/com.android.wifi/WifiConfigStore.xml",
                "/data/misc/wifi/wpa_supplicant.conf"
            )
            val sb = StringBuilder()
            for (p in paths) {
                val proc = ProcessBuilder("sh", "-c", "cat $p 2>/dev/null").start()
                val out = proc.inputStream.bufferedReader().readText()
                if (out.isNotBlank()) {
                    sb.append("== ").append(p).append(" ==\n").append(out).append("\n\n")
                }
            }
            if (sb.isEmpty())
                "مفيش صلاحية قراءة على الملفات دي على الجهاز ده (محتاج روت كامل مش shell بس)"
            else sb.toString()
        } catch (e: Exception) {
            "خطأ: ${e.message}"
        }
    }
}
