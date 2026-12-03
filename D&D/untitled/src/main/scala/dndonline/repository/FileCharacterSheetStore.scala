package dndonline.repository

import dndonline.model.{AbilityScores, Character, CharacterSheet, PlayerDataDirectories}
import java.nio.file.{Files, Path}
import java.util.Properties
import java.util.UUID
import scala.util.{Try, Using}

final class FileCharacterSheetStore(
    directories: PlayerDataDirectories,
    template: Path = Path.of("Hoja de Personaje Editable.pdf")
) extends CharacterSheetStore with CharacterSheetDocumentStore:
  override def ensurePdf(character: Character, playerName: String): CharacterSheet =
    val pdfFile = pdfPath(character)
    if !Files.isRegularFile(pdfFile) then
      val legacySheet = readLegacySheet(character).getOrElse(CharacterSheet.empty(character))
      CharacterSheetTransfer.createFromTemplate(
        template,
        pdfFile,
        characterFields(character, playerName) ++ sheetFields(legacySheet)
      )
    load(character)

  override def load(character: Character): CharacterSheet =
    if !Files.isRegularFile(pdfPath(character)) then ensurePdf(character, "")
    readSheet(character, CharacterSheetTransfer.readFields(pdfPath(character)))

  override def save(sheet: CharacterSheet): Unit =
    val pdfFile = pdfPath(sheet.campaignId, sheet.characterId)
    if !Files.isRegularFile(pdfFile) then
      throw new IllegalStateException("No existe la copia PDF de esta hoja de personaje")
    CharacterSheetTransfer.updateFields(pdfFile, sheetFields(sheet))

  override def pdfPath(character: Character): Path =
    pdfPath(character.campaignId, character.id)

  override def importPdf(character: Character, playerName: String, source: Path): CharacterSheet =
    CharacterSheetTransfer.importPdf(source, pdfPath(character), characterFields(character, playerName))
    load(character)

  override def exportPdf(character: Character, target: Path): Unit =
    val source = pdfPath(character)
    if !Files.isRegularFile(source) then ensurePdf(character, "")
    CharacterSheetTransfer.exportPdf(source, target)

  private def readSheet(character: Character, fields: Map[String, String]): CharacterSheet =
    val classLevel = fieldValue(fields, "ClassLevel").trim
    val parsedClassLevel = classLevel.toIntOption.map(level => ("", level)).orElse(classLevel.lastIndexWhere(_.isWhitespace) match
      case index if index >= 0 =>
        val possibleLevel = classLevel.substring(index + 1).toIntOption
        possibleLevel.map(level => (classLevel.substring(0, index).trim, level))
      case _ => None
    )
    val (characterClass, level) = parsedClassLevel.getOrElse((classLevel, 1))
    val maximumHitPoints = numberField(fields, "HPMax", 1).max(1)
    val currentHitPoints = numberField(fields, "HPCurrent", 1).max(0).min(maximumHitPoints)
    CharacterSheet(
      characterId = character.id,
      campaignId = character.campaignId,
      ancestry = fieldValue(fields, "Race"),
      characterClass = characterClass,
      level = level.max(1).min(20),
      background = fieldValue(fields, "Background"),
      appearance = "",
      personality = fieldValue(fields, "PersonalityTraits"),
      abilityScores = AbilityScores(
        abilityScore(fields, "STRscore"),
        abilityScore(fields, "DEXscore"),
        abilityScore(fields, "CONscore"),
        abilityScore(fields, "INTscore"),
        abilityScore(fields, "WISscore"),
        abilityScore(fields, "CHAscore")
      ),
      currentHitPoints = currentHitPoints,
      maximumHitPoints = maximumHitPoints,
      armorClass = numberField(fields, "AC", 10).max(0),
      speed = numberField(fields, "Speed", 30).max(0)
    )

  private def sheetFields(sheet: CharacterSheet): Map[String, String] =
    Map(
      "ClassLevel" -> classLevel(sheet),
      "Background" -> sheet.background,
      "Race" -> sheet.ancestry,
      "AC" -> sheet.armorClass.toString,
      "Initiative" -> signed(sheet.initiativeModifier),
      "Speed" -> sheet.speed.toString,
      "ProfBonus" -> signed(sheet.proficiencyBonus),
      "HPMax" -> sheet.maximumHitPoints.toString,
      "HPCurrent" -> sheet.currentHitPoints.toString,
      "PersonalityTraits" -> sheet.personality,
      "STRscore" -> sheet.abilityScores.strength.toString,
      "DEXscore" -> sheet.abilityScores.dexterity.toString,
      "CONscore" -> sheet.abilityScores.constitution.toString,
      "INTscore" -> sheet.abilityScores.intelligence.toString,
      "WISscore" -> sheet.abilityScores.wisdom.toString,
      "CHAscore" -> sheet.abilityScores.charisma.toString,
      "STRbonus" -> signed(AbilityScores.modifier(sheet.abilityScores.strength)),
      "DEXbonus" -> signed(AbilityScores.modifier(sheet.abilityScores.dexterity)),
      "CONbonus" -> signed(AbilityScores.modifier(sheet.abilityScores.constitution)),
      "INTbonus" -> signed(AbilityScores.modifier(sheet.abilityScores.intelligence)),
      "WISbonus" -> signed(AbilityScores.modifier(sheet.abilityScores.wisdom)),
      "CHAbonus" -> signed(AbilityScores.modifier(sheet.abilityScores.charisma)),
      "PWP" -> sheet.passivePerception.toString
    )

  private def characterFields(character: Character, playerName: String): Map[String, String] =
    Map(
      "CharacterName" -> character.name,
      "CharacterName 2" -> character.name,
      "PlayerName" -> playerName
    )

  private def classLevel(sheet: CharacterSheet): String =
    val trimmedClass = sheet.characterClass.trim
    if trimmedClass.isEmpty then sheet.level.toString else s"$trimmedClass ${sheet.level}"

  private def fieldValue(fields: Map[String, String], name: String): String =
    fields.get(name).orElse(fields.collectFirst { case (key, value) if key.trim == name => value }).getOrElse("")

  private def numberField(fields: Map[String, String], name: String, default: Int): Int =
    fieldValue(fields, name).trim.toIntOption.getOrElse(default)

  private def abilityScore(fields: Map[String, String], name: String): Int =
    numberField(fields, name, 10).max(1).min(30)

  private def signed(value: Int): String =
    if value >= 0 then s"+$value" else value.toString

  private def readLegacySheet(character: Character): Option[CharacterSheet] =
    val legacyFile = legacyPropertiesFile(character)
    if !Files.isRegularFile(legacyFile) then None
    else
      val properties = new Properties()
      Using.resource(Files.newInputStream(legacyFile))(properties.load)
      Try(CharacterSheetCodec.fromProperties(properties)).toOption

  private def legacyPropertiesFile(character: Character): Path =
    pdfPath(character).resolveSibling(s"${character.id}.sheet.properties")

  private def pdfPath(campaignId: String, characterId: String): Path =
    val campaignUuid = UUID.fromString(campaignId)
    val characterUuid = UUID.fromString(characterId)
    require(campaignUuid.toString == campaignId, "El identificador de campaña debe ser un UUID canónico")
    require(characterUuid.toString == characterId, "El identificador de personaje debe ser un UUID canónico")
    directories.campaigns.resolve(campaignUuid.toString).resolve("characters").resolve(s"$characterUuid.pdf")
