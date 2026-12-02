package dndonline.model

final case class PlayerProfile(name: String):
  require(name.trim.nonEmpty, "El nombre del jugador no puede estar vacío")
