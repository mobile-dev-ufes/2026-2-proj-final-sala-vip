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
import com.mobile.salavip.util.DateFormater
import com.mobile.salavip.viewModels.ClubVM
import com.mobile.salavip.viewModels.ProfileVM
import com.mobile.salavip.viewModels.SessionVM

/**
 * Tela principal de detalhes de um clube de cinema.
 *
 * Exibe o nome do clube, os avatares dos membros, o ranking dos filmes já avaliados e um
 * card dinâmico para gerenciar a sessão atual (votar em uma sessão aberta, criar uma nova
 * sessão ou avaliar o filme vencedor da última sessão encerrada). Também permite compartilhar
 * o código de convite e sair do clube.
 *
 * Recebe pela navegação o identificador do clube (`clubId`).
 * Inicia a observação em tempo real no [ClubVM] e no [SessionVM] ao criar a view
 * e encerra os listeners em [onDestroyView].
 */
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

    /**
     * Abre o seletor de compartilhamento do Android com uma mensagem contendo o nome do clube
     * e o seu código de convite. Não faz nada se os dados do clube ainda não estiverem carregados.
     */
    private fun shareInvite() {
        val club = clubVM.club.value ?: return
        val text = getString(R.string.invite_share_message, club.name, club.inviteCode)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.invite_share_chooser)))
    }

    /**
     * Observa o [ClubVM], o [SessionVM] e o [ProfileVM]: atualiza os dados do clube, avatares,
     * ranking, estado do botão de sair, mensagens de erro (ignoradas se o usuário estiver
     * saindo do clube) e o card de sessão conforme o estado ou o idioma muda.
     */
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

    /**
     * Atualiza o card de sessão conforme o estado atual:
     * - Se houver uma sessão aberta, exibe data/hora, status de votação aberta e direciona o
     *   botão principal para o [SessionFragment].
     * - Caso contrário, exibe o vencedor da última sessão encerrada (se houver), direciona o
     *   botão principal para criar uma nova sessão no [CreateSessionFragment] e mostra o botão
     *   de avaliação para o [RateSessionFragment] quando houver filme vencedor definido.
     */
    private fun updateCard() {
        val open = sessionVM.session.value
        val closed = sessionVM.lastClosedSession.value

        if (open != null) {

            val context = requireContext()
            binding.textSessionDate.text = DateFormater.dateTime(context, open.date.toDate().time)
            binding.textSessionStatus.setText(R.string.session_voting_open)
            binding.btnVote.setText(R.string.vote_movie_btn)
            binding.btnVote.setOnClickListener {
                findNavController().navigate(R.id.sessionFragment, Bundle().apply { putString("clubId", clubId) })
            }
            binding.btnRateSession.visibility = View.GONE
        } else {
            binding.textSessionDate.setText(R.string.no_next_session)
            binding.textSessionStatus.text = closed?.winnerTitle?.let {
                getString(R.string.last_session_winner, DateFormater.shortDate(requireContext(),closed.date.toDate().time), it)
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

    /**
     * Indica se o usuário está no processo de sair do clube ou já concluiu a saída, usado
     * para evitar exibir erros de permissão do Firestore disparados após a remoção do membro.
     *
     * @return `true` se a saída estiver em andamento ou concluída; `false` caso contrário.
     */
    private fun isLeaving() = clubVM.leaving.value == true || clubVM.left.value == true

    /**
     * Exibe um diálogo de confirmação antes de remover o usuário do clube, adaptando a
     * mensagem caso o usuário atual seja o criador/dono do clube.
     */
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