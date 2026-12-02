package dndonline.model

import java.util.UUID

final case class PlayerProfile(
    name: String,
    id: String = UUID.randomUUID().toString
):
  require(name.trim.nonEmpty, "El nombre del jugador no puede estar vacío")
  require(id.trim.nonEmpty, "El identificador del jugador no puede estar vacío")
