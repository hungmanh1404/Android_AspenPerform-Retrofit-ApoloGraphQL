package com.example.aspenperform.presentation.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aspenperform.data.repository.CountriesRepository
import com.example.aspenperform.data.sources.remote.services.ApolloClient as ApolloProvider
import com.example.aspenperform.data.sources.remote.services.CountryAPIService
import com.example.aspenperform.databinding.FragmentListCountryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ListCountryFragment : Fragment() {

    private var _binding: FragmentListCountryBinding? = null
    private val binding get() = _binding

    private lateinit var countryAdapter: CountryAdapter

    private val apollo by lazy { ApolloProvider().client }
    private val repository by lazy { CountriesRepository(CountryAPIService(apollo)) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentListCountryBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        fetchCountries()
    }

    private fun setupRecycler() {
        countryAdapter = CountryAdapter(mutableListOf()) { country ->
            val code = country.code ?: return@CountryAdapter
            parentFragmentManager.beginTransaction()
                .replace(com.example.aspenperform.R.id.frameContainer, CountryDetailFragment.newInstance(code))
                .addToBackStack(null)
                .commit()
        }
        binding?.recyclerCountries?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = countryAdapter
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding?.progressBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        binding?.tvError?.apply {
            text = message
            visibility = View.VISIBLE
            postDelayed({ visibility = View.GONE }, 3000)
        }
    }

    private fun fetchCountries() {
        setLoading(true)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) { repository.getAllCountries() }
                val data = response.data
                val countries = data?.countries ?: emptyList()
                countryAdapter.updateData(countries)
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
}
