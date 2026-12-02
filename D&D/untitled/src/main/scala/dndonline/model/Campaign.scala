package dndonline.model

import java.time.Instant
import java.util.UUID

final case class Campaign(
    id: String,
    name: String,
    createdAt: Instant,
    creatorPlayerId: String,
    playerIds: Set[String],
    masterPlayerId: Option[String]
):
  require(id.trim.nonEmpty, "El identificador de la campaña no puede estar vacío")
  require(name.trim.nonEmpty, "El nombre de la campaña no puede estar vacío")
  require(creatorPlayerId.trim.nonEmpty, "La campaña debe tener un creador")
  require(playerIds.contains(creatorPlayerId), "El creador debe pertenecer a la campaña")
  require(masterPlayerId.forall(playerIds.contains), "El Master debe pertenecer a la campaña")

object Campaign:
  def draft(name: String, creatorPlayerId: String, now: Instant = Instant.now()): Campaign =
    Campaign(
      id = UUID.randomUUID().toString,
      name = name.trim,
      createdAt = now,
      creatorPlayerId = creatorPlayerId,
      playerIds = Set(creatorPlayerId),
      masterPlayerId = None
    )
