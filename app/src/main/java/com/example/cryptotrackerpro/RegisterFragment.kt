package com.example.cryptotrackerpro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.cryptotrackerpro.viewmodel.AuthViewModel

class RegisterFragment : Fragment() {

    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(AuthViewModel::class.java)

        val etUser = view.findViewById<EditText>(R.id.etRegUsername)
        val etPass = view.findViewById<EditText>(R.id.etRegPassword)
        val btnReg = view.findViewById<Button>(R.id.btnRegister)

        btnReg.setOnClickListener {
            val user = etUser.text.toString()
            val pass = etPass.text.toString()

            if (user.isNotEmpty() && pass.isNotEmpty()) {
                viewModel.register(user, pass)
            }
        }

        // Osserva il risultato della registrazione
        viewModel.registerResult.observe(viewLifecycleOwner) { success ->
            if (success == true) {
                Toast.makeText(context, "Account creato! Ora fai Login.", Toast.LENGTH_LONG).show()
                // Torna indietro al login
                findNavController().popBackStack()
            } else if (success == false) {
                Toast.makeText(context, "Errore! Username già usato?", Toast.LENGTH_SHORT).show()
            }
        }
    }
}