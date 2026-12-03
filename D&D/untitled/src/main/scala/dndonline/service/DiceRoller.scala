package dndonline.service

import dndonline.model.DiceRoll
import java.security.SecureRandom

trait DiceRoller:
  def roll(dieSides: Int, quantity: Int): DiceRoll

final class SecureDiceRoller(maximumQuantity: Int = 100) extends DiceRoller:
  require(maximumQuantity >= 1, "La cantidad máxima debe ser positiva")
  private val random = new SecureRandom()

  override def roll(dieSides: Int, quantity: Int): DiceRoll =
    require(dieSides >= 2, "El dado debe tener al menos dos caras")
    require(quantity >= 1 && quantity <= maximumQuantity, s"La cantidad debe estar entre 1 y $maximumQuantity")
    DiceRoll.create(dieSides, Vector.fill(quantity)(random.nextInt(dieSides) + 1))
