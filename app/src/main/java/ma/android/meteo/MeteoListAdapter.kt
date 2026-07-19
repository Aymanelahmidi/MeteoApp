package ma.android.meteo

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView

class MeteoListAdapter(context: Context, private val items: List<MeteoItem>) :
    ArrayAdapter<MeteoItem>(context, R.layout.list_item_layout, items) {

    // Correspondance condition météo → drawable
    private val icons = mapOf(
        "Clear"       to R.drawable.ic_clear,
        "Clouds"      to R.drawable.ic_clouds,
        "Rain"        to R.drawable.ic_rain,
        "Drizzle"     to R.drawable.ic_rain,
        "Thunderstorm" to R.drawable.ic_thunderstorm,
        "Snow"        to R.drawable.ic_clouds
    )

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_layout, parent, false)

        val item = items[position]

        view.findViewById<TextView>(R.id.textViewDate).text      = item.date
        view.findViewById<TextView>(R.id.textViewTempMin).text   = "${item.tempMin} °C"
        view.findViewById<TextView>(R.id.textViewTempMAX).text   = "${item.tempMax} °C"
        view.findViewById<TextView>(R.id.textViewPression).text  = "${item.pression} hPa"
        view.findViewById<TextView>(R.id.textViewHumidite).text  = "${item.humidite} %"

        val iconRes = icons[item.condition] ?: R.drawable.ic_clear
        view.findViewById<ImageView>(R.id.imageView).setImageResource(iconRes)

        return view
    }
}
