package dndonline.service

import dndonline.model.{DiceRoll, DieType}
import java.security.SecureRandom

trait DiceRoller:
  def roll(dieType: DieType, quantity: Int): DiceRoll

final class SecureDiceRoller(maximumQuantity: Int = 100) extends DiceRoller:
  require(maximumQuantity >= 1, "La cantidad máxima debe ser positiva")
  private val random = new SecureRandom()

  override def roll(dieType: DieType, quantity: Int): DiceRoll =
    require(quantity >= 1 && quantity <= maximumQuantity, s"La cantidad debe estar entre 1 y $maximumQuantity")
    DiceRoll.create(dieType, Vector.fill(quantity)(random.nextInt(dieType.sides) + 1))
