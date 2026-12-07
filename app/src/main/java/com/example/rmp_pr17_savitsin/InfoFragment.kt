package com.example.rmp_pr17_savitsin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.concurrent.thread

class InfoFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CrimeAdapter
    private lateinit var filterSpinner: Spinner
    private var allCrimes: List<Crime> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_info, container, false)

        recyclerView = view.findViewById(R.id.crime_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = CrimeAdapter(emptyList()) { crime ->
            openCrimeDetails(crime.id)
        }
        recyclerView.adapter = adapter

        filterSpinner = view.findViewById(R.id.filter_spinner)
        val filterAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.crime_types_filter,
            android.R.layout.simple_spinner_item
        )
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        filterSpinner.adapter = filterAdapter

        filterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                applyFilter()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val addButton = view.findViewById<Button>(R.id.btn_add_crime)
        addButton.setOnClickListener {
            val newCrime = Crime()
            thread {
                CrimeRepository.get().addCrime(newCrime)
                requireActivity().runOnUiThread {
                    openCrimeDetails(newCrime.id)
                }
            }
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        loadCrimes()
    }

    private fun loadCrimes() {
        thread {
            allCrimes = CrimeRepository.get().getCrimes()
            requireActivity().runOnUiThread {
                applyFilter()
            }
        }
    }

    private fun applyFilter() {
        val selectedType = filterSpinner.selectedItem.toString()
        val filteredList = if (selectedType == "Все") {
            allCrimes
        } else {
            allCrimes.filter { it.type == selectedType }
        }
        adapter.updateData(filteredList)
    }

    private fun openCrimeDetails(crimeId: String) {
        val fragment = CrimeFragment.newInstance(crimeId)
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}