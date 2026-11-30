package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.mobile.salavip.R
import com.mobile.salavip.data.model.Club
import com.mobile.salavip.databinding.FragmentMyClubsBinding
import com.mobile.salavip.ui.adapter.ClubAdapter
import com.mobile.salavip.viewModels.ClubVM

/**
 * Tela principal de listagem e entrada em clubes de cinema do usuário.
 *
 * Exibe os clubes dos quais o usuário participa por meio do [ClubAdapter], permite ingressar
 * em um clube existente informando seu código de convite pelo [ClubVM] e oferece acesso à
 * tela de criação de novos clubes ([CreateClubFragment]). A lista é recarregada sempre que
 * a tela volta ao primeiro plano em [onResume].
 */
class MyClubsFragment : Fragment() {
    private lateinit var clubVM: ClubVM
    private lateinit var binding: FragmentMyClubsBinding
    private lateinit var adapter: ClubAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMyClubsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        clubVM = ViewModelProvider(this).get(ClubVM::class.java)

        adapter = ClubAdapter { club -> openClub(club) }
        binding.recyclerMyClub.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerMyClub.adapter = adapter

        binding.createClubBtn.setOnClickListener {
            findNavController().navigate(R.id.createClubFragment)
        }
        binding.enterClubBtn.setOnClickListener {
            clubVM.joinClub(binding.editTextCode.text.toString())
        }

        setObserver()
    }

    override fun onResume() {
        super.onResume()
        clubVM.loadMyClubs()
    }

    /**
     * Observa o [ClubVM]: atualiza a lista de clubes e o aviso de lista vazia, controla o
     * estado do botão de entrada, exibe mensagens de erro ao listar ou ingressar via [Toast]
     * e abre a tela do clube assim que o usuário entra por código de convite.
     */
    private fun setObserver() {
        clubVM.clubItems.observe(viewLifecycleOwner) { items ->
            adapter.updateList(items)
            binding.textEmptyClubs.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }

        clubVM.listError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) {
                Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
            }
        }

        clubVM.joining.observe(viewLifecycleOwner) {
            binding.enterClubBtn.isEnabled = !it
        }

        clubVM.joinError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) {
                Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
            }
        }

        clubVM.joinedClub.observe(viewLifecycleOwner) { club ->
            if (club != null) {
                clubVM.joinedClubHandled()
                binding.editTextCode.text?.clear()
                openClub(club)
            }
        }
    }

    /**
     * Navega para a tela de detalhes do clube ([ClubFragment]) enviando o identificador do
     * clube selecionado.
     *
     * @param club Clube que será aberto.
     */
    private fun openClub(club: Club) {
        findNavController().navigate(R.id.clubFragment, Bundle().apply{putString("clubId", club.id)})
    }
}