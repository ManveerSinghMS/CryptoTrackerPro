package com.example.cryptotrackerpro

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cryptotrackerpro.utils.ShakeDetector
import com.example.cryptotrackerpro.viewmodel.CryptoViewModel

class CryptoListFragment : Fragment() {

    private lateinit var viewModel: CryptoViewModel
    private lateinit var cryptoAdapter: CryptoAdapter

    // --- VARIABILI PER I SENSORI ---
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private lateinit var shakeDetector: ShakeDetector
    // -------------------------------

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_crypto_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. SETUP SENSORI
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Definiamo cosa succede quando scuoti
        shakeDetector = ShakeDetector {
            // SHAKE RILEVATO!
            performShakeAction()
        }

        // ... (resto del codice uguale a prima) ...
        cryptoAdapter = CryptoAdapter { crypto ->
            val symbol = crypto.symbol
            val price = crypto.price.toFloat() // Convertiamo in Float
            val name = crypto.name

            val action = CryptoListFragmentDirections
                .actionCryptoListFragmentToCryptoDetailFragment(symbol, price, name)

            findNavController().navigate(action)
        }

        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = cryptoAdapter

        viewModel = ViewModelProvider(this).get(CryptoViewModel::class.java)
        viewModel.allCryptos.observe(viewLifecycleOwner, Observer { cryptos ->
            cryptos?.let { cryptoAdapter.updateList(it) }
        })
    }

    //  ATTIVAZIONE SENSORI (Solo quando la schermata è visibile)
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

    // --- AZIONE SHAKE ---
    private fun performShakeAction() {
        // 1. Vibrazione (Feedback aptico)
        vibratePhone()

        // 2. Messaggio utente
        Toast.makeText(requireContext(), "🔄 Aggiornamento in corso...", Toast.LENGTH_SHORT).show()

        // 3. Aggiornamento dati
        viewModel.forceRefresh()
    }

    private fun vibratePhone() {
        val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(200)
        }
    }
}