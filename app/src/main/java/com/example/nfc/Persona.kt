package com.example.nfc

class Persona {
    var nombre: String
    var edad: Int

    // Constructor secundario
    constructor(nombre: String, edad: Int) {
        this.nombre = nombre
        this.edad = edad
    }

    fun saludar() {
        println("Hola, me llamo $nombre y mi edad es: $edad")
    }
}
