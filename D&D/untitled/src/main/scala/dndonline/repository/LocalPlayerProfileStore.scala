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
        .map { name =>
          val profileId = Option(properties.getProperty("player.id"))
            .map(_.trim)
            .filter(_.nonEmpty)
            .getOrElse(java.util.UUID.randomUUID().toString)
          val profile = PlayerProfile(name, profileId)
          if properties.getProperty("player.id") == null then save(profile)
          profile
        }

  def save(profile: PlayerProfile): Unit =
    directories.prepare()
    val properties = new Properties()
    properties.setProperty("player.name", profile.name.trim)
    properties.setProperty("player.id", profile.id)
    Using.resource(Files.newOutputStream(
      directories.profileFile,
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING,
      StandardOpenOption.WRITE
    )) { output =>
      properties.store(output, "D&D Online player profile")
    }
