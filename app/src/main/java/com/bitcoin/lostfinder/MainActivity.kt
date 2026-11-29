package com.bitcoin.lostfinder

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.text.InputType
import org.json.JSONObject
import java.net.URL
import java.net.HttpURLConnection
import kotlin.concurrent.thread

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(28, 40, 28, 28)
        layout.setBackgroundColor(Color.rgb(12, 20, 35))

        fun text(value: String, size: Float): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(8, 16, 8, 16)
            }
        }

        layout.addView(text("BITCOIN LOST FINDER 5.0", 23f))
        layout.addView(text("جستجوی اطلاعات عمومی بلاکچین بیت‌کوین", 15f))

        val address = EditText(this)
        address.hint = "آدرس عمومی بیت‌کوین را وارد کن"
        address.setTextColor(Color.WHITE)
        address.setHintTextColor(Color.LTGRAY)
        address.inputType = InputType.TYPE_CLASS_TEXT
        layout.addView(address)

        val button = Button(this)
        button.text = "بررسی آدرس"
        layout.addView(button)

        val result = text("آماده بررسی آدرس", 16f)
        layout.addView(result)

        button.setOnClickListener {
            val btc = address.text.toString().trim()
            if (btc.isEmpty()) {
                result.text = "لطفاً آدرس را وارد کن"
                return@setOnClickListener
            }

            result.text = "در حال دریافت اطلاعات..."
            thread {
                try {
                    val url = URL("https://mempool.space/api/address/$btc")
                    val connection = url.openConnection() as HttpURLConnection
                    connection.connectTimeout = 15000
                    connection.readTimeout = 15000
                    val data = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(data)
                    val chain = json.getJSONObject("chain_stats")
                    val funded = chain.getLong("funded_txo_sum")
                    val spent = chain.getLong("spent_txo_sum")
                    val balance = funded - spent
                    val txs = chain.getInt("tx_count")

                    val output = """
                        نتیجه بررسی:
                        آدرس: $btc
                        موجودی: ${balance / 100000000.0} BTC
                        کل دریافتی: ${funded / 100000000.0} BTC
                        کل خرج‌شده: ${spent / 100000000.0} BTC
                        تعداد تراکنش‌ها: $txs
                    """.trimIndent()

                    runOnUiThread { result.text = output }
                } catch (e: Exception) {
                    runOnUiThread {
                        result.text = "خطا در اتصال یا آدرس نامعتبر است"
                    }
                }
            }
        }

        setContentView(layout)
    }
}
