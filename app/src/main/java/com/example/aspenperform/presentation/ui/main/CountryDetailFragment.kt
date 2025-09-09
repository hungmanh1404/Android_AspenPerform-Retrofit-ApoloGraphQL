package com.example.aspenperform.presentation.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.aspenperform.data.repository.CountriesRepository
import com.example.aspenperform.data.sources.remote.services.ApolloClient as ApolloProvider
import com.example.aspenperform.data.sources.remote.services.CountryAPIService
import com.example.aspenperform.databinding.FragmentCountryDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CountryDetailFragment : Fragment() {

    private var _binding: FragmentCountryDetailBinding? = null
    private val binding get() = _binding

    private val apollo by lazy { ApolloProvider().client }
    private val repository by lazy { CountriesRepository(CountryAPIService(apollo)) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCountryDetailBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val code = arguments?.getString(ARG_CODE) ?: return
        fetchDetail(code)
    }

    private fun setLoading(isLoading: Boolean) {
        binding?.progressDetail?.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        binding?.tvErrorDetail?.apply {
            text = message
            visibility = View.VISIBLE
        }
    }

    private fun fetchDetail(code: String) {
        setLoading(true)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) { repository.getCountryDetail(code) }
                val country = response.data?.country
                if (country == null) {
                    showError("No data")
                } else {
                    binding?.tvName?.text = "${country.name} (${country.code})"
                    binding?.tvEmoji?.text = country.emoji
                    binding?.tvNative?.text = country.native ?: "N/A"
                    binding?.tvCapital?.text = country.capital ?: "N/A"
                    binding?.tvCurrency?.text = country.currency ?: "N/A"
                    binding?.tvLanguages?.text = country.languages.joinToString { it.name ?: it.code ?: "-" }
                }
            } catch (e: Exception) {
                showError(e.message ?: "Unknown error")
            } finally {
                setLoading(false)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_CODE = "arg_code"
        fun newInstance(code: String): CountryDetailFragment {
            val f = CountryDetailFragment()
            f.arguments = Bundle().apply { putString(ARG_CODE, code) }
            return f
        }
    }
}


