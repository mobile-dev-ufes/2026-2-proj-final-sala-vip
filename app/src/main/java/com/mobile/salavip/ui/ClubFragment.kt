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
import com.mobile.salavip.data.model.Session
import com.mobile.salavip.databinding.FragmentClubBinding
import com.mobile.salavip.ui.adapter.MemberAvatarAdapter
import com.mobile.salavip.viewModels.ClubVM
import com.mobile.salavip.viewModels.SessionVM
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ClubFragment : Fragment() {
    private lateinit var clubVM: ClubVM
    private lateinit var sessionVM: SessionVM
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
        sessionVM = ViewModelProvider(this).get(SessionVM::class.java)

        val clubId = arguments?.getString("clubId")
        if (clubId == null) {
            findNavController().popBackStack()
            return
        }

        binding.btnNewSession.setOnClickListener {
            findNavController().navigate(R.id.createSessionFragment, Bundle().apply { putString("clubId", clubId)})
        }
        binding.btnVote.setOnClickListener {
            findNavController().navigate(R.id.sessionFragment, Bundle().apply { putString("clubId", clubId)})
        }


        avatarAdapter = MemberAvatarAdapter()
        binding.recyclerMemberAvatars.adapter = avatarAdapter

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        setObserver(clubId)
        clubVM.startObserving(clubId)
        sessionVM.observeSession(clubId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        clubVM.stopObserving()
        sessionVM.stopObserving()
    }

    private fun setObserver(clubId: String) {
        clubVM.club.observe(viewLifecycleOwner) { club ->
            binding.textClubName.text = club.name
        }
        clubVM.avatars.observe(viewLifecycleOwner) { avatarAdapter.updateList(it) }
        clubVM.clubError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) {
                Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
            }
        }
        sessionVM.session.observe(viewLifecycleOwner) { session -> showSession(session, clubId) }
        sessionVM.suggestions.observe(viewLifecycleOwner) { updateSessionStatus() }

    }
    private fun showSession(session: Session?, clubId: String) {
        val hasSession = session != null
        binding.groupSession.visibility = if (hasSession) View.VISIBLE else View.GONE
        binding.groupNoSession.visibility = if (hasSession) View.GONE else View.VISIBLE
        if (session == null) return

        binding.textSessionDate.text = session.date?.toDate()?.let { formatSessionDate(it) } ?: ""
        sessionVM.observeSuggestions(clubId, session.id)
        updateSessionStatus()
    }

    private fun updateSessionStatus() {
        val count = sessionVM.suggestions.value?.size ?: 0
        binding.textSessionStatus.text = listOf(
            getString(R.string.session_voting_open),
            resources.getQuantityString(R.plurals.session_suggestions_count, count, count)
        ).joinToString(" · ")
    }

    private fun formatSessionDate(date: Date): String {
        val day = SimpleDateFormat("EEE dd/MM", Locale.forLanguageTag("pt-BR")).format(date)
            .replace(".", "")
            .replaceFirstChar { it.uppercase() }
        val cal = Calendar.getInstance().apply { time = date }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val time = if (minute == 0) "${hour}h" else "${hour}h" + "%02d".format(minute)
        return "$day · $time"
    }
}