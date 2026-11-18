package com.mobile.salavip.ui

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
    private val auth = FirebaseAuth.getInstance()

    private  var binding: FragmentLoginBinding? = null;

    private val viewModel: AuthVM by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            FragmentLoginBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()
        if(auth.currentUser != null){
            auth.signOut()
            Toast.makeText(requireContext(), "Já tem user", Toast.LENGTH_SHORT).show()
        }
        binding!!.loginButton.setOnClickListener {
            viewModel.loginUser(binding!!.emailBox.text.toString(), binding!!.passwordBox.text.toString())
        }
        binding!!.subscribeHint.setOnClickListener({
            findNavController().navigate(R.id.action_loginFragment_to_subscribeFragment)
        })


    }
    private fun observeViewModel() {
        viewModel.msg.observe(this) { resultado ->
            resultado.onSuccess {
                Toast.makeText(requireContext(), "Login realizado com sucesso", Toast.LENGTH_SHORT).show()

            }.onFailure { erro ->
                Toast.makeText(requireContext(), erro.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}