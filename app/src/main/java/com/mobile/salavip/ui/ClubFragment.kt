package com.mobile.salavip.ui

import android.content.Intent
import android.os.Bundle

import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentClubBinding
import com.mobile.salavip.ui.adapter.MemberAvatarAdapter
import com.mobile.salavip.ui.adapter.RankingAdapter
import com.mobile.salavip.util.DataFormater
import com.mobile.salavip.viewModels.ClubVM
import com.mobile.salavip.viewModels.ProfileVM
import com.mobile.salavip.viewModels.SessionVM


class ClubFragment : Fragment() {
    private lateinit var clubVM: ClubVM
    private lateinit var sessionVM: SessionVM

    private lateinit var profileVM: ProfileVM
    private lateinit var binding: FragmentClubBinding
    private lateinit var avatarAdapter: MemberAvatarAdapter
    private val rankingAdapter = RankingAdapter()
    private var clubId = ""

    private lateinit var currentLanguage: String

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
        profileVM =  ViewModelProvider(this).get(ProfileVM::class.java)

        clubId = arguments?.getString("clubId") ?: run {
            findNavController().popBackStack()
            return
        }

        avatarAdapter = MemberAvatarAdapter()
        binding.recyclerMemberAvatars.adapter = avatarAdapter
        binding.recyclerRanking.adapter = rankingAdapter

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnInvite.setOnClickListener { shareInvite() }
        binding.btnLeaveClub.setOnClickListener { confirmLeave() }

        setObserver()
        clubVM.startObserving(clubId)
        sessionVM.observeSession(clubId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        clubVM.stopObserving()
        sessionVM.stopObserving()

    }

    private fun shareInvite() {
        val club = clubVM.club.value ?: return
        val text = getString(R.string.invite_share_message, club.name, club.inviteCode)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.invite_share_chooser)))
    }

    private fun setObserver() {
        clubVM.club.observe(viewLifecycleOwner) { club ->
            binding.textClubName.text = club.name
        }
        clubVM.avatars.observe(viewLifecycleOwner) { avatarAdapter.updateList(it) }
        clubVM.ranking.observe(viewLifecycleOwner) { rankingAdapter.updateList(it) }
        clubVM.leaving.observe(viewLifecycleOwner) { binding.btnLeaveClub.isEnabled = !it }
        clubVM.leaveError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
        }
        clubVM.left.observe(viewLifecycleOwner) { left ->
            if (left == true) findNavController().popBackStack()
        }
        clubVM.clubError.observe(viewLifecycleOwner) { resId ->
            if (resId != null && !isLeaving()) {
                Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
            }
        }

        sessionVM.session.observe(viewLifecycleOwner) { updateCard() }
        sessionVM.lastClosedSession.observe(viewLifecycleOwner) { updateCard() }
        sessionVM.loadError.observe(viewLifecycleOwner) { resId ->
            if (resId != null && !isLeaving()) {
                Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
            }
        }

        profileVM.language.observe(viewLifecycleOwner){ language ->
            currentLanguage = language
            updateCard()
        }
    }

    private fun updateCard() {
        val open = sessionVM.session.value
        val closed = sessionVM.lastClosedSession.value




        if (open != null) {

            val context = requireContext()
            binding.textSessionDate.text = DataFormater.dateTime(context, open.date.toDate().time)
            binding.textSessionStatus.setText(R.string.session_voting_open)
            binding.btnVote.setText(R.string.vote_movie_btn)
            binding.btnVote.setOnClickListener {
                findNavController().navigate(R.id.sessionFragment, Bundle().apply { putString("clubId", clubId) })
            }
            binding.btnRateSession.visibility = View.GONE
        } else {
            binding.textSessionDate.setText(R.string.no_next_session)
            binding.textSessionStatus.text = closed?.winnerTitle?.let {
                getString(R.string.last_session_winner, DataFormater.shortDate(requireContext(),closed.date.toDate().time), it)
            }.orEmpty()
            binding.btnVote.setText(R.string.new_session_btn)
            binding.btnVote.setOnClickListener {
                findNavController().navigate(R.id.createSessionFragment, Bundle().apply { putString("clubId", clubId) })
            }
            val winnerMovieId = closed?.winnerMovieId
            val winnerTitle = closed?.winnerTitle
            if (closed != null && winnerMovieId != null && winnerTitle != null) {
                binding.btnRateSession.visibility = View.VISIBLE
                binding.btnRateSession.setOnClickListener {
                    findNavController().navigate(R.id.rateSessionFragment, Bundle().apply {
                        putString("clubId", clubId)
                        putString("sessionId", closed.id)
                        putLong("movieId", winnerMovieId)
                        putString("title", winnerTitle)
                        putString("posterPath", sessionVM.winnerPoster.value)
                    })
                }
            } else {
                binding.btnRateSession.visibility = View.GONE
            }
        }
    }

    private fun isLeaving() = clubVM.leaving.value == true || clubVM.left.value == true

    private fun confirmLeave() {
        val message = if (clubVM.isOwner()) R.string.leave_club_owner_message
        else R.string.leave_club_message
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.leave_club_title)
            .setMessage(message)
            .setPositiveButton(R.string.leave_club_yes) { _, _ -> clubVM.leaveClub(clubId) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}