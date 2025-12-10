package com.example.pr1

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etPower = findViewById<EditText>(R.id.etPower)
        val etSigma = findViewById<EditText>(R.id.etSigma)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val btnCalc = findViewById<Button>(R.id.btnCalculate)
        val tv = findViewById<TextView>(R.id.tvResults)

        // Дані з задачі
        etPower.setText("5.0")
        etSigma.setText("1.0")
        etPrice.setText("7.0")

        btnCalc.setOnClickListener {
            val P = etPower.text.toString().toDouble()
            val sigma1 = etSigma.text.toString().toDouble()
            val sigma2 = 0.25
            val price = etPrice.text.toString().toDouble()

            val res1 = calculate(P, sigma1, price)
            val res2 = calculate(P, sigma2, price)

            tv.text = """
                🔹 ДО покращення:
                Частка без небалансів = ${(res1.delta * 100).roundToInt()} %
                Прибуток = ${res1.profit.roundToInt()} тис. грн

                🔹 ПІСЛЯ покращення:
                Частка без небалансів = ${(res2.delta * 100).roundToInt()} %
                Прибуток = ${res2.profit.roundToInt()} тис. грн

                ✅ Додатковий прибуток:
                ${(res2.profit - res1.profit).roundToInt()} тис. грн
            """.trimIndent()
        }
    }

    data class Result(val delta: Double, val profit: Double)

    private fun calculate(P: Double, sigma: Double, price: Double): Result {
        val delta = deltaFromMethodical(sigma)

        val W = P * 24                 // МВт·год
        val W1 = W * delta
        val W2 = W * (1 - delta)

        val profit = (W1 - W2) * price

        return Result(delta, profit)
    }
    private fun deltaFromMethodical(sigma: Double): Double {
        return when {
            sigma >= 1.0 -> 0.20
            sigma <= 0.25 -> 0.68
            else -> 0.20 + (1.0 - sigma) * (0.68 - 0.20) / (1.0 - 0.25)
        }
    }
    private fun erf(x: Double): Double {
        val a1 = 0.254829592
        val a2 = -0.284496736
        val a3 = 1.421413741
        val a4 = -1.453152027
        val a5 = 1.061405429
        val p = 0.3275911

        val sign = if (x < 0) -1 else 1
        val t = 1.0 / (1.0 + p * abs(x))
        val y = 1.0 - (((((a5 * t + a4) * t + a3) * t + a2) * t + a1) * t * exp(-x * x))

        return sign * y
    }
}
