package com.example.rmp_pr17_savitsin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.concurrent.thread

class InfoFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CrimeAdapter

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
            val crimes = CrimeRepository.get().getCrimes()
            requireActivity().runOnUiThread {
                adapter.updateData(crimes)
            }
        }
    }

    private fun openCrimeDetails(crimeId: String) {
        val fragment = CrimeFragment.newInstance(crimeId)
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}