package dndonline.repository

import dndonline.model.{Campaign, Character, Player, PlayerDataDirectories}
import java.nio.file.{Files, Path, StandardOpenOption}
import java.util.Properties
import java.util.UUID
import scala.jdk.CollectionConverters.*
import scala.util.Using

final class FileCharacterCatalog(directories: PlayerDataDirectories) extends CharacterCatalog:
  override def create(name: String, campaign: Campaign, owner: Player): Character =
    require(campaign.playerIds.contains(owner.id), "El jugador debe pertenecer a la campaña")
    val character = Character.create(name, campaign.id, owner.id)
    save(character)
    character

  override def list(campaign: Campaign, owner: Player): Seq[Character] =
    val characterDirectory = directoryFor(campaign)
    if !Files.isDirectory(characterDirectory) then Seq.empty
    else
      Using.resource(Files.list(characterDirectory)) { paths =>
        paths.iterator().asScala
          .filter(Files.isRegularFile(_))
          .flatMap(readCharacter)
          .filter(character => character.campaignId == campaign.id && character.ownerPlayerId == owner.id)
          .toVector
          .sortBy(_.name.toLowerCase)
      }

  private def save(character: Character): Unit =
    val characterDirectory = directoryFor(character.campaignId)
    Files.createDirectories(characterDirectory)
    val properties = new Properties()
    properties.setProperty("character.id", character.id)
    properties.setProperty("character.name", character.name)
    properties.setProperty("character.campaignId", character.campaignId)
    properties.setProperty("character.ownerPlayerId", character.ownerPlayerId)
    val characterFile = characterDirectory.resolve(s"${character.id}.properties")
    Using.resource(Files.newOutputStream(
      characterFile,
      StandardOpenOption.CREATE_NEW,
      StandardOpenOption.WRITE
    ))(properties.store(_, "D&D Online character"))

  private def readCharacter(file: Path): Option[Character] =
    val properties = new Properties()
    Using.resource(Files.newInputStream(file))(properties.load)
    val character = Character(
      id = properties.getProperty("character.id"),
      name = properties.getProperty("character.name"),
      campaignId = properties.getProperty("character.campaignId"),
      ownerPlayerId = properties.getProperty("character.ownerPlayerId")
    )
    Option.when(file.getFileName.toString == s"${character.id}.properties")(character)

  private def directoryFor(campaign: Campaign): Path =
    directoryFor(campaign.id)

  private def directoryFor(campaignId: String): Path =
    val campaignUuid = UUID.fromString(campaignId)
    require(campaignUuid.toString == campaignId, "El identificador de campaña debe ser un UUID canónico")
    directories.campaigns.resolve(campaignUuid.toString).resolve("characters")
