package dndonline.repository

import dndonline.model.{AbilityScores, Character, CharacterSheet}
import java.util.Properties

object CharacterSheetCodec:
  private val formatVersion = "1"

  def toProperties(sheet: CharacterSheet): Properties =
    val properties = new Properties()
    properties.setProperty("formatVersion", formatVersion)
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
    properties

  def fromProperties(properties: Properties): CharacterSheet =
    CharacterSheet(
      characterId = properties.getProperty("characterId"),
      campaignId = properties.getProperty("campaignId"),
      ancestry = properties.getProperty("ancestry", ""),
      characterClass = properties.getProperty("characterClass", ""),
      level = properties.getProperty("level").toInt,
      background = properties.getProperty("background", ""),
      appearance = properties.getProperty("appearance", ""),
      personality = properties.getProperty("personality", ""),
      abilityScores = readAbilityScores(properties),
      currentHitPoints = properties.getProperty("currentHitPoints").toInt,
      maximumHitPoints = properties.getProperty("maximumHitPoints").toInt,
      armorClass = properties.getProperty("armorClass").toInt,
      speed = properties.getProperty("speed").toInt
    )

  def importFor(properties: Properties, character: Character): CharacterSheet =
    require(properties.getProperty("formatVersion") == formatVersion, "El formato de hoja no es compatible")
    val imported = fromProperties(properties)
    imported.copy(characterId = character.id, campaignId = character.campaignId)

  private def readAbilityScores(properties: Properties): AbilityScores =
    AbilityScores(
      properties.getProperty("strength").toInt,
      properties.getProperty("dexterity").toInt,
      properties.getProperty("constitution").toInt,
      properties.getProperty("intelligence").toInt,
      properties.getProperty("wisdom").toInt,
      properties.getProperty("charisma").toInt
    )
