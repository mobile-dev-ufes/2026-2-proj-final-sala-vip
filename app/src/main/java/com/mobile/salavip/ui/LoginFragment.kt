package com.mobile.salavip.ui

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentLoginBinding
import com.mobile.salavip.viewModels.AuthVM

class LoginFragment : Fragment(){


    private lateinit var binding: FragmentLoginBinding

    private val viewModel: AuthVM by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()

        if(viewModel.isUserLoggedIn()){
            Toast.makeText(requireContext(), "Login realizado com sucesso", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), MainActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
        binding.loginButton.setOnClickListener {
            viewModel.loginUser(binding.emailBox.text.toString(), binding.passwordBox.text.toString())
        }
        binding.subscribeHint.setOnClickListener({
            findNavController().navigate(R.id.action_loginFragment_to_subscribeFragment)
        })


    }
    private fun observeViewModel() {
        viewModel.msg.observe(viewLifecycleOwner) { resultado ->
            resultado.onSuccess {
                Toast.makeText(requireContext(), "Login realizado com sucesso", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), MainActivity::class.java)
                startActivity(intent)
                requireActivity().finish()

            }.onFailure { erro ->
                Toast.makeText(requireContext(), erro.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
    }
}