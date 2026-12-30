package ma.projet.soapclient.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import ma.projet.soapclient.R
import ma.projet.soapclient.beans.Compte
import java.text.SimpleDateFormat
import java.util.*

class CompteAdapter : RecyclerView.Adapter<CompteAdapter.CompteViewHolder>() {
    private val comptes = mutableListOf<Compte>()
    var onEditClick: ((Compte) -> Unit)? = null
    var onDeleteClick: ((Compte) -> Unit)? = null

    fun updateComptes(newComptes: List<Compte>) {
        comptes.clear()
        comptes.addAll(newComptes)
        notifyDataSetChanged()
    }

    fun removeCompte(compte: Compte) {
        val position = comptes.indexOf(compte)
        if (position >= 0) {
            comptes.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = CompteViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item, parent, false))

    override fun onBindViewHolder(holder: CompteViewHolder, position: Int) =
        holder.bind(comptes[position])

    override fun getItemCount() = comptes.size

    inner class CompteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        fun bind(compte: Compte) {
            itemView.findViewById<TextView>(R.id.textId).text = "Compte Numéro ${compte.id}"
            itemView.findViewById<TextView>(R.id.textSolde).text = "${compte.solde} DH"
            itemView.findViewById<Chip>(R.id.textType).text = compte.type.name
            itemView.findViewById<TextView>(R.id.textDate).text =
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(compte.dateCreation)
            itemView.findViewById<MaterialButton>(R.id.btnEdit)
                .setOnClickListener { onEditClick?.invoke(compte) }
            itemView.findViewById<MaterialButton>(R.id.btnDelete)
                .setOnClickListener { onDeleteClick?.invoke(compte) }
        }
    }
}
