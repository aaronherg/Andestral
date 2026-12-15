package com.gooservis.andestral.shared

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ValidatorQRLink(val empresaUuid:String,val tipo:String,val numero:String)

object ValidatorQRLinkBus {
    private val _link=MutableStateFlow<ValidatorQRLink?>(null)
    val link=_link.asStateFlow()
    fun abrir(url:String?){
        if(url.isNullOrBlank())return
        val query=url.substringAfter('?',"")
        val params=query.split('&').mapNotNull{part->val i=part.indexOf('=');if(i<=0)null else part.substring(0,i) to part.substring(i+1)}.toMap()
        val empresa=params["empresa"].orEmpty();val tipo=params["tipo"].orEmpty();val numero=params["numero"].orEmpty()
        if(empresa.isNotBlank()&&numero.isNotBlank()&&(tipo.equals("suscripcion",true)||tipo.equals("pago",true)))_link.value=ValidatorQRLink(empresa,tipo,numero)
    }
    fun cerrar(){_link.value=null}
}
