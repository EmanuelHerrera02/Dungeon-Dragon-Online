package dndonline.repository

import dndonline.model.DiceRoll
import scala.collection.mutable.ArrayBuffer

trait DiceRollHistory:
  def record(roll: DiceRoll): Unit
  def list(): Seq[DiceRoll]

final class InMemoryDiceRollHistory extends DiceRollHistory:
  private val rolls = ArrayBuffer.empty[DiceRoll]

  override def record(roll: DiceRoll): Unit =
    rolls += roll

  override def list(): Seq[DiceRoll] =
    rolls.reverse.toVector
