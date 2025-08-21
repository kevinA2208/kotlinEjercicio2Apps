package com.example.ejercicio2kotlin

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.ejercicio2kotlin.ui.theme.Ejercicio2kotlinTheme


// MODELOS
open class Persona(
    var nombre: String,
    var id: String,
    var genero: String,
    var email: String
)

data class Direccion(
    var calle: String,
    var numero: String,
    var barrio: String,
    var ciudad: String,
    var codigoPostal: String
)

class Paciente(
    nombre: String,
    id: String,
    genero: String,
    email: String,
    var telefono: String,
    var direccion: Direccion,
    var internado: Boolean = false
) : Persona(nombre, id, genero, email)

class Medico(
    nombre: String,
    id: String,
    genero: String,
    email: String,
    var licencia: String,
    var especialidad: String,
    var anioIngreso: Int,
    var salario: Double,
    var pacientes: MutableList<Paciente> = mutableListOf()
) : Persona(nombre, id, genero, email)

class Hospital(
    var nombre: String,
    var nit: String,
    var direccion: Direccion
) {
    private val medicos = mutableListOf<Medico>()
    private val pacientes = mutableListOf<Paciente>()

    // FUNCIONES DE MEDICOS EN HOSPITAL
    fun agregarMedico(medico: Medico) = medicos.add(medico)
    fun listarMedicos(): List<Medico> = medicos
    fun buscarMedicoPorId(id: String): Medico? = medicos.find { it.id == id }
    fun actualizarMedico(id: String, nuevoMedico: Medico): Boolean {
        val index = medicos.indexOfFirst { it.id == id }
        return if (index != -1) {
            medicos[index] = nuevoMedico
            true
        } else false
    }
    fun eliminarMedico(id: String): Boolean = medicos.removeIf { it.id == id }

    // FUNCIONES DE PACIENTES EN HOSPITAL
    fun agregarPaciente(paciente: Paciente) = pacientes.add(paciente)
    fun listarPacientes(): List<Paciente> = pacientes
    fun buscarPacientePorId(id: String): Paciente? = pacientes.find { it.id == id }
    fun actualizarPaciente(id: String, nuevoPaciente: Paciente): Boolean {
        val index = pacientes.indexOfFirst { it.id == id }
        return if (index != -1) {
            pacientes[index] = nuevoPaciente
            true
        } else false
    }
    fun eliminarPaciente(id: String): Boolean = pacientes.removeIf { it.id == id }

    // FUNCIONALIDADES EXTRA
    fun calcularTotalSalarios(): Double = medicos.sumOf { it.salario }
    fun calcularSalariosPorEspecialidad(): Map<String, Double> =
        medicos.groupBy { it.especialidad }.mapValues { it.value.sumOf { m -> m.salario } }
    fun porcentajePacientesPorGenero(): Map<String, Double> {
        val total = pacientes.size.toDouble()
        return if (total == 0.0) emptyMap()
        else pacientes.groupBy { it.genero }.mapValues { (it.value.size / total) * 100 }
    }
    fun cantidadMedicosPorEspecialidad(): Map<String, Int> =
        medicos.groupBy { it.especialidad }.mapValues { it.value.size }
    fun medicoMasAntiguo(): Medico? = medicos.minByOrNull { it.anioIngreso }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ejercicio2kotlinTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        // Gestion hospital
        val direccionHospital = Direccion("Calle 10", "123", "Centro", "Bogotá", "110111")
        val hospital = Hospital("Hospital Central", "123456789", direccionHospital)

        // Gestion de medicos
        val medico1 = Medico("Juan Pérez", "M001", "Masculino", "juan@hospital.com", "LIC123", "Cardiología", 2010, 5000.0)
        val medico2 = Medico("Ana López", "M002", "Femenino", "ana@hospital.com", "LIC456", "Pediatría", 2015, 4500.0)

        hospital.agregarMedico(medico1)
        hospital.agregarMedico(medico2)
        Log.d("CRUD", "Médicos iniciales: ${hospital.listarMedicos().map { it.nombre }}")

        val medicoActualizado = Medico("Juan Pérez Actualizado", "M001", "Masculino", "juan@hospital.com", "LIC123", "Neurología", 2010, 6000.0)
        hospital.actualizarMedico("M001", medicoActualizado)
        Log.d("CRUD", "Médicos después de update: ${hospital.listarMedicos().map { it.nombre + " - " + it.especialidad }}")

        hospital.eliminarMedico("M002")
        Log.d("CRUD", "Médicos después de delete: ${hospital.listarMedicos().map { it.nombre }}")

        // Gestion de pacientes
        val paciente1 = Paciente("Carlos Ruiz", "P001", "Masculino", "carlos@gmail.com", "311222333", Direccion("Calle 5", "10", "Norte", "Bogotá", "110112"))
        val paciente2 = Paciente("Ana Sofia", "P002", "Femenino", "ana@gmail.com", "311222333", Direccion("Calle 5", "10", "Norte", "Bogotá", "110112"))
        hospital.agregarPaciente(paciente1)
        hospital.agregarPaciente(paciente2)
        Log.d("CRUD", "Pacientes iniciales: ${hospital.listarPacientes().map { it.nombre }}")

        val pacienteActualizado = Paciente("Carlos Ruiz Actualizado", "P001", "Masculino", "carlos@gmail.com", "300111222", Direccion("Calle 20", "55", "Sur", "Bogotá", "110113"))
        hospital.actualizarPaciente("P001", pacienteActualizado)
        Log.d("CRUD", "Paciente actualizado: ${hospital.buscarPacientePorId("P001")?.nombre}")


        // Metodos extras
        Log.d("CRUD", "Total salarios: ${hospital.calcularTotalSalarios()}")
        Log.d("CRUD", "Salarios por especialidad: ${hospital.calcularSalariosPorEspecialidad()}")
        Log.d("CRUD", "Porcentaje pacientes por género: ${hospital.porcentajePacientesPorGenero()}")
        Log.d("CRUD", "Cantidad médicos por especialidad: ${hospital.cantidadMedicosPorEspecialidad()}")
        Log.d("CRUD", "Médico más antiguo: ${hospital.medicoMasAntiguo()?.nombre}")
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Ejercicio2kotlinTheme {
        Greeting("Android")
    }
}