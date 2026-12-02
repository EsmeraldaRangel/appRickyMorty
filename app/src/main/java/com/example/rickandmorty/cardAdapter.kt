package com.example.rickandmorty

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rickandmorty.data.CharacterEntity

class cardAdapter(
    private var personajes: List<CharacterEntity> = emptyList(),
    private val onFavoritoClick: (CharacterEntity) -> Unit = {},
    private val onCardClick: (CharacterEntity) -> Unit = {}
) : RecyclerView.Adapter<cardAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgPer: ImageView = view.findViewById(R.id.imag)
        val nombreP: TextView = view.findViewById(R.id.nombre)
        val estadoP: TextView = view.findViewById(R.id.estado)
        val ubicacionP: TextView = view.findViewById(R.id.ubicacion)
        val btnFavs: Button = view.findViewById(R.id.btn_fav_card)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_personaje, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val personaje = personajes[position]

        holder.nombreP.text = personaje.nombre
        holder.estadoP.text = "${personaje.estado} - ${personaje.especie}"
        holder.ubicacionP.text = personaje.ubicacion

        Glide.with(holder.itemView.context)
            .load(personaje.imagen)
            .into(holder.imgPer)

        holder.btnFavs.setOnClickListener {
            onFavoritoClick(personaje)
        }

        holder.itemView.setOnClickListener {
            onCardClick(personaje)
        }
    }

    override fun getItemCount(): Int = personajes.size

    fun actualizarLista(nuevaLista: List<CharacterEntity>) {
        personajes = nuevaLista
        notifyDataSetChanged()
    }
}