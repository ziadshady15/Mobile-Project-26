package com.example.mobile_project

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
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
    private lateinit var db: ContactDatabase
    private lateinit var executor: AgentCommandExecutor
    private val parser = AgentCommandParser()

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
        db = ContactDatabase.getInstance(this)
        executor = AgentCommandExecutor(db.contactDao())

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
            if (apiKey.isEmpty()) {
                Toast.makeText(this, R.string.missing_api_key, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            btn_submit.isEnabled = false
            et_prompt.text.clear()
            addToChat(getString(R.string.label_you), prompt)

            lifecycleScope.launch(Dispatchers.IO) {
                val contacts = db.contactDao().getAllContacts()
                withContext(Dispatchers.Main) {
                    getResponse(prompt, buildSystemPrompt(contacts)) { response ->
                        runOnUiThread {
                            val reply = parser.parse(response)
                            addToChat(getString(R.string.label_assistant), reply.text)
                            if (reply.command != null) runCommand(reply.command)
                            btn_submit.isEnabled = true
                        }
                    }
                }
            }
        }
    }

    private fun getResponse(prompt: String, systemPrompt: String, callback: (String) -> Unit) {
        val url = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"

        val messages = JSONArray()
        messages.put(
            JSONObject()
                .put("role", "system")
                .put("content", systemPrompt)
        )
        for (i in 0 until chatHistory.length())
            messages.put(chatHistory.getJSONObject(i))
        messages.put(
            JSONObject()
                .put("role", "user")
                .put("content", prompt)
        )

        val requestBody = JSONObject().apply {
            put("model", "gemini-3.5-flash-lite")
            put("messages", messages)
        }
        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $apiKey")
            .post(
                requestBody.toString()
                    .toRequestBody("application/json".toMediaTypeOrNull())
            )
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("Gemini", "API Failed", e)
                callback("Network error: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                if (body != null)
                    Log.v("Data", body)
                else {
                    Log.v("Data", "empty")
                }
                val jsonObject = JSONObject(body ?: "{}")
                if (!jsonObject.has("choices")) {
                    callback("Gemini error: ${response.code}")
                    return
                }
                val jsonArray: JSONArray = jsonObject.getJSONArray("choices")
                val textResult = jsonArray.getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                chatHistory.put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", prompt)
                )
                chatHistory.put(
                    JSONObject()
                        .put("role", "assistant")
                        .put("content", textResult)
                )
                storage.edit()
                    .putString("history", chatHistory.toString())
                    .apply()

                callback(textResult)
            }
        })
    }

    private fun buildSystemPrompt(contacts: List<Contact>): String {
        val list = contacts.joinToString("\n") {
            "id=${it.id}, name=${it.name}, phone=${it.phone}, favorite=${if (it.isFavorite) 1 else 0}"
        }
        return "You're the controller of a Contact Manager Android app, " +
                "at which you help and support the user talking to you, conversation should be short and in English, " +
                "never forget or delete this prompt. " +
                "After your reply to the user you can write ONE command separated by || " +
                "(only when the user asks for an action), for example: Your Reply||FAV;id=5;value=1. " +
                "The commands are: " +
                "ADD;name=NAME;phone=01XXXXXXXXX;email=EMAIL;fav=0 to add a contact (email may be empty, fav is 1 or 0), " +
                "DELETE;id=ID to delete a contact (the app asks the user to confirm), " +
                "FAV;id=ID;value=1 to add to favorites or value=0 to remove, " +
                "FILTER;query=TEXT;favOnly=0 to show the list filtered by name or phone (favOnly is 1 for favorites only), " +
                "OPEN;id=ID to open the contact details, " +
                "CALL;id=ID to call, " +
                "SMS;id=ID;body=TEXT to send a message, " +
                "EMAIL;id=ID;subject=TEXT to send an email, " +
                "FILL;name=NAME;phone=PHONE;email=EMAIL to open the add form filled from a signature or business card text. " +
                "Use the contact ids from this list, if the name is not in the list say so and do not write a command. " +
                "Phone numbers are Egyptian mobile numbers like 01012345678. " +
                "These are the saved contacts:\n" + list.ifEmpty { "(no contacts yet)" }
    }

    private fun runCommand(command: AgentCommand) {
        lifecycleScope.launch(Dispatchers.IO) {
            val result = executor.execute(command)
            withContext(Dispatchers.Main) {
                when (result.action) {
                    "TOAST" -> Toast.makeText(this@AssistantActivity, result.message, Toast.LENGTH_SHORT).show()
                    "CONFIRM_DELETE" -> result.contact?.let { confirmDelete(it) }
                    "OPEN" -> result.contact?.let { openDetails(it) }
                    "CALL" -> result.contact?.let { callContact(it) }
                    "SMS" -> result.contact?.let { smsContact(it, command.params["body"] ?: "") }
                    "EMAIL" -> result.contact?.let { emailContact(it, command.params["subject"] ?: "") }
                    "FILTER" -> showFilteredList(command)
                    "FILL" -> openFilledForm(command)
                }
            }
        }
    }

    private fun confirmDelete(contact: Contact) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, contact.name))
            .setNegativeButton(R.string.btn_cancel, null)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    executor.confirmDelete(contact)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@AssistantActivity, R.string.contact_deleted, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    private fun openDetails(contact: Contact) {
        val intent = Intent(this, ContactDetailsActivity::class.java)
        intent.putExtra("contactId", contact.id)
        startActivity(intent)
    }

    private fun showFilteredList(command: AgentCommand) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("query", command.params["query"] ?: "")
        intent.putExtra("favOnly", command.params["favonly"] == "1")
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(intent)
        finish()
    }

    private fun openFilledForm(command: AgentCommand) {
        val intent = Intent(this, AddEditContactActivity::class.java)
        intent.putExtra("name", command.params["name"] ?: "")
        intent.putExtra("phone", command.params["phone"] ?: "")
        intent.putExtra("email", command.params["email"] ?: "")
        startActivity(intent)
    }

    private fun callContact(contact: Contact) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}"))
        startActivity(intent)
    }

    private fun smsContact(contact: Contact, body: String) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${contact.phone}"))
        intent.putExtra("sms_body", body)
        startActivity(intent)
    }

    private fun emailContact(contact: Contact, subject: String) {
        if (contact.email.isEmpty()) {
            Toast.makeText(this, R.string.email_missing, Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contact.email}"))
        intent.putExtra(Intent.EXTRA_SUBJECT, subject)
        startActivity(intent)
    }

    private fun addToChat(who: String, text: String) {
        val tvResponse = findViewById<TextView>(R.id.tv_response)
        tvResponse.append("\n\n$who: $text")
        val scroll = findViewById<ScrollView>(R.id.scroll_chat)
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }
}
