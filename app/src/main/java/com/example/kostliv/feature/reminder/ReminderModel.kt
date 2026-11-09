package com.example.kostliv.feature.reminder

enum class ReminderType { KEGIATAN, TAGIHAN }

enum class ReminderRepeat(val label: String) {
    SEKALI("Sekali"),
    MINGGUAN("Mingguan"),
    BULANAN("Bulanan")
}

data class Reminder(
    val id: Int,
    val title: String,
    val type: ReminderType,
    val date: String,              // contoh: "5 November 2026"
    val time: String,              // contoh: "08.00"
    val repeat: ReminderRepeat,
    val amount: Long? = null,      // hanya untuk tagihan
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