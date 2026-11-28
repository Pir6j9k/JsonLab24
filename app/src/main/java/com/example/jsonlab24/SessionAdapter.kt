package com.example.jsonlab24

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SessionAdapter(
    private val sessions: List<Session>
) : RecyclerView.Adapter<SessionAdapter.SessionViewHolder>() {

    // Хранение элементов одной строки списка
    class SessionViewHolder(
        view: View
    ) : RecyclerView.ViewHolder(view) {

        val title: TextView =
            view.findViewById(android.R.id.text1)

        val description: TextView =
            view.findViewById(android.R.id.text2)
    }

    // Создание строки списка
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SessionViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                android.R.layout.simple_list_item_2,
                parent,
                false
            )

        return SessionViewHolder(view)
    }

    // Заполнение строки данными
    override fun onBindViewHolder(
        holder: SessionViewHolder,
        position: Int
    ) {

        val session = sessions[position]

        holder.title.text =
            "${session.film} — ${session.ticketPrice} ₽"

        val format = if (session.is3d) "3D" else "2D"

        val timeCount = session.times?.size

        val timesText = if (timeCount == null) {
            "Время не указано"
        } else {
            "Количество сеансов: $timeCount"
        }

        holder.description.text =
            "Зал № ${session.hall.number} | " +
                    "$timesText | $format"
    }

    // Количество строк в списке
    override fun getItemCount(): Int {
        return sessions.size
    }
}