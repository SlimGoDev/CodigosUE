package com.example.calculadora

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.calculadora.databinding.ActivityMainBinding
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.cbrt
import kotlin.math.abs

// Implementamos la interfaz OnClickListener (View) para poder agrupar los botones "Acciones en común"
class MainActivity : AppCompatActivity(), View.OnClickListener {

    // Todos los elementos gráficos que se van a gestionar
    private lateinit var binding: ActivityMainBinding

    // Declaración de las variables que se van a usar
    private var primerNumero: Double? = null
    private var operador: String? = null
    private var limpiarEnSiguienteDigito: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        // Juntamos lo lógico (this) con lo gráfico
        this.setContentView(binding.root)
    }

    // Por si acaso, separamos los ciclos de vida del "onCreate" del "onStart"
    // "Lógica de negocio" (picar código a partir de aquí)
    override fun onStart() {
        super.onStart()
        // Llamamos a la función configurarListeners()
        configurarListeners()
    }

    private fun configurarListeners() {
        // Diferenciamos cuál de los botones es el pulsado
        // Botones numéricos
        // Creamos una colección de los botones de los números y la recoremos
        val botonesNumeros = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3, binding.btn4,
            binding.btn5, binding.btn6, binding.btn7, binding.btn8, binding.btn9)
        for (botonNum in botonesNumeros) {
            botonNum.setOnClickListener(this)
        }

        // Punto, signo, borrar, porcentaje, AC e igual
        binding.btnPoint.setOnClickListener(this)
        binding.btnNeg.setOnClickListener(this)
        binding.btnDel.setOnClickListener(this)
        binding.btnPorc.setOnClickListener(this)
        binding.btnAC.setOnClickListener(this)
        binding.btnEquals.setOnClickListener(this)

        // Operadores básicos
        binding.btnAdd.setOnClickListener(this)
        binding.btnSubtract.setOnClickListener(this)
        binding.btnMulti.setOnClickListener(this)
        binding.btnDiv.setOnClickListener(this)

        // Botones científicos (solo existen en la vista horizontal --> Null Safety)
        val botonesCientificos = listOf(
            binding.btnSquareRoot, binding.btnCubeRoot, binding.btnToSquare, binding.btnToCube,
            binding.btnPower, binding.btnAbs, binding.btnOneOver, binding.btnPi, binding.btnEuler)
        for (botoneCientifico in botonesCientificos) {
            botoneCientifico?.setOnClickListener(this)
        }

    }

    // Definimos el método "onClick"
    // p0 es el elemento que ha lanzado el evento
    override fun onClick(p0: View?) {
        // Intentamos convertir p0 en un Button, si no es un Button devuelve un null (hacemos Null Safety) y el Operador Elvis para salir de aplicación en caso de Null
        val boton = p0 as? Button ?: return
        // Como EXTRA hacemos que el móvil vibre cuando pulsamos sobre cualquier botón a modo de confirmación
        boton.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)

        val numeroActual = binding.tvResult.text.toString()
        // Acciones en común
        when (boton.id) {
            // Números del 0 al 9
            binding.btn0.id, binding.btn1.id, binding.btn2.id, binding.btn3.id, binding.btn4.id,
            binding.btn5.id, binding.btn6.id, binding.btn7.id, binding.btn8.id, binding.btn9.id -> {
                val digito = boton.text.toString()
                // Internacionalizamos con "resources.getString(R.string.error)"
                if (numeroActual == "0" || numeroActual == resources.getString(R.string.error) || limpiarEnSiguienteDigito) {
                    binding.tvResult.text = digito
                    limpiarEnSiguienteDigito = false
                } else {
                    binding.tvResult.append(digito)
                }
            }

            // Punto Decimal
            binding.btnPoint.id -> {
                if (numeroActual == resources.getString(R.string.error) || limpiarEnSiguienteDigito) {
                    binding.tvResult.text = "0."
                    limpiarEnSiguienteDigito = false
                } else if (!numeroActual.contains(".")) {
                    binding.tvResult.append(".")
                }
            }

            // Cambiar Signo (+/-)
            binding.btnNeg.id -> {
                if (numeroActual == "0" || numeroActual == resources.getString(R.string.error)) return

                if (numeroActual.startsWith("-")) {
                    binding.tvResult.text = numeroActual.removePrefix("-")
                } else {
                    binding.tvResult.text = "-$numeroActual"
                }
            }

            // Borrar Último Dígito (⌫)
            binding.btnDel.id -> {
                if (numeroActual == resources.getString(R.string.error) || limpiarEnSiguienteDigito) {
                    binding.tvResult.text = "0"
                    limpiarEnSiguienteDigito = false
                    return
                }

                if (numeroActual.length > 1) {
                    val sinUltimo = numeroActual.dropLast(1)
                    binding.tvResult.text = if (sinUltimo == "-") "0" else sinUltimo
                } else {
                    binding.tvResult.text = "0"
                }
            }

            // Porcentaje (%)
            binding.btnPorc.id -> {
                val numero = numeroActual.toDoubleOrNull() ?: return
                val porcentaje = if (primerNumero != null && operador != null) {
                    (primerNumero!! * numero) / 100.0
                } else {
                    numero / 100.0
                }
                binding.tvResult.text = limpiarCeros(porcentaje)
                limpiarEnSiguienteDigito = true
            }

            // Operadores básicos (+, -, ×, ÷) y Elevado a (xʸ)
            binding.btnAdd.id, binding.btnSubtract.id, binding.btnMulti.id, binding.btnDiv.id, R.id.btnPower -> {
                val numero = numeroActual.toDoubleOrNull() ?: return
                primerNumero = numero
                operador = if (boton.id == R.id.btnPower) "^" else boton.text.toString()
                binding.tvOperation.text = "${limpiarCeros(numero)} $operador"
                limpiarEnSiguienteDigito = true
            }

            // Igual (=)
            binding.btnEquals.id -> {
                val primero = primerNumero ?: return
                val op = operador ?: return
                val segundo = numeroActual.toDoubleOrNull() ?: return

                binding.tvOperation.text = "${limpiarCeros(primero)} $op ${limpiarCeros(segundo)} ="

                val resultado = when (op) {
                    "+" -> primero + segundo
                    "-" -> primero - segundo
                    "×" -> primero * segundo
                    "^" -> primero.pow(segundo)
                    "÷" -> {
                        if (segundo == 0.0) {
                            binding.tvResult.text = resources.getString(R.string.error_div_zero)
                            primerNumero = null
                            operador = null
                            limpiarEnSiguienteDigito = true
                            return
                        }
                        primero / segundo
                    }
                    else -> segundo
                }

                mostrarResultado(resultado)
                primerNumero = null
                operador = null
                limpiarEnSiguienteDigito = true
            }

            // Limpiar todo (AC)
            binding.btnAC.id -> {
                primerNumero = null
                operador = null
                limpiarEnSiguienteDigito = false
                binding.tvOperation.text = ""
                binding.tvResult.text = "0"
            }

            // Operaciones Científicas
            R.id.btnSquareRoot -> {
                val numero = numeroActual.toDoubleOrNull() ?: return
                if (numero < 0.0) {
                    binding.tvResult.text = resources.getString(R.string.error_sqrt)
                    limpiarEnSiguienteDigito = true
                    return
                }
                binding.tvOperation.text = "√(${limpiarCeros(numero)})"
                mostrarResultado(sqrt(numero))
                limpiarEnSiguienteDigito = true
            }

            R.id.btnCubeRoot -> {
                val numero = numeroActual.toDoubleOrNull() ?: return
                binding.tvOperation.text = "∛(${limpiarCeros(numero)})"
                mostrarResultado(cbrt(numero))
                limpiarEnSiguienteDigito = true
            }

            R.id.btnToSquare -> {
                val numero = numeroActual.toDoubleOrNull() ?: return
                binding.tvOperation.text = "(${limpiarCeros(numero)})²"
                mostrarResultado(numero * numero)
                limpiarEnSiguienteDigito = true
            }

            R.id.btnToCube -> {
                val numero = numeroActual.toDoubleOrNull() ?: return
                binding.tvOperation.text = "(${limpiarCeros(numero)})³"
                mostrarResultado(numero * numero * numero)
                limpiarEnSiguienteDigito = true
            }

            R.id.btnAbs -> {
                val numero = numeroActual.toDoubleOrNull() ?: return
                binding.tvOperation.text = "|${limpiarCeros(numero)}|"
                mostrarResultado(abs(numero))
                limpiarEnSiguienteDigito = true
            }

            R.id.btnOneOver -> {
                val numero = numeroActual.toDoubleOrNull() ?: return
                if (numero == 0.0) {
                    binding.tvResult.text = resources.getString(R.string.error)
                    limpiarEnSiguienteDigito = true
                    return
                }
                binding.tvOperation.text = "1/(${limpiarCeros(numero)})"
                mostrarResultado(1.0 / numero)
                limpiarEnSiguienteDigito = true
            }

            // Constantes π y e
            R.id.btnPi -> {
                binding.tvResult.text = limpiarCeros(Math.PI)
                limpiarEnSiguienteDigito = false
            }

            R.id.btnEuler -> {
                binding.tvResult.text = limpiarCeros(Math.E)
                limpiarEnSiguienteDigito = false
            }

        }
    }

    private fun mostrarResultado(valor: Double) {
        if (valor.isNaN() || valor.isInfinite()) {
            binding.tvResult.text = resources.getString(R.string.error)
        } else {
            binding.tvResult.text = limpiarCeros(valor)
        }
    }

    // Quita el ".0" cuando el resultado es un número entero (ej: 4.0 -> 4)
    private fun limpiarCeros(valor: Double): String {
        val texto = valor.toString()
        return if (texto.endsWith(".0")) texto.removeSuffix(".0") else texto
    }
}