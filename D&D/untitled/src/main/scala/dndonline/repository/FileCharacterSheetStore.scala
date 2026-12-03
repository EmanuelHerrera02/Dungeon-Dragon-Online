package dndonline.repository

import dndonline.model.{Character, CharacterSheet, PlayerDataDirectories}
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
    Using.resource(Files.newOutputStream(
      sheetFile,
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING,
      StandardOpenOption.WRITE
    ))(CharacterSheetCodec.toProperties(sheet).store(_, "D&D Online character sheet"))

  private def read(sheetFile: Path): CharacterSheet =
    val properties = new Properties()
    Using.resource(Files.newInputStream(sheetFile))(properties.load)
    CharacterSheetCodec.fromProperties(properties)

  private def fileFor(character: Character): Path =
    fileFor(character.campaignId, character.id)

  private def fileFor(campaignId: String, characterId: String): Path =
    val campaignUuid = UUID.fromString(campaignId)
    val characterUuid = UUID.fromString(characterId)
    require(campaignUuid.toString == campaignId, "El identificador de campaña debe ser un UUID canónico")
    require(characterUuid.toString == characterId, "El identificador de personaje debe ser un UUID canónico")
    directories.campaigns.resolve(campaignUuid.toString).resolve("characters").resolve(s"$characterUuid.sheet.properties")
