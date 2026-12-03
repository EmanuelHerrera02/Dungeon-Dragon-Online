package dndonline.ui.grafica

import dndonline.model.{Character, CharacterSheet}
import java.awt.{BorderLayout, Color, Font, Graphics, Graphics2D, GridLayout}
import java.awt.image.BufferedImage
import java.nio.file.Path
import javax.swing.{JFileChooser, JLabel, JPanel, JScrollPane, SwingConstants}
import javax.swing.filechooser.FileNameExtensionFilter

final class CharacterSheetPanel(
    background: BufferedImage,
    character: Character,
    initialSheet: CharacterSheet,
    onSaveSheet: CharacterSheet => Either[String, Unit],
    onOpenPdf: () => Either[String, Unit],
    onReloadPdf: () => Either[String, CharacterSheet],
    onExportSheet: Path => Either[String, Unit],
    onImportSheet: Path => Either[String, CharacterSheet],
    pdfAvailable: Boolean,
    onBack: () => Unit
) extends JPanel(new BorderLayout(0, 20)):
  setOpaque(false)
  private var currentSheet = initialSheet

  private val title = new JLabel(character.name, SwingConstants.CENTER)
  title.setForeground(Color.WHITE)
  title.setFont(title.getFont.deriveFont(Font.BOLD, 34f))
  title.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 20, 0, 20))

  private val details = new JPanel(new GridLayout(0, 2, 16, 12))
  details.setOpaque(false)
  renderDetails()

  private val editButton = ButtonStyler.create("Editar hoja", true, 200, 54, 17f)
  editButton.addActionListener(_ => editSheet())
  private val exportButton = ButtonStyler.create("Exportar", true, 170, 54, 17f)
  exportButton.setEnabled(pdfAvailable)
  exportButton.addActionListener(_ => exportSheet())
  private val importButton = ButtonStyler.create("Importar", true, 170, 54, 17f)
  importButton.setEnabled(pdfAvailable)
  importButton.addActionListener(_ => importSheet())
  private val openPdfButton = ButtonStyler.create("Abrir PDF", true, 170, 54, 17f)
  openPdfButton.setEnabled(pdfAvailable)
  openPdfButton.addActionListener(_ => openPdf())
  private val reloadPdfButton = ButtonStyler.create("Recargar PDF", true, 180, 54, 17f)
  reloadPdfButton.setEnabled(pdfAvailable)
  reloadPdfButton.addActionListener(_ => reloadPdf())
  private val backButton = ButtonStyler.create("Volver a personajes", true, 230, 54, 17f)
  backButton.addActionListener(_ => onBack())
  private val footer = new JPanel()
  footer.setOpaque(false)
  footer.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 24, 20))
  footer.add(openPdfButton)
  footer.add(reloadPdfButton)
  footer.add(importButton)
  footer.add(exportButton)
  footer.add(editButton)
  footer.add(backButton)

  add(title, BorderLayout.NORTH)
  add(new JScrollPane(details), BorderLayout.CENTER)
  add(footer, BorderLayout.SOUTH)

  private def renderDetails(): Unit =
    details.removeAll()
    addSection("Linaje", currentSheet.ancestry)
    addSection("Clase", currentSheet.characterClass)
    addSection("Nivel", currentSheet.level.toString)
    addSection("Trasfondo", currentSheet.background)
    addSection("Apariencia", if currentSheet.appearance.nonEmpty then currentSheet.appearance else "Imagen editable en el PDF")
    addSection("Personalidad", currentSheet.personality)
    addAbility("Fuerza", currentSheet.abilityScores.strength)
    addAbility("Destreza", currentSheet.abilityScores.dexterity)
    addAbility("Constitución", currentSheet.abilityScores.constitution)
    addAbility("Inteligencia", currentSheet.abilityScores.intelligence)
    addAbility("Sabiduría", currentSheet.abilityScores.wisdom)
    addAbility("Carisma", currentSheet.abilityScores.charisma)
    addSection("Puntos de golpe", s"${currentSheet.currentHitPoints} / ${currentSheet.maximumHitPoints}")
    addSection("Clase de armadura", currentSheet.armorClass.toString)
    addSection("Velocidad", s"${currentSheet.speed} pies")
    addSection("Bonificador por competencia", s"+${currentSheet.proficiencyBonus}")
    addSection("Iniciativa", signed(currentSheet.initiativeModifier))
    addSection("Percepción pasiva", currentSheet.passivePerception.toString)
    details.revalidate()
    details.repaint()

  private def editSheet(): Unit =
    val editor = new CharacterSheetEditorPanel(currentSheet)
    val result = javax.swing.JOptionPane.showConfirmDialog(
      this,
      new javax.swing.JScrollPane(editor),
      s"Editar hoja de ${character.name}",
      javax.swing.JOptionPane.OK_CANCEL_OPTION,
      javax.swing.JOptionPane.PLAIN_MESSAGE
    )
    if result == javax.swing.JOptionPane.OK_OPTION then
      editor.updatedSheet match
        case Left(message) => showError(message)
        case Right(updatedSheet) =>
          onSaveSheet(updatedSheet) match
            case Left(message) => showError(message)
            case Right(_) =>
              currentSheet = updatedSheet
              renderDetails()

  private def showError(message: String): Unit =
    javax.swing.JOptionPane.showMessageDialog(this, message, "No se pudo guardar la hoja", javax.swing.JOptionPane.ERROR_MESSAGE)

  private def exportSheet(): Unit =
    val chooser = sheetFileChooser()
    chooser.setDialogTitle("Exportar hoja PDF")
    chooser.setSelectedFile(new java.io.File(s"${character.name}.pdf"))
    if chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION then
      val selectedPath = chooser.getSelectedFile.toPath
      val target = if selectedPath.toString.toLowerCase.endsWith(".pdf") then selectedPath else Path.of(s"${selectedPath}.pdf")
      onExportSheet(target) match
        case Left(message) => showError(message)
        case Right(_) => javax.swing.JOptionPane.showMessageDialog(this, "Hoja exportada correctamente.")

  private def importSheet(): Unit =
    val chooser = sheetFileChooser()
    chooser.setDialogTitle("Importar hoja PDF")
    if chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION then
      onImportSheet(chooser.getSelectedFile.toPath) match
        case Left(message) => showError(message)
        case Right(importedSheet) =>
          onSaveSheet(importedSheet) match
            case Left(message) => showError(message)
            case Right(_) =>
              currentSheet = importedSheet
              renderDetails()
              javax.swing.JOptionPane.showMessageDialog(this, "Hoja importada correctamente.")

  private def openPdf(): Unit =
    onOpenPdf() match
      case Left(message) => showError(message)
      case Right(_) => ()

  private def reloadPdf(): Unit =
    onReloadPdf() match
      case Left(message) => showError(message)
      case Right(reloadedSheet) =>
        currentSheet = reloadedSheet
        renderDetails()

  private def sheetFileChooser(): JFileChooser =
    val chooser = new JFileChooser()
    chooser.setFileFilter(new FileNameExtensionFilter("Hoja de personaje PDF (*.pdf)", "pdf"))
    chooser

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
