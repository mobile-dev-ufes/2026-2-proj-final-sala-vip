package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentSubscribeBinding
import com.mobile.salavip.viewModels.AuthVM
import kotlin.getValue

/**
 * Tela de cadastro responsável pelo registro do usuário no app sala vip.
 *
 * Pega os campos de nome, email, senha e os envia para o [AuthVM],após acionar o botão de inscrever,
 * para que as validações sejam feitas e posteriormente recebe as mensagens de erro ou sucesso. Além disso
 * possui um botão que leva de volta para o [LoginFragment]
 */
class SubscribeFragment : Fragment() {

    private  var binding: FragmentSubscribeBinding? = null;

    private val viewModel: AuthVM by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            FragmentSubscribeBinding.inflate(inflater, container, false)
        return binding!!.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()
        binding!!.subscribeButton.setOnClickListener {
            viewModel.subscribeUser(binding!!.nameBox.text.toString(),binding!!.emailBox.text.toString(), binding!!.passwordBox.text.toString(),binding!!.passwordBox2.text.toString())
        }
        binding!!.arrowBack.setOnClickListener({
            findNavController().navigate(R.id.action_subscribeFragment_to_loginFragment)
        })

    }

    /**
     *  Observa as mensagens para informar se o cadastro foi realizado com sucesso ou falha.
     */
    fun observeViewModel(){
        viewModel.msg.observe(viewLifecycleOwner){
            result -> result.onSuccess {
                Toast.makeText(requireContext(), R.string.successful_subscribing,
            Toast.LENGTH_SHORT).show()
            }.onFailure {
                error-> Toast.makeText(requireContext(),error.message,Toast.LENGTH_SHORT).show() }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
