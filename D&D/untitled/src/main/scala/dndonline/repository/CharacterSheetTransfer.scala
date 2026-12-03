package dndonline.repository

import dndonline.model.{Character, CharacterSheet}
import java.nio.file.{Files, Path, StandardOpenOption}
import java.util.Properties
import scala.util.Using

object CharacterSheetTransfer:
  def exportTo(sheet: CharacterSheet, target: Path): Unit =
    Option(target.getParent).foreach(parent => Files.createDirectories(parent))
    Using.resource(Files.newOutputStream(
      target,
      StandardOpenOption.CREATE,
      StandardOpenOption.TRUNCATE_EXISTING,
      StandardOpenOption.WRITE
    )) { output =>
      CharacterSheetCodec.toProperties(sheet).store(output, "D&D Online character sheet export")
    }

  def importFor(character: Character, source: Path): CharacterSheet =
    val properties = new Properties()
    Using.resource(Files.newInputStream(source)) { input =>
      properties.load(input)
    }
    CharacterSheetCodec.importFor(properties, character)
