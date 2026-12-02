package dndonline.repository

import dndonline.model.{PlayerDataDirectories, PlayerProfile}
import java.nio.file.{Files, StandardOpenOption}
import java.util.Properties
import scala.util.Using

final class LocalPlayerProfileStore(directories: PlayerDataDirectories):
  def load(): Option[PlayerProfile] =
    if !Files.isRegularFile(directories.profileFile) then None
    else
      val properties = new Properties()
      Using.resource(Files.newInputStream(directories.profileFile)) { input =>
        properties.load(input)
      }
      Option(properties.getProperty("player.name"))
        .map(_.trim)
        .filter(_.nonEmpty)
        .map(PlayerProfile(_))

  def save(profile: PlayerProfile): Unit =
    directories.prepare()
    val properties = new Properties()
    properties.setProperty("player.name", profile.name.trim)
    Using.resource(Files.newOutputStream(
      directories.profileFile,
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING,
      StandardOpenOption.WRITE
    )) { output =>
      properties.store(output, "D&D Online player profile")
    }
