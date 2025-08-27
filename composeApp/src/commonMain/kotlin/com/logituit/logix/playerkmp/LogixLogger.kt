package com.logituit.logix.playerkmp

import co.touchlab.kermit.Logger

object LogixLogger {
    fun d(tag: String = "Logix", message: String){
        if(isDebug){
            Logger.d(tag = tag, message = { message } )
        }
    }

    fun e(tag: String = "Logix", message: String){
        if(isDebug){
            Logger.d(tag = tag, message = { message } )
        }
    }

    fun i(tag: String = "Logix", message: String){
        if(isDebug){
            Logger.d(tag = tag, message = { message } )
        }
    }
}