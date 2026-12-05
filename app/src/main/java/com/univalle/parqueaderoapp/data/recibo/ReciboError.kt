package com.univalle.parqueaderoapp.data.recibo

sealed class ReciboError : Exception() {

    class NoEncontrado : ReciboError()

    class Servidor : ReciboError()
}