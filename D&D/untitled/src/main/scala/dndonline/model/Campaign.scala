package dndonline.model

import java.time.Instant
import java.util.UUID

final case class Campaign(
    id: String,
    name: String,
    createdAt: Instant
):
  require(id.trim.nonEmpty, "El identificador de la campaña no puede estar vacío")
  require(name.trim.nonEmpty, "El nombre de la campaña no puede estar vacío")

object Campaign:
  def draft(name: String, now: Instant = Instant.now()): Campaign =
    Campaign(UUID.randomUUID().toString, name.trim, now)
