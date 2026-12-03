package dndonline.model

import java.time.Instant
import java.util.UUID

final case class DiceRoll(
    id: String,
    dieType: DieType,
    results: Vector[Int],
    rolledAt: Instant
):
  require(id.trim.nonEmpty, "La tirada debe tener un identificador")
  require(results.nonEmpty, "La tirada debe contener al menos un resultado")
  require(results.forall(result => result >= 1 && result <= dieType.sides), "Los resultados deben estar dentro del rango del dado")

  def quantity: Int = results.size

  def total: Int = results.sum

  def notation: String = s"${quantity}${dieType.label}"

object DiceRoll:
  def create(dieType: DieType, results: Vector[Int], rolledAt: Instant = Instant.now()): DiceRoll =
    DiceRoll(UUID.randomUUID().toString, dieType, results, rolledAt)
