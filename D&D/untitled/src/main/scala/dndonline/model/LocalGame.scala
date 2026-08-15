package dndonline.model

import java.time.Instant
import java.util.UUID

enum LocalGameState:
  case Initial

final case class LocalGame(
    id: String,
    createdAt: Instant,
    state: LocalGameState
):
  def isInitial: Boolean = state == LocalGameState.Initial

object LocalGame:
  def initial(now: Instant = Instant.now()): LocalGame =
    LocalGame(
      id = UUID.randomUUID().toString,
      createdAt = now,
      state = LocalGameState.Initial
    )
