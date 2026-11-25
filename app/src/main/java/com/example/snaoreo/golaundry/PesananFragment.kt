package com.example.snaoreo.golaundry

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.snaoreo.databinding.FragmentPesananBinding

class PesananFragment : Fragment() {

    private var _binding: FragmentPesananBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPesananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnPesanLagi1.setOnClickListener {
            Toast.makeText(requireContext(), "Memesan ulang pesanan #GL-8951", Toast.LENGTH_SHORT).show()
        }

        binding.btnPesanLagi2.setOnClickListener {
            Toast.makeText(requireContext(), "Memesan ulang pesanan #GL-8812", Toast.LENGTH_SHORT).show()
        }

        binding.btnPesanLagi3.setOnClickListener {
            Toast.makeText(requireContext(), "Memesan ulang pesanan #GL-8740", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
