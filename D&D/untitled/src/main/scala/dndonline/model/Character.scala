package dndonline.model

import java.util.UUID

final case class Character(id: String, name: String):
  require(id.trim.nonEmpty, "El identificador del personaje no puede estar vacío")
  require(name.trim.nonEmpty, "El nombre del personaje no puede estar vacío")

object Character:
  def create(name: String): Character =
    Character(UUID.randomUUID().toString, name.trim)
