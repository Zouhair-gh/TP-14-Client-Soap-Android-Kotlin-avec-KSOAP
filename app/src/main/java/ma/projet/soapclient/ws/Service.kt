package ma.projet.soapclient.ws

import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapPrimitive
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Service {
    private val namespace = "http://ws.soapAcount/"
    private val url = "http://10.0.2.2:8082/services/ws"
    private val methodGetComptes = "getComptes"
    private val methodCreateCompte = "createCompte"
    private val methodDeleteCompte = "deleteCompte"

    fun getComptes(): List<Compte> {
        val request = SoapObject(namespace, methodGetComptes)
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        val transport = HttpTransportSE(url)
        val comptes = mutableListOf<Compte>()
        try {
            transport.call("", envelope)
            val response = envelope.bodyIn as? SoapObject ?: return comptes
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            for (index in 0 until response.propertyCount) {
                val soapCompte = response.getProperty(index) as? SoapObject ?: continue
                val idValue = soapCompte.getPropertySafelyAsString("id")
                val soldeValue = soapCompte.getPropertySafelyAsString("solde")
                val dateValue = soapCompte.getPropertySafelyAsString("dateCreation")
                val typeValue = soapCompte.getPropertySafelyAsString("type")
                val compte = Compte(
                    id = idValue.toLongOrNull(),
                    solde = soldeValue.toDoubleOrNull() ?: 0.0,
                    dateCreation = formatter.parse(dateValue) ?: Date(),
                    type = runCatching { TypeCompte.valueOf(typeValue) }.getOrDefault(TypeCompte.COURANT)
                )
                comptes.add(compte)
            }
        } catch (exception: Exception) {
            exception.printStackTrace()
        }
        return comptes
    }

    fun createCompte(solde: Double, type: TypeCompte): Boolean {
        val request = SoapObject(namespace, methodCreateCompte).apply {
            addProperty("solde", solde)
            addProperty("type", type.name)
        }
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        val transport = HttpTransportSE(url)
        return try {
            transport.call("", envelope)
            true
        } catch (exception: Exception) {
            exception.printStackTrace()
            false
        }
    }

    fun deleteCompte(id: Long): Boolean {
        val request = SoapObject(namespace, methodDeleteCompte).apply {
            addProperty("id", id)
        }
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        val transport = HttpTransportSE(url)
        return try {
            transport.call("", envelope)
            val response = envelope.response
            when (response) {
                is SoapPrimitive -> response.toString().toBoolean()
                is Boolean -> response
                else -> false
            }
        } catch (exception: Exception) {
            exception.printStackTrace()
            false
        }
    }
}
