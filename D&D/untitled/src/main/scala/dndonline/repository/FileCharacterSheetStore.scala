package dndonline.repository

import dndonline.model.{AbilityScores, Character, CharacterSheet, PlayerDataDirectories}
import java.nio.file.{Files, Path, StandardOpenOption}
import java.util.Properties
import java.util.UUID
import scala.util.Using

final class FileCharacterSheetStore(directories: PlayerDataDirectories) extends CharacterSheetStore:
  override def load(character: Character): CharacterSheet =
    val sheetFile = fileFor(character)
    if Files.isRegularFile(sheetFile) then
      val sheet = read(sheetFile)
      require(
        sheet.characterId == character.id && sheet.campaignId == character.campaignId,
        "La hoja debe corresponder al personaje y a su campaña"
      )
      sheet
    else
      val sheet = CharacterSheet.empty(character)
      save(sheet)
      sheet

  override def save(sheet: CharacterSheet): Unit =
    val sheetFile = fileFor(sheet.campaignId, sheet.characterId)
    Files.createDirectories(sheetFile.getParent)
    val properties = new Properties()
    properties.setProperty("characterId", sheet.characterId)
    properties.setProperty("campaignId", sheet.campaignId)
    properties.setProperty("ancestry", sheet.ancestry)
    properties.setProperty("characterClass", sheet.characterClass)
    properties.setProperty("level", sheet.level.toString)
    properties.setProperty("background", sheet.background)
    properties.setProperty("appearance", sheet.appearance)
    properties.setProperty("personality", sheet.personality)
    properties.setProperty("strength", sheet.abilityScores.strength.toString)
    properties.setProperty("dexterity", sheet.abilityScores.dexterity.toString)
    properties.setProperty("constitution", sheet.abilityScores.constitution.toString)
    properties.setProperty("intelligence", sheet.abilityScores.intelligence.toString)
    properties.setProperty("wisdom", sheet.abilityScores.wisdom.toString)
    properties.setProperty("charisma", sheet.abilityScores.charisma.toString)
    properties.setProperty("currentHitPoints", sheet.currentHitPoints.toString)
    properties.setProperty("maximumHitPoints", sheet.maximumHitPoints.toString)
    properties.setProperty("armorClass", sheet.armorClass.toString)
    properties.setProperty("speed", sheet.speed.toString)
    Using.resource(Files.newOutputStream(
      sheetFile,
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING,
      StandardOpenOption.WRITE
    ))(properties.store(_, "D&D Online character sheet"))

  private def read(sheetFile: Path): CharacterSheet =
    val properties = new Properties()
    Using.resource(Files.newInputStream(sheetFile))(properties.load)
    CharacterSheet(
      characterId = properties.getProperty("characterId"),
      campaignId = properties.getProperty("campaignId"),
      ancestry = properties.getProperty("ancestry", ""),
      characterClass = properties.getProperty("characterClass", ""),
      level = properties.getProperty("level").toInt,
      background = properties.getProperty("background", ""),
      appearance = properties.getProperty("appearance", ""),
      personality = properties.getProperty("personality", ""),
      abilityScores = AbilityScores(
        properties.getProperty("strength").toInt,
        properties.getProperty("dexterity").toInt,
        properties.getProperty("constitution").toInt,
        properties.getProperty("intelligence").toInt,
        properties.getProperty("wisdom").toInt,
        properties.getProperty("charisma").toInt
      ),
      currentHitPoints = properties.getProperty("currentHitPoints").toInt,
      maximumHitPoints = properties.getProperty("maximumHitPoints").toInt,
      armorClass = properties.getProperty("armorClass").toInt,
      speed = properties.getProperty("speed").toInt
    )

  private def fileFor(character: Character): Path =
    fileFor(character.campaignId, character.id)

  private def fileFor(campaignId: String, characterId: String): Path =
    val campaignUuid = UUID.fromString(campaignId)
    val characterUuid = UUID.fromString(characterId)
    require(campaignUuid.toString == campaignId, "El identificador de campaña debe ser un UUID canónico")
    require(characterUuid.toString == characterId, "El identificador de personaje debe ser un UUID canónico")
    directories.campaigns.resolve(campaignUuid.toString).resolve("characters").resolve(s"$characterUuid.sheet.properties")
