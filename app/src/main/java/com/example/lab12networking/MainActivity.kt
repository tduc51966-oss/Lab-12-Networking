package com.example.lab12networking

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvTitle = findViewById<TextView>(R.id.tvTitle)

        // Gọi API trên background thread
        Thread {
            val jsonString = fetchData("https://jsonplaceholder.typicode.com/posts")
            
            // Cập nhật UI trên Main Thread
            runOnUiThread {
                if (jsonString != null) {
                    try {
                        val jsonArray = JSONArray(jsonString)
                        if (jsonArray.length() > 0) {
                            val firstPost = jsonArray.getJSONObject(0)
                            val title = firstPost.getString("title")
                            tvTitle.text = "Tiêu đề bài viết đầu tiên:\n\n$title"
                        } else {
                            tvTitle.text = "Không có dữ liệu"
                        }
                    } catch (e: Exception) {
                        tvTitle.text = "Lỗi phân tích JSON: ${e.message}"
                    }
                } else {
                    tvTitle.text = "Lỗi khi gọi API"
                }
            }
        }.start()
    }

    private fun fetchData(urlString: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()
                response.toString()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            connection?.disconnect()
        }
    }
}
