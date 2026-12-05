
package com.example.kostliv.feature.reminder

enum class ReminderType {
    KEGIATAN, TAGIHAN
}

enum class ReminderRepeat(val label: String) {
    SEKALI("Sekali"),
    MINGGUAN("Mingguan"),
    BULANAN("Bulanan")
}

data class Reminder(
    val id: String,
    val title: String,
    val type: ReminderType,
    val date: String,
    val time: String,
    val repeat: ReminderRepeat,
    val amount: Long? = null,
    val isActive: Boolean = true
) {
    // Teks jadwal yang dipakai di kartu daftar
    val schedule: String
        get() = when (repeat) {
            ReminderRepeat.BULANAN -> "Tanggal ${date.substringBefore(" ")} setiap bulan"
            ReminderRepeat.MINGGUAN -> "Setiap minggu"
            ReminderRepeat.SEKALI -> date
        }
}
