package com.example.noisetelemetry.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.noisetelemetry.R
import com.example.noisetelemetry.databinding.FragmentThresholdConfigBinding
import com.example.noisetelemetry.ui.viewmodel.ThresholdConfigViewModel
import com.example.noisetelemetry.ui.viewmodel.factory.NoiseDashboardViewModelFactory
import androidx.fragment.app.viewModels
import kotlinx.coroutines.launch

class ThresholdConfigFragment : Fragment() {
    private var _binding: FragmentThresholdConfigBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ThresholdConfigViewModel by viewModels { NoiseDashboardViewModelFactory(requireActivity().application) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentThresholdConfigBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profile.collect { profile ->
                    binding.sliderThreshold.progress = profile.thresholdDb.toInt()
                    binding.tvThresholdValue.text = "%.1f dB".format(profile.thresholdDb)
                    binding.etNotes.setText(profile.notes)
                    binding.switchEnabled.isChecked = profile.isEnabled
                }
            }
        }

        binding.sliderThreshold.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                viewModel.updateThreshold(progress.toFloat())
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.switchEnabled.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setEnabled(isChecked)
        }
        binding.etNotes.doAfterTextChanged {
            viewModel.updateNotes(it?.toString().orEmpty())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

private fun android.widget.EditText.doAfterTextChanged(afterChanged: (android.text.Editable?) -> Unit) {
    addTextChangedListener(object : android.text.TextWatcher {
        override fun afterTextChanged(s: android.text.Editable?) = afterChanged(s)
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    })
}
