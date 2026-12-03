package dndonline.model

import java.time.Instant
import java.util.UUID

final case class DiceRoll(
    id: String,
    dieSides: Int,
    results: Vector[Int],
    rolledAt: Instant
):
  require(id.trim.nonEmpty, "La tirada debe tener un identificador")
  require(dieSides >= 2, "El dado debe tener al menos dos caras")
  require(results.nonEmpty, "La tirada debe contener al menos un resultado")
  require(results.forall(result => result >= 1 && result <= dieSides), "Los resultados deben estar dentro del rango del dado")

object DiceRoll:
  def create(dieSides: Int, results: Vector[Int], rolledAt: Instant = Instant.now()): DiceRoll =
    DiceRoll(UUID.randomUUID().toString, dieSides, results, rolledAt)
