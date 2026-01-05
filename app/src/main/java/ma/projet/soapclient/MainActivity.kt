package ma.projet.soapclient

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ma.projet.soapclient.adapter.CompteAdapter
import ma.projet.soapclient.beans.TypeCompte
import ma.projet.soapclient.databinding.ActivityMainBinding
import ma.projet.soapclient.ws.Service

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val service = Service()
    private val adapter = CompteAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerComptes.layoutManager = LinearLayoutManager(this)
        binding.recyclerComptes.adapter = adapter

        adapter.onDeleteClick = { compte ->
            Thread {
                val identifier = compte.id
                if (identifier != null && service.deleteCompte(identifier)) {
                    runOnUiThread { adapter.removeCompte(compte) }
                }
            }.start()
        }

        adapter.onEditClick = { compte ->
            // Placeholder for edit logic, could open a dialog to update the compte.
        }

        binding.btnAddCompte.setOnClickListener {
            Thread {
                val created = service.createCompte(1000.0, TypeCompte.COURANT)
                if (created) {
                    loadComptes()
                }
            }.start()
        }

        loadComptes()
    }

    private fun loadComptes() {
        Thread {
            val comptes = service.getComptes()
            runOnUiThread { adapter.updateComptes(comptes) }
        }.start()
    }
}
