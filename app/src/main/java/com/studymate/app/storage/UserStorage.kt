package com.studymate.app.storage

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.studymate.app.model.User

object UserStorage {
    private const val PREF = "studymate"
    private const val KEY = "users"

    /**
     * Simpan daftar user ke SharedPreferences
     * @param context Context aplikasi
     * @param users List of users
     */
    fun save(context: Context, users: List<User>) {
        val json = Gson().toJson(users)
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putString(KEY, json).apply()
    }

    /**
     * Load daftar user dari SharedPreferences
     * @param context Context aplikasi
     * @return List of users, atau empty list jika tidak ada
     */
    fun load(context: Context): List<User> {
        val json = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY, null)

        return if (json != null) {
            val type = object : TypeToken<List<User>>() {}.type
            Gson().fromJson(json, type)
        } else {
            emptyList()
        }
    }

    /**
     * Cek apakah username sudah terdaftar
     * @param context Context aplikasi
     * @param username Username yang ingin dicek
     * @return true jika username sudah ada, false jika belum
     */
    fun checkUserExists(context: Context, username: String): Boolean {
        val users = load(context)
        return users.any { it.username.equals(username, ignoreCase = false) }
    }

    /**
     * Validasi login - cek username dan password
     * @param context Context aplikasi
     * @param username Username
     * @param password Password
     * @return true jika valid, false jika tidak
     */
    fun validateLogin(context: Context, username: String, password: String): Boolean {
        val users = load(context)
        return users.any { it.username == username && it.password == password }
    }

    /**
     * Tambah user baru
     * @param context Context aplikasi
     * @param username Username baru
     * @param password Password baru
     * @return true jika berhasil ditambah, false jika username sudah ada
     */
    fun addUser(context: Context, username: String, password: String): Boolean {
        // Cek apakah username sudah ada
        if (checkUserExists(context, username)) {
            return false
        }

        // Username belum ada, tambahkan user baru
        val users = load(context).toMutableList()
        users.add(User(username, password))
        save(context, users)
        return true
    }
}