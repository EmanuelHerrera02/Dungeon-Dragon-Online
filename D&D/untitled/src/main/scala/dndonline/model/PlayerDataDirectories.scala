package dndonline.model

import java.nio.file.Path

final case class PlayerDataDirectories(playerRoot: Path):
  val profileFile: Path = playerRoot.resolve("profile.properties")
  val campaigns: Path = playerRoot.resolve("campaigns")
  val characters: Path = playerRoot.resolve("characters")
  val assets: Path = playerRoot.resolve("assets")

object PlayerDataDirectories:
  def default(userHome: Path = Path.of(System.getProperty("user.home"))): PlayerDataDirectories =
    PlayerDataDirectories(userHome.resolve(".dndonline").resolve("player"))
