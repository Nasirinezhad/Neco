package com.example.nidcaller

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private var ids = listOf<String>()
    private var index = 0

    private lateinit var input: EditText
    private lateinit var delay1: EditText
    private lateinit var delay2: EditText
    private lateinit var status: TextView
    private lateinit var nextBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        input = EditText(this).apply {
            hint = "لیست کدملی‌ها (هر خط یک کد)"
            minLines = 6
            gravity = Gravity.TOP
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }
        delay1 = EditText(this).apply {
            hint = "ثانیه تا زدن کلید 1 (پیش‌فرض 6)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        delay2 = EditText(this).apply {
            hint = "ثانیه تا وارد کردن کدملی (پیش‌فرض 6)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val startBtn = Button(this).apply {
            text = "شروع"
            setOnClickListener { start() }
        }
        nextBtn = Button(this).apply {
            text = "بعدی"
            isEnabled = false
            setOnClickListener { index++; dial() }
        }
        status = TextView(this).apply { textSize = 16f; setPadding(0, 30, 0, 0) }

        listOf(input, delay1, delay2, startBtn, nextBtn, status).forEach { root.addView(it) }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun start() {
        ids = input.text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (ids.isEmpty()) {
            status.text = "لیست خالی است"
            return
        }
        index = 0
        dial()
    }

    private fun dial() {
        if (index >= ids.size) {
            status.text = "همه کدملی‌ها انجام شد ✅"
            nextBtn.isEnabled = false
            return
        }
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CALL_PHONE), 1)
            return
        }

        // هر کاما ≈ 2 ثانیه مکث
        val s1 = delay1.text.toString().toIntOrNull() ?: 6
        val s2 = delay2.text.toString().toIntOrNull() ?: 6
        val c1 = ",".repeat((s1 + 1) / 2)
        val c2 = ",".repeat((s2 + 1) / 2)

        val number = "1554" + c1 + "1" + c2 + ids[index]
        status.text = "در حال تماس: ${index + 1} از ${ids.size}\nکدملی: ${ids[index]}"
        nextBtn.isEnabled = true

        startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:" + number.replace("#", "%23"))))
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(code, perms, results)
        if (results.firstOrNull() == PackageManager.PERMISSION_GRANTED) dial()
        else status.text = "برای تماس، مجوز لازم است"
    }
}
