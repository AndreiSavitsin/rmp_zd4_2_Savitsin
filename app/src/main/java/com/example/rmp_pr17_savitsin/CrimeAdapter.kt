package com.example.rmp_pr17_savitsin

import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CrimeAdapter (
    private var crimes: List<Crime>,
    private val onClick: (Crime) -> Unit
) : RecyclerView.Adapter<CrimeAdapter.CrimeHolder>()
{
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CrimeAdapter.CrimeHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_crime, parent, false)
        return CrimeHolder(view)
    }

    override fun onBindViewHolder(holder: CrimeAdapter.CrimeHolder, position: Int) {
        val crime = crimes[position]
        holder.bind(crime)
    }

    override fun getItemCount(): Int = crimes.size

    fun updateData(newCrimes: List<Crime>) {
        crimes = newCrimes
        notifyDataSetChanged()
    }

    inner class CrimeHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.crime_title)
        private val dateTextView: TextView = itemView.findViewById(R.id.crime_date)
        private val typeTextView: TextView = itemView.findViewById(R.id.crime_type)
        private val senderTextView: TextView = itemView.findViewById(R.id.crime_sender)
        private val solvedImageView: ImageView = itemView.findViewById(R.id.crime_solved_icon)

        fun bind(crime: Crime) {
            titleTextView.text = crime.title
            val dateString = DateFormat.format("EEE MMM dd HH:mm:ss z yyyy", crime.date).toString()
            dateTextView.text = dateString
            typeTextView.text = crime.type

            if (crime.sender.isBlank()) {
                senderTextView.visibility = View.GONE
            } else {
                senderTextView.visibility = View.VISIBLE
                senderTextView.text = "Отправитель: ${crime.sender}"
            }

            solvedImageView.visibility = if (crime.isSolved) View.VISIBLE else View.INVISIBLE

            itemView.setOnClickListener {
                onClick(crime)
            }
        }
    }
}