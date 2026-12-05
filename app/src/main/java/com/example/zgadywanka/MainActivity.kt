package com.example.zgadywanka

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.GridView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import androidx.core.graphics.toColorInt
import kotlinx.coroutines.cancel
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

val TAG = "OLIVER"
class MainActivity : AppCompatActivity() {
    var iloscPokazanych = 4
    private var czyJestGra = false
    val listaPrzyciskow = mutableListOf<Button>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        stworzPlansze()

        val przyciskStart = findViewById<Button>(R.id.startButton)
        przyciskStart.setOnClickListener {
            gra()
        }
    }

    fun gra(){
        lifecycleScope.launch {
            val przyciskStart = findViewById<Button>(R.id.startButton)

            try{
                var czyDobrze = true
                czyJestGra = true

                przyciskStart.isClickable = false

                listaPrzyciskow.forEach { it.isClickable = false }
                val lista = mutableListOf<Int>()

                repeat(iloscPokazanych){
                    val liczbaLos = (0..8).random()
                    lista.add(liczbaLos)
                    listaPrzyciskow[liczbaLos].backgroundTintList = ColorStateList.valueOf(Color.YELLOW)
                    delay(500.milliseconds)
                    listaPrzyciskow[liczbaLos].backgroundTintList = ColorStateList.valueOf("#948E8E".toColorInt())
                    Log.d(TAG, "gra() called: wylosowany przycisk ${liczbaLos+1}")
                    delay(200.milliseconds)
                }
                do {
                    val klik = czekajNaKlik()
                    val szukany = lista.removeFirstOrNull()
                    czyDobrze = klik == szukany
                    lifecycleScope.launch {
                        if(czyDobrze){
                            listaPrzyciskow[klik].backgroundTintList = ColorStateList.valueOf(Color.GREEN)
                            Log.d(TAG, "Dobrze wciśnięto")
                        }else{
                            listaPrzyciskow[klik].backgroundTintList = ColorStateList.valueOf(Color.RED)
                            Log.d(TAG, "Źle wciśnięto")
                        }
                        delay(500.milliseconds)
                        listaPrzyciskow[klik].backgroundTintList = ColorStateList.valueOf("#948E8E".toColorInt())
                    }
                }

                while(czyDobrze && lista.isNotEmpty())
                val wynik = findViewById<TextView>(R.id.wynik)
                if(czyDobrze){
                    wynik.setText("Wygrałeś! Gratulacje")
                    Toast.makeText(this@MainActivity, "Wygrałeś! Gratulacje", Toast.LENGTH_SHORT).show()
                }else{
                    wynik.setText("Przegrałeś... Spróbuj ponownie")
                    Toast.makeText(this@MainActivity, "Przegrałeś... Spróbuj ponownie", Toast.LENGTH_SHORT).show()
                }
                delay(2000.milliseconds)
                wynik.setText("")

            }finally {

                czyJestGra = false
                przyciskStart.isClickable = true
                listaPrzyciskow.forEachIndexed { index, button ->
                    button.setOnClickListener { Log.d(TAG, "przycisk ${index+1} kliknięty") }
                }

            }
        }
    }

    suspend fun czekajNaKlik(): Int {
        return suspendCancellableCoroutine { continuation ->
            listaPrzyciskow.forEachIndexed { index, button ->
                button.isClickable = true
                button.setOnClickListener {
                    if (continuation.isActive) {
                        continuation.resume(index)
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when(item.itemId){
            R.id.poziom_latwy -> {
                if (!czyJestGra){
                iloscPokazanych = 4
                Log.d(TAG, "onOptionsItemSelected() called with: item = $item")
                findViewById<TextView>(R.id.trudnosc).text = "Poziom trudności: $item"
                true } else true
            }
            R.id.poziom_sredni ->{
                if (!czyJestGra){
                iloscPokazanych = 6
                Log.d(TAG, "onOptionsItemSelected() called with: item = $item")
                findViewById<TextView>(R.id.trudnosc).text = "Poziom trudności: $item"
                true } else true
            }
            R.id.poziom_trudny ->{
                if (!czyJestGra){
                iloscPokazanych = 9
                Log.d(TAG, "onOptionsItemSelected() called with: item = $item")
                findViewById<TextView>(R.id.trudnosc).text = "Poziom trudności: $item"
                true } else true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    fun stworzPlansze(){
        val miejsce = findViewById<GridLayout>(R.id.gridLayout)

        val iloscPrzyciskow = 9

        for (i in 1..iloscPrzyciskow){
            val przycisk = Button(this)
            listaPrzyciskow.add(przycisk)

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)

                setMargins(8,8,8,8)
            }
            przycisk.backgroundTintList = ColorStateList.valueOf("#948E8E".toColorInt())
            przycisk.setTextColor(Color.WHITE)
            przycisk.layoutParams = params
            przycisk.setOnClickListener {
                Log.d(TAG, "przycisk $i kliknięty")
            }
            miejsce.addView(przycisk)

        }
    }
}