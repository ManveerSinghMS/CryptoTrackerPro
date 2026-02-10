package com.example.cryptotrackerpro

import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.navArgs
import com.example.cryptotrackerpro.utils.ShakeDetector
import com.example.cryptotrackerpro.viewmodel.CryptoDetailViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

class CryptoDetailFragment : Fragment() {

    private val args: CryptoDetailFragmentArgs by navArgs()
    private lateinit var viewModel: CryptoDetailViewModel

    // View
    private lateinit var lineChart: LineChart
    private lateinit var tvName: TextView
    private lateinit var tvSymbol: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvPrediction: TextView

    // VARIABILI PER I SENSORI (SHAKE)
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private lateinit var shakeDetector: ShakeDetector


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_crypto_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // SETUP SENSORI
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        shakeDetector = ShakeDetector {

            performShakeAction()
        }

        // SETUP UI
        lineChart = view.findViewById(R.id.lineChart)
        tvName = view.findViewById(R.id.tvDetailName)
        tvSymbol = view.findViewById(R.id.tvDetailSymbol)
        tvPrice = view.findViewById(R.id.tvDetailPrice)
        tvPrediction = view.findViewById(R.id.tvPredictionValue)
        val btnAlert: Button = view.findViewById(R.id.btnSetAlert)

        val symbol = args.symbol
        val name = args.name
        val price = args.price

        tvName.text = name
        tvSymbol.text = symbol
        tvPrice.text = "$${"%.2f".format(price)}"

        // VIEWMODEL
        viewModel = ViewModelProvider(this).get(CryptoDetailViewModel::class.java)

        viewModel.chartData.observe(viewLifecycleOwner, Observer { data ->
            if (data != null && data.isNotEmpty()) {
                setupChart(data)
            }
        })

        viewModel.prediction.observe(viewLifecycleOwner) { pred ->
            if (pred != null) {
                val direction = if (pred.will_go_up) "SALIRÀ 🚀" else "SCENDERÀ 📉"
                val colorRes = if (pred.will_go_up) R.color.positive_green else R.color.negative_red
                val color = requireContext().getColor(colorRes)

                tvPrediction.text = "$direction (${pred.confidence}%)"
                tvPrediction.setTextColor(color)
            } else {
                tvPrediction.text = "Dati insufficienti"
                tvPrediction.setTextColor(Color.GRAY)
            }
        }

        btnAlert.setOnClickListener {
            showAlertDialog(symbol)
        }

        // CARICAMENTO INIZIALE
        viewModel.fetchHistory(symbol)
        viewModel.fetchPrediction(symbol)
    }

    //  GESTIONE CICLO DI VITA SENSORI
    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(shakeDetector, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(shakeDetector)
    }

    // AZIONE SHAKE
    private fun performShakeAction() {
        // Vibrazione
        val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(200)
        }

        Toast.makeText(requireContext(), "🔄 Aggiorno dati per ${args.symbol}...", Toast.LENGTH_SHORT).show()

        // Ricarica Grafico e Previsione
        viewModel.fetchHistory(args.symbol)
        viewModel.fetchPrediction(args.symbol)
    }

    //
    private fun showAlertDialog(symbol: String) {
        val context = requireContext()
        val builder = android.app.AlertDialog.Builder(context)
        builder.setTitle("Nuovo Alert per $symbol")


        val container = android.widget.LinearLayout(context)
        container.orientation = android.widget.LinearLayout.VERTICAL
        container.setPadding(50, 40, 50, 10)


        val input = android.widget.EditText(context)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        input.hint = "Prezzo target"
        container.addView(input)



        val radioGroup = android.widget.RadioGroup(context)
        radioGroup.orientation = android.widget.RadioGroup.VERTICAL
        radioGroup.setPadding(0, 20, 0, 0)


        val rbUp = android.widget.RadioButton(context)
        rbUp.text = "Avvisa se SALE sopra ( > )"
        rbUp.id = android.view.View.generateViewId()


        val rbDown = android.widget.RadioButton(context)
        rbDown.text = "Avvisa se SCENDE sotto ( < )"
        rbDown.id = android.view.View.generateViewId()


        radioGroup.addView(rbUp)
        radioGroup.addView(rbDown)


        radioGroup.check(rbUp.id)


        container.addView(radioGroup)

        builder.setView(container)

        // Tasto Salva
        builder.setPositiveButton("Salva") { _, _ ->
            val text = input.text.toString()
            if (text.isNotEmpty()) {

                val selectedId = radioGroup.checkedRadioButtonId
                val isGreater = (selectedId == rbUp.id) // True se è selezionato "Sale", False se "Scende"

                // Salviamo l'alert
                viewModel.createAlert(symbol, text.toDouble(), isGreater)

                android.widget.Toast.makeText(context, "Alert Salvato!", android.widget.Toast.LENGTH_SHORT).show()

                // Forza controllo immediato
                val oneTimeReq = androidx.work.OneTimeWorkRequestBuilder<com.example.cryptotrackerpro.worker.CryptoWorker>().build()
                androidx.work.WorkManager.getInstance(context).enqueue(oneTimeReq)
            }
        }

        builder.setNegativeButton("Annulla") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun setupChart(data: List<List<Double>>) {
        val entries = ArrayList<Entry>()
        for (item in data) {
            entries.add(Entry(item[0].toFloat(), item[1].toFloat()))
        }

        val dataSet = LineDataSet(entries, "${args.symbol} (7 Giorni)")
        val colorPrimary = requireContext().getColor(R.color.secondary_30)
        dataSet.color = colorPrimary
        dataSet.setDrawCircles(false)
        dataSet.setDrawValues(false)
        dataSet.lineWidth = 2f
        dataSet.setDrawFilled(true)
        dataSet.fillColor = colorPrimary
        dataSet.fillAlpha = 30

        lineChart.data = LineData(dataSet)
        lineChart.description.isEnabled = false
        lineChart.xAxis.isEnabled = false
        lineChart.axisRight.isEnabled = false
        lineChart.invalidate()
    }
}