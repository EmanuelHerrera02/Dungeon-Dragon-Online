package dndonline.model

final case class Player(id: String, name: String):
  require(id.trim.nonEmpty, "El identificador del jugador no puede estar vacío")
  require(name.trim.nonEmpty, "El nombre del jugador no puede estar vacío")

object Player:
  def fromProfile(profile: PlayerProfile): Player =
    Player(id = profile.id, name = profile.name)
