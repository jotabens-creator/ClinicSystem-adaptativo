package pe.edu.utp.clinicsystem.plugins

import java.util.{List as JList}

import scala.jdk.CollectionConverters.*

import pe.edu.utp.clinicsystem.model.{TurnoPaciente, ValidadorTurno}
import pe.edu.utp.clinicsystem.plugin.{AbstractStrategy, Context, StrategyPlugin}

/**
 * Plugin preciso (Scala 3): calcula un puntaje de prioridad clínica por turno
 * (urgencia del motivo + factor de edad + estado) y ordena de mayor a menor
 * prioridad. Valida y elimina duplicados como el plugin seguro.
 *
 * Cumple el mismo contrato Java (`Strategy`), por lo que el núcleo lo carga
 * por Reflection igual que a los plugins escritos en Java.
 */
@StrategyPlugin(
  id = "precise",
  language = "Scala",
  description = "Prioridad clínica ponderada por urgencia, edad y estado (máxima precisión)"
)
class PreciseStrategy
    extends AbstractStrategy[JList[TurnoPaciente], JList[TurnoPaciente]]("precise") {

  override def supports(c: Context): Boolean =
    c.getLoadSize <= PreciseStrategy.MaxLoad

  override protected def doExecute(
      input: JList[TurnoPaciente],
      avisos: JList[String]
  ): JList[TurnoPaciente] = {
    val todos = input.asScala.toList
    val validos = todos
      .filter(t => t != null && ValidadorTurno.esValido(t))
      .distinctBy(_.getCitaId)

    val descartados = todos.size - validos.size
    if (descartados > 0) {
      avisos.add(s"Turnos descartados (inválidos o duplicados): $descartados")
    }

    val ordenados = validos.sortBy(t =>
      (-PreciseStrategy.puntaje(t), t.getFecha, t.getHora, t.getCitaId)
    )
    java.util.List.copyOf(ordenados.asJava)
  }

  override protected def resumen(salida: JList[TurnoPaciente]): String =
    s"Cola priorizada por puntaje clínico: ${salida.size} turnos"
}

object PreciseStrategy {

  /** Máxima cantidad de turnos que este plugin acepta (costo de cálculo). */
  val MaxLoad: Int = 5000

  private val Urgencias: List[(String, Int)] = List(
    "dolor de pecho" -> 50,
    "dificultad para respirar" -> 50,
    "emergencia" -> 50,
    "sangrado" -> 35,
    "fiebre" -> 25,
    "dolor" -> 15
  )

  /** Puntaje de prioridad: mayor valor se atiende antes. */
  def puntaje(t: TurnoPaciente): Int = {
    val motivo = Option(t.getMotivo).getOrElse("").toLowerCase
    val urgencia = Urgencias.collect { case (clave, pts) if motivo.contains(clave) => pts }
      .maxOption
      .getOrElse(0)
    val edad = t.getEdad
    val factorEdad =
      if (edad <= 5 || edad >= 65) 20
      else if (edad >= 50) 10
      else 0
    val estado = if ("Confirmada" == t.getEstado) 5 else 0
    urgencia + factorEdad + estado
  }
}
