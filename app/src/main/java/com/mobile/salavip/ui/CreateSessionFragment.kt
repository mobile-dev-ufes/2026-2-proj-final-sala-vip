package com.mobile.salavip.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentCreateSessionBinding
import com.mobile.salavip.viewModels.SessionVM
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Tela de agendamento de uma nova sessão de votação para um clube.
 *
 * Permite ao usuário escolher a data e o horário do encontro por meio de diálogos nativos
 * ([DatePickerDialog] e [TimePickerDialog]), valida os campos e solicita a criação ao
 * [SessionVM]. Recebe pela navegação o identificador do clube (`clubId`).
 * Retorna para o clube assim que a sessão é criada.
 */
class CreateSessionFragment : Fragment(), View.OnClickListener {
    private lateinit var binding: FragmentCreateSessionBinding
    private lateinit var sessionVM: SessionVM
    private var clubId = ""
    private var date: LocalDate? = null
    private var time: LocalTime? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentCreateSessionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionVM = ViewModelProvider(this).get(SessionVM::class.java)
        clubId = arguments?.getString("clubId") ?: run {
            findNavController().popBackStack()
            return
        }

        binding.btnBack.setOnClickListener(this)
        binding.editTextDate.setOnClickListener(this)
        binding.editTextTime.setOnClickListener(this)
        binding.btnCreateSession.setOnClickListener(this)
        setObservers()
    }

    /**
     * Trata os cliques nos elementos interativos da tela: volta à tela anterior, abre os
     * seletores de data ou horário ou envia os dados para criação da sessão no [SessionVM].
     *
     * @param v View que recebeu o clique.
     */
    override fun onClick(v: View) {
        when (v.id) {
            R.id.btn_back -> findNavController().popBackStack()
            R.id.edit_text_date -> showDatePicker()
            R.id.edit_text_time -> showTimePicker()
            R.id.btn_create_session -> sessionVM.createSession(clubId, date, time)
        }
    }

    /**
     * Abre um [DatePickerDialog] restringindo a seleção para a data atual em diante,
     * armazena a data escolhida em [date] e preenche o campo de texto no formato `dd/MM/yyyy`.
     */
    private fun showDatePicker() {
        val today = LocalDate.now()
        DatePickerDialog(requireContext(), { _, year, month, day ->
            val chosen = LocalDate.of(year, month + 1, day)   // o mês do Android começa em 0
            date = chosen
            binding.editTextDate.setText(chosen.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
        }, today.year, today.monthValue - 1, today.dayOfMonth).apply {
            datePicker.minDate = System.currentTimeMillis() - 1000
        }.show()
    }

    /**
     * Abre um [TimePickerDialog] em formato 24 horas (iniciando às 20:00 por padrão),
     * armazena o horário selecionado em [time] e o exibe formatado (`HH:mm`) no campo.
     */
    private fun showTimePicker() {
        TimePickerDialog(requireContext(), { _, hour, minute ->
            time = LocalTime.of(hour, minute)
            binding.editTextTime.setText(String.format("%02d:%02d", hour, minute))
        }, 20, 0, true).show()
    }

    /**
     * Observa o [SessionVM]: exibe ou oculta mensagens de erro de validação de data e hora,
     * desabilita o botão de criação durante o envio, mostra falhas gerais via [Toast] e volta
     * para a tela do clube quando a sessão é criada com sucesso.
     */
    private fun setObservers() {
        sessionVM.dateError.observe(viewLifecycleOwner) { resId ->
            showError(binding.textDateError, resId)
        }
        sessionVM.timeError.observe(viewLifecycleOwner) { resId ->
            showError(binding.textTimeError, resId)
        }
        sessionVM.creating.observe(viewLifecycleOwner) { binding.btnCreateSession.isEnabled = !it }
        sessionVM.createError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
        }
        sessionVM.created.observe(viewLifecycleOwner) { done ->
            if (done == true) {
                sessionVM.createdHandled()
                findNavController().popBackStack()
            }
        }
    }

    /**
     * Controla a visibilidade e o texto de um [TextView] de erro de formulário.
     *
     * @param view Campo de texto onde o erro será exibido.
     * @param resId ID do recurso de string da mensagem de erro, ou `null` para ocultar o aviso.
     */
    private fun showError(view: TextView, resId: Int?) {
        if (resId == null) {
            view.visibility = View.GONE
        } else {
            view.setText(resId)
            view.visibility = View.VISIBLE
        }
    }
}