package dndonline.repository

import dndonline.model.{AbilityScores, Character, CharacterSheet}

trait CharacterSheetStore:
  def load(character: Character): CharacterSheet
  def save(sheet: CharacterSheet): Unit

final class InMemoryCharacterSheetStore extends CharacterSheetStore:
  private var sheets = Map.empty[String, CharacterSheet]

  override def load(character: Character): CharacterSheet =
    sheets.getOrElse(character.id, CharacterSheet.empty(character))

  override def save(sheet: CharacterSheet): Unit =
    sheets = sheets.updated(sheet.characterId, sheet)
