package com.example.cryptotrackerpro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.biometric.BiometricPrompt // IMPORTANTE
import androidx.core.content.ContextCompat // IMPORTANTE
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.cryptotrackerpro.utils.TokenManager
import com.example.cryptotrackerpro.viewmodel.AuthViewModel
import java.util.concurrent.Executor

class LoginFragment : Fragment() {

    private lateinit var viewModel: AuthViewModel
    private lateinit var tokenManager: TokenManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(AuthViewModel::class.java)
        tokenManager = TokenManager(requireContext())

        val etUser = view.findViewById<EditText>(R.id.etUsername)
        val etPass = view.findViewById<EditText>(R.id.etPassword)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)
        val tvRegister = view.findViewById<TextView>(R.id.tvGoToRegister)

        // 1. CONTROLLO INIZIALE: Se c'è già un token, prova il FaceID/Impronta
        if (tokenManager.getToken() != null) {
            showBiometricPrompt()
        }

        btnLogin.setOnClickListener {
            val user = etUser.text.toString()
            val pass = etPass.text.toString()
            if (user.isNotEmpty() && pass.isNotEmpty()) {
                viewModel.login(user, pass)
            } else {
                Toast.makeText(context, "Inserisci dati", Toast.LENGTH_SHORT).show()
            }
        }

        tvRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }

        viewModel.loginResult.observe(viewLifecycleOwner) { success ->
            if (success == true) {
                findNavController().navigate(R.id.action_login_to_list)
            } else if (success == false) {
                Toast.makeText(context, "Login Fallito!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // --- FUNZIONE PER  IMPRONTA ---
    private fun showBiometricPrompt() {
        // 1. Esecutore (serve per gestire il thread)
        val executor: Executor = ContextCompat.getMainExecutor(requireContext())


        val callback = object : BiometricPrompt.AuthenticationCallback() {

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)

                Toast.makeText(context, "Autenticazione Riuscita!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_login_to_list)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)

            }
        }

        // 3. Configura il Pop-up
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Accedi a CryptoTracker")
            .setSubtitle("Usa il tuo volto o l'impronta digitale")
            .setNegativeButtonText("Usa Password") // Tasto per annullare
            .build()

        // 4. Mostra il Pop-up
        val biometricPrompt = BiometricPrompt(this, executor, callback)
        biometricPrompt.authenticate(promptInfo)
    }
}