package com.mobile.salavip.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mobile.salavip.databinding.FragmentProfileBinding
import com.mobile.salavip.viewModels.ProfileVM

/**
 * Tela de perfil do usuário responsável por mostrar suas informações básicas e o permitir fazer o gerenciamento de
 * prefeêrncias  do app (idioma, tema e notificações), além disso permite o logout redirecionando para [AuthActivity].
 */
class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding

    private val profileVm: ProfileVM by viewModels()

    /**
     * Códigos de idioma suportados, mapeados conforme a ordem das opções no seletor (`languageSwitcher`).
     */
    private val languageOptions = listOf("pt", "en")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setObservers()
        profileVm.loadProfile()
        binding.switchTheme.isChecked = profileVm.isDark.value ?: true
        binding.switchTheme.setOnCheckedChangeListener { _, bool ->
            profileVm.SwitchTheme(bool)
        }
        binding.logoutButton.setOnClickListener {
            profileVm.logout()
        }
        binding.switchNotifications.isChecked = profileVm.notifications.value ?: true
        binding.switchNotifications.setOnCheckedChangeListener { _, bool ->
            profileVm.setNotifications(bool)
        }
        binding.languageSwitcher.setSelection(
            languageOptions.indexOf(profileVm.language.value).coerceAtLeast(0)
        )

        binding.languageSwitcher.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                    profileVm.setLanguage(languageOptions[pos])
                }

                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
    }

    /**
     * Pega as informações do perfil do usuário e as coloca na tela, por meio do [ProfileVM];
     * Observa e expõe a ocorrência de erro ao carregar o perfil.
     * Executa o logout.
     */
    private fun setObservers() {
        profileVm.profile.observe(viewLifecycleOwner) { profile ->
            binding.textUsername.text = profile.displayName
            binding.textEmail.text = profile.email
            binding.textProfileInitials.text = initials(profile.displayName)
        }
        profileVm.error.observe(viewLifecycleOwner) { msgRes ->
            Toast.makeText(requireContext(), msgRes, Toast.LENGTH_SHORT).show()
        }
        profileVm.loggedOut.observe(viewLifecycleOwner) { loggedOut ->
            if (loggedOut == true) {
                val intent = Intent(requireContext(), AuthActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
    }

    /**
     * Permite pegar até as duas primeiras iniciais do usuário para ser colocado no seu ícone de perfil.
     *
     * @param name Nome completo ou de exibição do usuário.
     * @return Primeira letra do primeiro e do último nome (ou apenas uma letra, se houver um único nome).
     */
    private fun initials(name: String): String {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> ""
            parts.size == 1 -> parts[0].take(1).uppercase()
            else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
        }
    }
}
