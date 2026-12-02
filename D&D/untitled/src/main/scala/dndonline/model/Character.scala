package dndonline.model

import java.util.UUID

final case class Character(
    id: String,
    name: String,
    campaignId: String,
    ownerPlayerId: String
):
  require(id.trim.nonEmpty, "El identificador del personaje no puede estar vacío")
  require(name.trim.nonEmpty, "El nombre del personaje no puede estar vacío")
  require(campaignId.trim.nonEmpty, "El personaje debe pertenecer a una campaña")
  require(ownerPlayerId.trim.nonEmpty, "El personaje debe pertenecer a un jugador")

object Character:
  def create(name: String, campaignId: String, ownerPlayerId: String): Character =
    Character(UUID.randomUUID().toString, name.trim, campaignId, ownerPlayerId)
