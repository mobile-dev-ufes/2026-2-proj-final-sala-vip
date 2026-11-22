package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentSearchBinding
import com.mobile.salavip.viewModels.SearchVM
import kotlin.getValue

class SearchFragment : Fragment() {
    private  var binding: FragmentSearchBinding? = null;

    private val viewModel: SearchVM by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            FragmentSearchBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding!!.btnSearch.setOnClickListener {
        }

    }
    companion object {
       
    }
}