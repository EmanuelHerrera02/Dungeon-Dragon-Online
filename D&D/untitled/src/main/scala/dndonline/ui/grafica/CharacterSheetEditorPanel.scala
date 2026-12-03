package dndonline.ui.grafica

import dndonline.model.{AbilityScores, CharacterSheet}
import java.awt.GridLayout
import javax.swing.{JLabel, JPanel, JSpinner, JTextField, SpinnerNumberModel}
import scala.util.control.NonFatal

final class CharacterSheetEditorPanel(initialSheet: CharacterSheet) extends JPanel(new GridLayout(0, 2, 10, 8)):
  private val ancestry = textField(initialSheet.ancestry)
  private val characterClass = textField(initialSheet.characterClass)
  private val level = numberField(initialSheet.level, 1, 20)
  private val backgroundField = textField(initialSheet.background)
  private val appearance = textField(initialSheet.appearance)
  private val personality = textField(initialSheet.personality)
  private val strength = numberField(initialSheet.abilityScores.strength, 1, 30)
  private val dexterity = numberField(initialSheet.abilityScores.dexterity, 1, 30)
  private val constitution = numberField(initialSheet.abilityScores.constitution, 1, 30)
  private val intelligence = numberField(initialSheet.abilityScores.intelligence, 1, 30)
  private val wisdom = numberField(initialSheet.abilityScores.wisdom, 1, 30)
  private val charisma = numberField(initialSheet.abilityScores.charisma, 1, 30)
  private val currentHitPoints = numberField(initialSheet.currentHitPoints, 0, 9999)
  private val maximumHitPoints = numberField(initialSheet.maximumHitPoints, 1, 9999)
  private val armorClass = numberField(initialSheet.armorClass, 0, 100)
  private val speed = numberField(initialSheet.speed, 0, 1000)

  addField("Linaje", ancestry)
  addField("Clase", characterClass)
  addField("Nivel", level)
  addField("Trasfondo", backgroundField)
  addField("Apariencia", appearance)
  addField("Personalidad", personality)
  addField("Fuerza", strength)
  addField("Destreza", dexterity)
  addField("Constitución", constitution)
  addField("Inteligencia", intelligence)
  addField("Sabiduría", wisdom)
  addField("Carisma", charisma)
  addField("Puntos de golpe actuales", currentHitPoints)
  addField("Puntos de golpe máximos", maximumHitPoints)
  addField("Clase de armadura", armorClass)
  addField("Velocidad", speed)

  def updatedSheet: Either[String, CharacterSheet] =
    try
      Right(initialSheet.copy(
        ancestry = ancestry.getText.trim,
        characterClass = characterClass.getText.trim,
        level = numberValue(level),
        background = backgroundField.getText.trim,
        appearance = appearance.getText.trim,
        personality = personality.getText.trim,
        abilityScores = AbilityScores(
          numberValue(strength),
          numberValue(dexterity),
          numberValue(constitution),
          numberValue(intelligence),
          numberValue(wisdom),
          numberValue(charisma)
        ),
        currentHitPoints = numberValue(currentHitPoints),
        maximumHitPoints = numberValue(maximumHitPoints),
        armorClass = numberValue(armorClass),
        speed = numberValue(speed)
      ))
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("Revisa los valores de la hoja."))

  private def textField(value: String): JTextField = new JTextField(value, 18)

  private def numberField(value: Int, minimum: Int, maximum: Int): JSpinner =
    new JSpinner(new SpinnerNumberModel(value, minimum, maximum, 1))

  private def addField(labelText: String, component: java.awt.Component): Unit =
    add(new JLabel(labelText))
    add(component)

  private def numberValue(field: JSpinner): Int =
    field.getValue.asInstanceOf[Int]
