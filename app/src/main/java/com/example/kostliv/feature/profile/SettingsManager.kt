package com.example.kostliv.feature.profile

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object SettingsManager {
    private const val PREF_NAME = "dailyfe_settings"
    private const val KEY_HIDE_BALANCE = "hide_balance"
    private const val KEY_CURRENCY = "currency"
    private const val KEY_LANGUAGE = "language"

    private var appContext: Context? = null

    var isHideBalanceState by mutableStateOf(false)
        private set

    var currencySettingState by mutableStateOf("IDR (Rp)")
        private set

    var currencySymbolState by mutableStateOf("Rp")
        private set

    var currentLanguageState by mutableStateOf("Bahasa Indonesia")
        private set

    fun init(context: Context) {
        appContext = context.applicationContext
        val prefs = getPrefs()
        isHideBalanceState = prefs.getBoolean(KEY_HIDE_BALANCE, false)
        val curr = prefs.getString(KEY_CURRENCY, "IDR (Rp)") ?: "IDR (Rp)"
        currencySettingState = curr
        currencySymbolState = when {
            curr.contains("USD") -> "$"
            curr.contains("EUR") -> "€"
            curr.contains("SGD") -> "S$"
            else -> "Rp"
        }
        val lang = prefs.getString(KEY_LANGUAGE, "Bahasa Indonesia") ?: "Bahasa Indonesia"
        currentLanguageState = lang
    }

    private fun getPrefs(): SharedPreferences {
        checkNotNull(appContext) { "SettingsManager not initialized!" }
        return appContext!!.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun setHideBalance(enabled: Boolean) {
        isHideBalanceState = enabled
        appContext?.let {
            getPrefs().edit().putBoolean(KEY_HIDE_BALANCE, enabled).apply()
        }
    }

    fun setCurrency(currency: String) {
        currencySettingState = currency
        val symbol = when {
            currency.contains("USD") -> "$"
            currency.contains("EUR") -> "€"
            currency.contains("SGD") -> "S$"
            else -> "Rp"
        }
        currencySymbolState = symbol
        appContext?.let {
            getPrefs().edit().putString(KEY_CURRENCY, currency).apply()
        }
    }

    fun setLanguage(language: String) {
        currentLanguageState = language
        appContext?.let {
            getPrefs().edit().putString(KEY_LANGUAGE, language).apply()
        }
    }

    fun isHideBalanceEnabled(): Boolean = isHideBalanceState

    fun getCurrencySymbol(): String = currencySymbolState

    fun getCurrencySetting(): String = currencySettingState

    fun isEnglish(): Boolean = currentLanguageState == "English"
}

object Strings {
    fun get(id: String): String {
        val isEn = SettingsManager.isEnglish()
        return when (id) {
            // Navigation Bottom Bar
            "nav_home" -> if (isEn) "Home" else "Beranda"
            "nav_activity" -> if (isEn) "Activity" else "Aktivitas"
            "nav_finance" -> if (isEn) "Finance" else "DompetKu"
            "nav_profile" -> if (isEn) "Profile" else "Profil"

            // Home Screen
            "remaining_budget" -> if (isEn) "Remaining budget this month" else "Sisa anggaran bulan ini"
            "remaining_balance" -> if (isEn) "Remaining balance this month" else "Sisa saldo bulan ini"
            "daily_allowance" -> if (isEn) "Today's allowance" else "Jatah hari ini"

            // Features & General
            "dompetku" -> "DompetKu"
            "income_plus" -> if (isEn) "+ Income" else "+ Pemasukan"
            "income" -> if (isEn) "Income" else "Pemasukan"
            "expense" -> if (isEn) "Expense" else "Pengeluaran"
            "habit_tracker" -> if (isEn) "Habit Tracker" else "Pelacak Kebiasaan"
            "habit_overview" -> if (isEn) "Habit Overview" else "Ringkasan Habit"
            "add_habit" -> if (isEn) "Add Habit" else "Tambah Habit"
            "split_bill" -> if (isEn) "Split Bill" else "Bagi Tagihan"
            "new_split_bill" -> if (isEn) "New Split Bill" else "Buat Tagihan Baru"
            "scan_receipt" -> if (isEn) "Scan Receipt" else "Scan Struk"
            "journal" -> if (isEn) "Daily Journal" else "Jurnal Harian"
            "write_journal" -> if (isEn) "Write Journal" else "Tulis Jurnal"
            "todo" -> if (isEn) "Todo & Schedule" else "Jadwal & Tugas"
            "add_todo" -> if (isEn) "Add Task" else "Tambah Tugas"
            "reminder" -> if (isEn) "Activity Reminders" else "Pengingat Aktivitas"
            "add_reminder" -> if (isEn) "Add Reminder" else "Tambah Pengingat"

            // Profile Screen
            "my_profile" -> if (isEn) "My Profile" else "Profil Saya"
            "activity_summary" -> if (isEn) "Activity Summary" else "Ringkasan Aktivitas"
            "completed_tasks" -> if (isEn) "Completed tasks" else "Tugas selesai"
            "todays_habits" -> if (isEn) "Today's habits" else "Habit hari ini"
            "total_habits" -> if (isEn) "Total habits" else "Total habit"
            "settings" -> if (isEn) "Settings" else "Pengaturan"
            "account_info" -> if (isEn) "Account Information" else "Informasi Akun"
            "account_info_sub" -> if (isEn) "Name, email, and personal info" else "Nama, email, dan data diri"
            "notifications" -> if (isEn) "Notifications" else "Notifikasi"
            "notifications_sub" -> if (isEn) "Set activity reminders" else "Atur pengingat aktivitas"
            "privacy_security" -> if (isEn) "Privacy and Security" else "Privasi dan Keamanan"
            "privacy_security_sub" -> if (isEn) "Account security settings" else "Pengaturan keamanan akun"
            "app_settings" -> if (isEn) "App Settings" else "Pengaturan Aplikasi"
            "app_settings_sub" -> if (isEn) "Dailyfe preferences" else "Preferensi Dailyfe"
            "help" -> if (isEn) "Help" else "Bantuan"
            "help_sub" -> if (isEn) "Dailyfe help center" else "Pusat bantuan Dailyfe"
            "logout" -> if (isEn) "Log out" else "Keluar dari Akun"
            "logout_confirm_title" -> if (isEn) "Log out of account?" else "Keluar dari akun?"
            "logout_confirm_desc" -> if (isEn) "Are you sure you want to log out from Dailyfe?" else "Apakah kamu yakin ingin keluar dari Dailyfe?"
            "cancel" -> if (isEn) "Cancel" else "Batal"

            // AppSettingsScreen
            "app_settings_title" -> if (isEn) "App Settings" else "Pengaturan Aplikasi"
            "display_system_pref" -> if (isEn) "Display & System Preferences" else "Preferensi Tampilan & Sistem"
            "app_theme" -> if (isEn) "App Theme" else "Tema Aplikasi"
            "language" -> if (isEn) "Language" else "Bahasa"
            "currency" -> if (isEn) "Currency" else "Mata Uang"
            "clear_cache" -> if (isEn) "Clear Cache" else "Bersihkan Cache"
            "clear_cache_sub" -> if (isEn) "Clear temporary files" else "Hapus file sementara"
            "clean" -> if (isEn) "Clean" else "Bersihkan"
            "cache_cleared_msg" -> if (isEn) "App cache cleared successfully!" else "Cache aplikasi berhasil dibersihkan!"
            "select_theme" -> if (isEn) "Select Theme" else "Pilih Tema"
            "system_default" -> if (isEn) "System (Default)" else "Sistem (Default)"
            "light_mode" -> if (isEn) "Light Mode" else "Mode Terang"
            "dark_mode" -> if (isEn) "Dark Mode" else "Mode Gelap"
            "select_lang" -> if (isEn) "Select Language" else "Pilih Bahasa"
            "indonesian" -> if (isEn) "Indonesian" else "Bahasa Indonesia"
            "english" -> if (isEn) "English" else "English"
            "select_currency" -> if (isEn) "Select Currency" else "Pilih Mata Uang"

            // PrivacySecurityScreen
            "privacy_security_title" -> if (isEn) "Privacy & Security" else "Privasi & Keamanan"
            "account_security" -> if (isEn) "Account Security" else "Keamanan Akun"
            "change_password" -> if (isEn) "Change Password" else "Ubah Kata Sandi"
            "change_password_sub" -> if (isEn) "Update your account password in Supabase" else "Perbarui sandi akun Anda di Supabase"
            "biometric_auth" -> if (isEn) "Biometric Authentication (Fingerprint)" else "Autentikasi Biometrik (Sidik Jari)"
            "biometric_sub" -> if (isEn) "Use device biometric scanner" else "Gunakan pemindai biometrik perangkat"
            "hide_wallet_balance" -> if (isEn) "Hide DompetKu Balance" else "Sembunyikan Saldo DompetKu"
            "hide_wallet_sub" -> if (isEn) "Display remaining balance as (Rp •••••••)" else "Tampilkan sisa saldo sebagai (Rp •••••••)"
            "delete_account_perm" -> if (isEn) "Delete Account Permanently" else "Hapus Akun Permanen"
            "delete_account_sub" -> if (isEn) "Delete account and all data from server" else "Hapus akun dan seluruh data dari server"
            "current_password" -> if (isEn) "Current Password" else "Kata Sandi Saat Ini"
            "new_password" -> if (isEn) "New Password (Min. 6 chars)" else "Kata Sandi Baru (Min. 6 karakter)"
            "save" -> if (isEn) "Save" else "Simpan"
            "password_updated" -> if (isEn) "Password updated successfully!" else "Kata sandi berhasil diperbarui!"
            "delete_account_title" -> if (isEn) "Delete Account Permanently?" else "Hapus Akun Permanen?"
            "delete_account_desc" -> if (isEn) "This action is permanent. Your account and all data will be deleted from Dailyfe servers." else "Tindakan ini permanen. Akun dan seluruh data Anda akan dihapus dari server Dailyfe."
            "delete_account_btn" -> if (isEn) "Delete Account" else "Hapus Akun"

            // NotificationScreen
            "notif_settings_title" -> if (isEn) "Notification Settings" else "Pengaturan Notifikasi"
            "notif_pref" -> if (isEn) "Notification Preferences" else "Preferensi Pemberitahuan"
            "push_notif" -> if (isEn) "Push Notifications" else "Notifikasi Push"
            "push_notif_sub" -> if (isEn) "Receive important notifications from Dailyfe" else "Terima pemberitahuan penting dari Dailyfe"
            "habit_reminder" -> if (isEn) "Daily Habit Reminder" else "Pengingat Habit Harian"
            "habit_reminder_sub" -> if (isEn) "Remind to log habits every 20:00" else "Ingatkan untuk mencatat habit setiap jam 20.00"
            "finance_reminder" -> if (isEn) "Finance Reminder (DompetKu)" else "Pengingat Keuangan (DompetKu)"
            "finance_reminder_sub" -> if (isEn) "Daily budget warning & logging" else "Peringatan anggaran harian & pencatatan"
            "task_reminder" -> if (isEn) "Task & Agenda Reminder" else "Pengingat Tugas & Agenda"
            "task_reminder_sub" -> if (isEn) "Task deadline & schedule notification" else "Notifikasi tenggat waktu tugas & jadwal"
            "sound_vibrate" -> if (isEn) "Sound & Vibration" else "Suara & Getar"
            "sound_vibrate_sub" -> if (isEn) "Play sound and vibrate on notification" else "Putar suara dan getar saat notifikasi masuk"
            "save_notif" -> if (isEn) "Save Notification Settings" else "Simpan Pengaturan Notifikasi"
            "notif_saved" -> if (isEn) "Notification settings successfully saved & applied!" else "Pengaturan notifikasi berhasil disimpan & diterapkan!"

            // HelpScreen
            "help_title" -> if (isEn) "Help Center & Feature Guide" else "Pusat Bantuan & Panduan Fitur"
            "guide_title" -> if (isEn) "Guide & Feature Usage" else "Panduan & Cara Penggunaan Fitur"

            // EditProfileScreen
            "edit_profile_title" -> if (isEn) "Edit Profile" else "Edit Profil"
            "change_photo" -> if (isEn) "Change profile picture" else "Ubah foto profil"
            "photo_feature_coming" -> if (isEn) "Photo upload feature will be available soon." else "Fitur unggah foto akan tersedia pada tahap berikutnya."
            "personal_info" -> if (isEn) "Personal Information" else "Informasi Pribadi"
            "full_name" -> if (isEn) "Full name" else "Nama lengkap"
            "email" -> if (isEn) "Email" else "Email"
            "phone_number" -> if (isEn) "Phone number" else "Nomor HP"
            "save_changes" -> if (isEn) "Save Changes" else "Simpan Perubahan"

            else -> id
        }
    }
}
