package ma.projet.soapclient

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ma.projet.soapclient.adapter.CompteAdapter
import ma.projet.soapclient.beans.TypeCompte
import ma.projet.soapclient.ws.Service

class MainActivity : AppCompatActivity() {
    private val adapter = CompteAdapter()
    private val service = Service()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        findViewById<Button>(R.id.fabAdd).setOnClickListener { showAddCompteDialog() }
        adapter.onEditClick = { message("Modification non fournie par le TP.") }
        adapter.onDeleteClick = { compte ->
            MaterialAlertDialogBuilder(this)
                .setTitle("Supprimer le compte")
                .setMessage("Voulez-vous vraiment supprimer ce compte ?")
                .setPositiveButton("Supprimer") { _, _ ->
                    lifecycleScope.launch {
                        val ok = withContext(Dispatchers.IO) { service.deleteCompte(compte.id!!) }
                        if (ok) adapter.removeCompte(compte)
                        message(if (ok) "Compte supprimé." else "Erreur lors de la suppression.")
                    }
                }
                .setNegativeButton("Annuler", null)
                .show()
        }
        loadComptes()
    }

    private fun message(texte: String) =
        Toast.makeText(this, texte, Toast.LENGTH_SHORT).show()

    private fun showAddCompteDialog() {
        val view = layoutInflater.inflate(R.layout.popup, null)
        MaterialAlertDialogBuilder(this)
            .setView(view)
            .setTitle("Nouveau compte")
            .setPositiveButton("Ajouter") { _, _ ->
                val solde = view.findViewById<TextInputEditText>(R.id.etSolde)
                    .text.toString().toDoubleOrNull() ?: 0.0
                val type = if (view.findViewById<RadioButton>(R.id.radioCourant).isChecked)
                    TypeCompte.COURANT else TypeCompte.EPARGNE
                lifecycleScope.launch {
                    val ok = withContext(Dispatchers.IO) { service.createCompte(solde, type) }
                    message(if (ok) "Compte ajouté." else "Erreur lors de l'ajout.")
                    if (ok) loadComptes()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun loadComptes() {
        lifecycleScope.launch {
            try {
                val comptes = withContext(Dispatchers.IO) { service.getComptes() }
                adapter.updateComptes(comptes)
                if (comptes.isEmpty()) message("Aucun compte trouvé.")
            } catch (e: Exception) {
                message("Erreur: ${e.message}")
            }
        }
    }
}
