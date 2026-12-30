package ma.projet.soapclient.ws

import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.SoapFault
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.*

class Service {
    private val NAMESPACE = "http://ws.soapAcount/"
    private val URL = "http://10.0.2.2:8082/services/ws"

    private fun appeler(request: SoapObject): SoapSerializationEnvelope {
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11)
        envelope.dotNet = false
        envelope.setOutputSoapObject(request)
        HttpTransportSE(URL).call("", envelope)
        (envelope.bodyIn as? SoapFault)?.let { throw it }
        return envelope
    }

    fun getComptes(): List<Compte> {
        val response = appeler(SoapObject(NAMESPACE, "getComptes")).bodyIn as SoapObject
        return (0 until response.propertyCount).map { i ->
            val s = response.getProperty(i) as SoapObject
            Compte(
                id = s.getPropertySafelyAsString("id").toLongOrNull(),
                solde = s.getPropertySafelyAsString("solde").toDoubleOrNull() ?: 0.0,
                dateCreation = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    .parse(s.getPropertySafelyAsString("dateCreation")) ?: Date(),
                type = TypeCompte.valueOf(s.getPropertySafelyAsString("type"))
            )
        }
    }

    fun createCompte(solde: Double, type: TypeCompte): Boolean = try {
        val request = SoapObject(NAMESPACE, "createCompte")
        request.addProperty("solde", solde.toString())
        request.addProperty("type", type.name)
        appeler(request)
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }

    fun deleteCompte(id: Long): Boolean = try {
        val request = SoapObject(NAMESPACE, "deleteCompte")
        request.addProperty("id", id)
        appeler(request).response.toString().toBoolean()
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}
