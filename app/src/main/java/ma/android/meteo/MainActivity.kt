package ma.android.meteo

import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONException
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var editTextVille: EditText
    private lateinit var listViewMeteo: ListView
    private lateinit var buttonOK: ImageButton

    private val data = mutableListOf<MeteoItem>()
    private lateinit var adapter: MeteoListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextVille = findViewById(R.id.editTextVille)
        listViewMeteo = findViewById(R.id.listViewMeteo)
        buttonOK      = findViewById(R.id.buttonOK)

        adapter = MeteoListAdapter(this, data)
        listViewMeteo.adapter = adapter

        buttonOK.setOnClickListener {
            val ville = editTextVille.text.toString().trim()
            if (ville.isEmpty()) {
                Toast.makeText(this, "Entrez une ville", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            chargerMeteo(ville)
        }
    }

    private fun chargerMeteo(ville: String) {
        data.clear()
        adapter.notifyDataSetChanged()

        // Clé sample officielle OpenWeatherMap (données fixes de démonstration)
        val url = "https://samples.openweathermap.org/data/2.5/forecast" +
                  "?q=$ville&appid=b6907d289e10d714a6e88b30761fae22"

        val queue = Volley.newRequestQueue(applicationContext)

        val request = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val json      = JSONObject(response)
                    val list      = json.getJSONArray("list")
                    val sdf       = SimpleDateFormat("dd-MMM-yyyy HH:mm", Locale.FRENCH)

                    for (i in 0 until list.length()) {
                        val obj   = list.getJSONObject(i)
                        val main  = obj.getJSONObject("main")
                        val item  = MeteoItem()

                        item.date      = sdf.format(Date(obj.getLong("dt") * 1000))
                        // Conversion Kelvin → Celsius (comme dans le cours)
                        item.tempMin   = (main.getDouble("temp_min") - 273.15).toInt()
                        item.tempMax   = (main.getDouble("temp_max") - 273.15).toInt()
                        item.pression  = main.getInt("pressure")
                        item.humidite  = main.getInt("humidity")
                        item.condition = obj.getJSONArray("weather")
                                           .getJSONObject(0).getString("main")
                        data.add(item)
                    }
                    adapter.notifyDataSetChanged()
                } catch (e: JSONException) {
                    Log.e("MeteoApp", "Erreur JSON", e)
                    Toast.makeText(this, "Erreur de données", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e("MeteoApp", "Erreur réseau: ${error.message}")
                Toast.makeText(this, "Erreur réseau", Toast.LENGTH_SHORT).show()
            }
        )

        queue.add(request)
    }
}
