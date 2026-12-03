package dndonline.repository

import dndonline.model.{AbilityScores, Character, CharacterSheet}
import java.nio.file.Path

trait CharacterSheetStore:
  def load(character: Character): CharacterSheet
  def save(sheet: CharacterSheet): Unit

trait CharacterSheetDocumentStore:
  def ensurePdf(character: Character, playerName: String): CharacterSheet
  def pdfPath(character: Character): Path
  def importPdf(character: Character, playerName: String, source: Path): CharacterSheet
  def exportPdf(character: Character, target: Path): Unit

final class InMemoryCharacterSheetStore extends CharacterSheetStore:
  private var sheets = Map.empty[String, CharacterSheet]

  override def load(character: Character): CharacterSheet =
    sheets.getOrElse(character.id, CharacterSheet.empty(character))

  override def save(sheet: CharacterSheet): Unit =
    sheets = sheets.updated(sheet.characterId, sheet)
