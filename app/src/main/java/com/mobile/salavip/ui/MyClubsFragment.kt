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
        clubVM.loadMyClubs()   // recarrega ao voltar para a tela
    }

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

    private fun openClub(club: Club) {
        findNavController().navigate(R.id.clubFragment, Bundle().apply{putString("clubId", club.id)})
    }
}