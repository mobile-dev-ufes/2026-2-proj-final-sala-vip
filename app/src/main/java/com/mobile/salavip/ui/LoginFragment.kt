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
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentLoginBinding
import com.mobile.salavip.viewModels.AuthVM

/**
 * Fragmento responsável pela interface de login do aplicativo.
 *
 * Verifica se há uma sessão ativa e valida as credenciais do usuário por meio da [AuthVM].
 * Em caso de sucesso, redireciona para o fluxo principal em [MainActivity], ou permite
 * navegar para o cadastro em [SubscribeFragment].
 */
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
            Toast.makeText(requireContext(), R.string.successful_login, Toast.LENGTH_SHORT).show()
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

    /**
     * Verifica se o login foi realizado com falha ou sucesso.
     *
     * Se com falha exibe a respectiva mensagem de erro através de um toast,
     * caso contrário dá mensagem de sucesso e começa a nova atividade.
     */
    private fun observeViewModel() {
        viewModel.msg.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), R.string.successful_login, Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), MainActivity::class.java)
                startActivity(intent)
                requireActivity().finish()

            }.onFailure { error ->
                Toast.makeText(requireContext(), error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
    }
}