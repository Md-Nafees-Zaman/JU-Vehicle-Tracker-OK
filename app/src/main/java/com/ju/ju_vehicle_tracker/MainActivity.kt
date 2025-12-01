package com.ju.ju_vehicle_tracker

import android.graphics.*
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ju.ju_vehicle_tracker.databinding.ActivityMainBinding
import kotlinx.coroutines.*
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.plugins.annotation.Symbol
import org.maplibre.android.plugins.annotation.SymbolManager
import org.maplibre.android.plugins.annotation.SymbolOptions
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url

// --- Networking Setup (at the top level of the file) ---
interface GoogleSheetApiService {
    @GET
    suspend fun getSheetData(@Url url: String): String
}

object RetrofitClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://docs.google.com/")
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()
    val apiService: GoogleSheetApiService = retrofit.create(GoogleSheetApiService::class.java)
}

// --- The one and only MainActivity class ---
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var mapView: MapView
    private var mapLibreMap: MapLibreMap? = null
    private var symbolManager: SymbolManager? = null
    private var busSymbol: Symbol? = null
    private val BUS_ICON_ID = "bus_icon"

    private var fetchDataJob: Job? = null

    // The Google Sheet URL
    private val a = "https://docs.google.com/spreadsheets/d/e/2PACX-1vRRT1U_L92fNlyHcNvR9dIVUkFlmXtqxI7vUqDpiSRunO18YaFEWgVcZp2jA_JPWJfN6A2wes1hKU4A/pub?output=csv"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this, "4mqRwyiYzZmSeDlMxlyH", WellKnownTileServer.MapTiler)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mapView = binding.mapView
        mapView.onCreate(savedInstanceState)

        mapView.getMapAsync { map ->
            this.mapLibreMap = map
            val styleUrl = "https://api.maptiler.com/maps/streets-v2/style.json?key=4mqRwyiYzZmSeDlMxlyH&language=en"
            map.setStyle(styleUrl) { style ->
                initializeSymbolManager(style)
                startFetchingCoordinates()
            }
        }
    }

    private fun startFetchingCoordinates() {
        fetchDataJob?.cancel()
        fetchDataJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                fetchAndupdateCoordinates()
                delay(2000) // 10 second delay
            }
        }
    }

    private suspend fun fetchAndupdateCoordinates() {
        try {
            val csvData = RetrofitClient.apiService.getSheetData(a)
            val lines = csvData.split("\n")
            if (lines.size >= 2) {
                val dataLine = lines[1].trim() // Get the first data line
                val parts = dataLine.split(",")
                if (parts.size >= 2) {
                    val lat = parts[0].trim().toDouble()
                    val lon = parts[1].trim().toDouble()
                    updateMap(LatLng(lat, lon))
                }
            }
        } catch (e: Exception) {
            if (this.isFinishing.not()) {
                Toast.makeText(this@MainActivity, "Failed to fetch data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateMap(position: LatLng) {
        if (mapLibreMap == null || symbolManager == null) return

        if (busSymbol == null) {
            val symbolOptions = SymbolOptions()
                .withLatLng(position)
                .withIconImage(BUS_ICON_ID)
                .withIconSize(1.0f)
            busSymbol = symbolManager?.create(symbolOptions)
            mapLibreMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 15.0))
        } else {
            busSymbol?.latLng = position
            symbolManager?.update(busSymbol)
        }
    }

    private fun initializeSymbolManager(style: Style) {
        val busBitmap = textToBitmap("🚍", 80f, Color.TRANSPARENT)
        style.addImage(BUS_ICON_ID, busBitmap)
        symbolManager = SymbolManager(mapView, mapLibreMap!!, style)
        symbolManager?.iconAllowOverlap = true
    }

    private fun textToBitmap(text: String, textSize: Float, backgroundColor: Int): Bitmap {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.textSize = textSize
        paint.textAlign = Paint.Align.LEFT
        val baseline = -paint.ascent()
        val width = (paint.measureText(text) + 0.5f).toInt()
        val height = (baseline + paint.descent() + 0.5f).toInt()
        val image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(image)
        canvas.drawColor(backgroundColor)
        canvas.drawText(text, 0f, baseline, paint)
        return image
    }

    // --- Lifecycle Methods ---
    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        // startFetchingCoordinates()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
        fetchDataJob?.cancel()
    }

    override fun onStop() {
        super.onStop()
        mapView.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        super.onDestroy()
        mapView.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }
}
