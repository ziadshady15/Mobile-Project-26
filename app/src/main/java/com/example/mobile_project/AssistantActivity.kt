package com.example.mobile_project

import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import okhttp3.OkHttpClient
import org.json.JSONArray
import java.util.concurrent.TimeUnit

class AssistantActivity : AppCompatActivity() {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    private lateinit var storage: SharedPreferences
    private lateinit var chatHistory: JSONArray
    private val apiKey = BuildConfig.GEMINI_API_KEY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_assistant)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        storage = getSharedPreferences("gemini_chat", MODE_PRIVATE)
        chatHistory = JSONArray(storage.getString("history", "[]"))

        val btn_submit = findViewById<Button>(R.id.btn_submit)
        val et_prompt = findViewById<EditText>(R.id.et_prompt)
        val tv_response = findViewById<TextView>(R.id.tv_response)
        val btnBack = findViewById<ImageButton>(R.id.btn_back)
        val btnClear = findViewById<Button>(R.id.btn_clear)

        btnBack.setOnClickListener { finish() }
        btnClear.setOnClickListener {
            storage.edit().clear().apply()
            chatHistory = JSONArray()
            tv_response.setText(R.string.assistant_hello)
            Toast.makeText(this, R.string.chat_cleared, Toast.LENGTH_SHORT).show()
        }

        btn_submit.setOnClickListener {
            val prompt = et_prompt.text.toString().trim()
            if (prompt.isEmpty()) return@setOnClickListener
            et_prompt.text.clear()
            addToChat(getString(R.string.label_you), prompt)
        }
    }

    private fun addToChat(who: String, text: String) {
        val tvResponse = findViewById<TextView>(R.id.tv_response)
        tvResponse.append("\n\n$who: $text")
        val scroll = findViewById<ScrollView>(R.id.scroll_chat)
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }
}
