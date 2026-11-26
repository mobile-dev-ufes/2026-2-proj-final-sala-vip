package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentClubBinding
import com.mobile.salavip.ui.adapter.MemberAvatarAdapter
import com.mobile.salavip.viewModels.ClubVM

class ClubFragment : Fragment() {
    private lateinit var clubVM: ClubVM
    private lateinit var binding: FragmentClubBinding
    private lateinit var avatarAdapter: MemberAvatarAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentClubBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        clubVM = ViewModelProvider(this).get(ClubVM::class.java)

        val clubId = arguments?.getString("clubId")
        if (clubId == null) {
            findNavController().popBackStack()
            return
        }

        avatarAdapter = MemberAvatarAdapter()
        binding.recyclerMemberAvatars.adapter = avatarAdapter

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        setObserver()
        clubVM.startObserving(clubId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        clubVM.stopObserving()
    }

    private fun setObserver() {
        clubVM.club.observe(viewLifecycleOwner) { club ->
            binding.textClubName.text = club.name
        }
        clubVM.avatars.observe(viewLifecycleOwner) { avatarAdapter.updateList(it) }
        clubVM.clubError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) {
                Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
            }
        }
    }
}