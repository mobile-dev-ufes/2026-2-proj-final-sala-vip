package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentCreateClubBinding
import com.mobile.salavip.viewModels.ClubVM

/**
 * Tela de criação de um novo clube de cinema.
 *
 * Permite ao usuário informar o nome do clube, valida e envia os dados para o [ClubVM].
 * Quando o clube é criado com sucesso, navega diretamente para o [ClubFragment] passando o
 * `clubId` gerado e remove esta tela da pilha de navegação para evitar retorno acidental.
 */
class CreateClubFragment : Fragment(), View.OnClickListener {
    private lateinit var clubVM: ClubVM

    private lateinit var binding: FragmentCreateClubBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCreateClubBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        clubVM = ViewModelProvider(this).get(ClubVM::class.java)

        binding.btnCreateClub.setOnClickListener(this)
        binding.btnBack.setOnClickListener(this)
        binding.editTextClubName.doAfterTextChanged { binding.textNameError.visibility = View.GONE }

        setObserver()
    }

    /**
     * Observa o [ClubVM]: exibe ou oculta mensagens de erro de validação no campo de nome,
     * desabilita o botão de criação durante o carregamento e redireciona para a tela do
     * clube recém-criado assim que a operação é concluída.
     */
    private fun setObserver() {
        clubVM.error.observe(viewLifecycleOwner) { errorId ->
            if (errorId != null) {
                binding.textNameError.visibility = View.VISIBLE
                binding.textNameError.text = getString(errorId)
            } else {
                binding.textNameError.visibility = View.GONE
            }
        }
        clubVM.createdClub.observe(viewLifecycleOwner) { club ->
            if (club != null) {
                clubVM.clubCreatedHandled()
                findNavController().navigate(
                    R.id.clubFragment,
                    Bundle().apply{putString("clubId", club.id)},
                    NavOptions.Builder()
                        .setPopUpTo(R.id.createClubFragment, true)
                        .build()
                )
            }
        }
        clubVM.loading.observe(viewLifecycleOwner) {
            binding.btnCreateClub.isEnabled = !it
        }
    }

    /**
     * Trata os cliques nos botões da tela: envia o nome digitado para criação do clube no
     * [ClubVM] ou retorna para a tela anterior ao tocar em Voltar.
     *
     * @param v View que recebeu o clique.
     */
    override fun onClick(v: View) {
        if (v.id == binding.btnCreateClub.id) {
            clubVM.createClub(binding.editTextClubName.text.toString())

        } else if (v.id == binding.btnBack.id) {
            findNavController().popBackStack()
        }
    }

}

