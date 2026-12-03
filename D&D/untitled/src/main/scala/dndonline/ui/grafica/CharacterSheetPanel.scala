package dndonline.ui.grafica

import dndonline.model.{Character, CharacterSheet}
import java.awt.{BorderLayout, Color, Font, Graphics, Graphics2D, GridLayout}
import java.awt.image.BufferedImage
import javax.swing.{JLabel, JPanel, JScrollPane, SwingConstants}

final class CharacterSheetPanel(
    background: BufferedImage,
    character: Character,
    sheet: CharacterSheet,
    onBack: () => Unit
) extends JPanel(new BorderLayout(0, 20)):
  setOpaque(false)

  private val title = new JLabel(character.name, SwingConstants.CENTER)
  title.setForeground(Color.WHITE)
  title.setFont(title.getFont.deriveFont(Font.BOLD, 34f))
  title.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 20, 0, 20))

  private val details = new JPanel(new GridLayout(0, 2, 16, 12))
  details.setOpaque(false)
  addSection("Linaje", sheet.ancestry)
  addSection("Clase", sheet.characterClass)
  addSection("Nivel", sheet.level.toString)
  addSection("Trasfondo", sheet.background)
  addSection("Apariencia", sheet.appearance)
  addSection("Personalidad", sheet.personality)
  addAbility("Fuerza", sheet.abilityScores.strength)
  addAbility("Destreza", sheet.abilityScores.dexterity)
  addAbility("Constitución", sheet.abilityScores.constitution)
  addAbility("Inteligencia", sheet.abilityScores.intelligence)
  addAbility("Sabiduría", sheet.abilityScores.wisdom)
  addAbility("Carisma", sheet.abilityScores.charisma)
  addSection("Puntos de golpe", s"${sheet.currentHitPoints} / ${sheet.maximumHitPoints}")
  addSection("Clase de armadura", sheet.armorClass.toString)
  addSection("Velocidad", s"${sheet.speed} pies")
  addSection("Bonificador por competencia", s"+${sheet.proficiencyBonus}")
  addSection("Iniciativa", signed(sheet.initiativeModifier))
  addSection("Percepción pasiva", sheet.passivePerception.toString)

  private val backButton = ButtonStyler.create("Volver a personajes", true, 230, 54, 17f)
  backButton.addActionListener(_ => onBack())
  private val footer = new JPanel()
  footer.setOpaque(false)
  footer.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 24, 20))
  footer.add(backButton)

  add(title, BorderLayout.NORTH)
  add(new JScrollPane(details), BorderLayout.CENTER)
  add(footer, BorderLayout.SOUTH)

  private def addSection(label: String, value: String): Unit =
    val heading = new JLabel(label)
    heading.setForeground(Color.WHITE)
    heading.setFont(heading.getFont.deriveFont(Font.BOLD, 17f))
    val content = new JLabel(if value.trim.isEmpty then "Sin completar" else value)
    content.setForeground(new Color(245, 238, 220))
    content.setFont(content.getFont.deriveFont(Font.PLAIN, 17f))
    details.add(heading)
    details.add(content)

  private def addAbility(label: String, score: Int): Unit =
    addSection(label, s"$score (${signed(dndonline.model.AbilityScores.modifier(score))})")

  private def signed(value: Int): String =
    if value >= 0 then s"+$value" else value.toString

  override protected def paintComponent(graphics: Graphics): Unit =
    super.paintComponent(graphics)
    val graphics2D = graphics.asInstanceOf[Graphics2D]
    BackgroundRenderer.fill(graphics2D, Assets.woodBackground(), getWidth, getHeight)
    BackgroundRenderer.drawCentered(graphics2D, background, getWidth, getHeight)
    graphics2D.setColor(new Color(0, 0, 0, 145))
    graphics2D.fillRect(0, 0, getWidth, getHeight)
