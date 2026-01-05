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
import java.util.Locale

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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_compte, parent, false)
        return CompteViewHolder(view)
    }

    override fun onBindViewHolder(holder: CompteViewHolder, position: Int) {
        holder.bind(comptes[position])
    }

    override fun getItemCount(): Int = comptes.size

    inner class CompteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val idView: TextView = view.findViewById(R.id.textId)
        private val soldeView: TextView = view.findViewById(R.id.textSolde)
        private val typeChip: Chip = view.findViewById(R.id.textType)
        private val dateView: TextView = view.findViewById(R.id.textDate)
        private val editButton: MaterialButton = view.findViewById(R.id.btnEdit)
        private val deleteButton: MaterialButton = view.findViewById(R.id.btnDelete)
        private val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        fun bind(compte: Compte) {
            idView.text = idView.context.getString(R.string.compte_id, compte.id?.toString() ?: "--")
            soldeView.text = soldeView.context.getString(R.string.compte_solde, compte.solde)
            typeChip.text = compte.type.name
            dateView.text = formatter.format(compte.dateCreation)

            editButton.setOnClickListener { onEditClick?.invoke(compte) }
            deleteButton.setOnClickListener { onDeleteClick?.invoke(compte) }
        }
    }
}
