package dndonline.ui.grafica

import dndonline.model.{Campaign, Character, Player}
import java.awt.{BorderLayout, Color, Font, Graphics, Graphics2D}
import java.awt.image.BufferedImage
import javax.swing.{DefaultListModel, JLabel, JList, JOptionPane, JPanel, JScrollPane, SwingConstants}
import scala.collection.mutable.ArrayBuffer

final class CharacterListPanel(
    background: BufferedImage,
    campaign: Campaign,
    player: Player,
    characters: Seq[Character],
    onCreateCharacter: String => Either[String, Character],
    onSelectCharacter: Character => Unit,
    onOpenDiceRoller: () => Unit,
    onBack: () => Unit
) extends JPanel(new BorderLayout(0, 24)):
  setOpaque(false)

  private val title = new JLabel(s"Personajes — ${campaign.name}", SwingConstants.CENTER)
  title.setForeground(Color.WHITE)
  title.setFont(title.getFont.deriveFont(Font.BOLD, 32f))
  title.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 20, 0, 20))

  private val visibleCharacters = ArrayBuffer.from(characters)
  private val characterModel = new DefaultListModel[String]()
  visibleCharacters.foreach(character => characterModel.addElement(character.name))
  private val characterList = new JList[String](characterModel)
  characterList.setFont(characterList.getFont.deriveFont(20f))
  characterList.setVisibleRowCount(8)
  characterList.setFixedCellHeight(48)
  private val selectButton = ButtonStyler.create("Ver hoja", true, 200, 54, 17f)
  selectButton.setEnabled(false)
  selectButton.addActionListener(_ => selectCurrentCharacter())
  characterList.addListSelectionListener(_ => selectButton.setEnabled(characterList.getSelectedIndex >= 0))
  characterList.addMouseListener(new java.awt.event.MouseAdapter:
    override def mouseClicked(event: java.awt.event.MouseEvent): Unit =
      if event.getClickCount == 2 then selectCurrentCharacter()
  )

  private val emptyMessage = new JLabel("Todavía no hay personajes en esta campaña.", SwingConstants.CENTER)
  emptyMessage.setForeground(Color.WHITE)
  emptyMessage.setFont(emptyMessage.getFont.deriveFont(Font.PLAIN, 20f))
  private val contents = new JPanel(new BorderLayout())
  contents.setOpaque(false)
  private val scrollPane = new JScrollPane(characterList)
  scrollPane.setBorder(javax.swing.BorderFactory.createEmptyBorder())
  updateContents()

  private val createButton = ButtonStyler.create("Crear personaje", true, 230, 54, 17f)
  createButton.addActionListener(_ => promptForCharacterName())
  private val backButton = ButtonStyler.create("Volver a campañas", true, 230, 54, 17f)
  backButton.addActionListener(_ => onBack())
  private val diceButton = ButtonStyler.create("Tirar dados", true, 200, 54, 17f)
  diceButton.addActionListener(_ => onOpenDiceRoller())
  private val footer = new JPanel()
  footer.setOpaque(false)
  footer.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 26, 20))
  footer.add(createButton)
  footer.add(selectButton)
  footer.add(diceButton)
  footer.add(backButton)

  add(title, BorderLayout.NORTH)
  add(contents, BorderLayout.CENTER)
  add(footer, BorderLayout.SOUTH)

  private def promptForCharacterName(): Unit =
    Option(JOptionPane.showInputDialog(this, s"Nombre del personaje de ${player.name}:", "Crear personaje", JOptionPane.PLAIN_MESSAGE))
      .map(_.trim)
      .filter(_.nonEmpty)
      .foreach { name =>
        onCreateCharacter(name) match
          case Right(character) =>
            visibleCharacters += character
            characterModel.addElement(character.name)
            updateContents()
          case Left(message) =>
            JOptionPane.showMessageDialog(this, message, "No se pudo crear el personaje", JOptionPane.ERROR_MESSAGE)
      }

  private def updateContents(): Unit =
    contents.removeAll()
    if visibleCharacters.isEmpty then contents.add(emptyMessage, BorderLayout.CENTER)
    else contents.add(scrollPane, BorderLayout.CENTER)
    contents.revalidate()
    contents.repaint()

  private def selectCurrentCharacter(): Unit =
    val index = characterList.getSelectedIndex
    if index >= 0 && index < visibleCharacters.size then
      onSelectCharacter(visibleCharacters(index))

  override protected def paintComponent(graphics: Graphics): Unit =
    super.paintComponent(graphics)
    val graphics2D = graphics.asInstanceOf[Graphics2D]
    BackgroundRenderer.fill(graphics2D, Assets.woodBackground(), getWidth, getHeight)
    BackgroundRenderer.drawCentered(graphics2D, background, getWidth, getHeight)
    graphics2D.setColor(new Color(0, 0, 0, 145))
    graphics2D.fillRect(0, 0, getWidth, getHeight)
