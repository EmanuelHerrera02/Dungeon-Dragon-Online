package dndonline.ui.grafica

import dndonline.model.{DiceRoll, DieType}
import java.awt.{BorderLayout, Color, Font, Graphics, Graphics2D, GridLayout}
import java.awt.image.BufferedImage
import javax.swing.{DefaultListModel, JComboBox, JLabel, JList, JOptionPane, JPanel, JScrollPane, JSpinner, SwingConstants, SpinnerNumberModel}
import java.time.ZoneId
import java.time.format.DateTimeFormatter

final class DiceRollerPanel(
    background: BufferedImage,
    onRoll: (DieType, Int) => Either[String, DiceRoll],
    loadHistory: () => Seq[DiceRoll],
    onBack: () => Unit
) extends JPanel(new BorderLayout(0, 24)):
  setOpaque(false)

  private val title = new JLabel("Tirada de dados", SwingConstants.CENTER)
  title.setForeground(Color.WHITE)
  title.setFont(title.getFont.deriveFont(Font.BOLD, 34f))
  title.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 20, 0, 20))

  private val dieTypeSelector = new JComboBox[DieType](DieType.values)
  dieTypeSelector.setFont(dieTypeSelector.getFont.deriveFont(20f))
  private val quantitySelector = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1))
  quantitySelector.setFont(quantitySelector.getFont.deriveFont(20f))

  private val controls = new JPanel(new GridLayout(0, 2, 16, 16))
  controls.setOpaque(false)
  controls.add(createLabel("Tipo de dado"))
  controls.add(dieTypeSelector)
  controls.add(createLabel("Cantidad"))
  controls.add(quantitySelector)

  private val status = createLabel("Selecciona los dados para lanzar.")
  status.setHorizontalAlignment(SwingConstants.CENTER)
  private val historyTitle = createLabel("Historial de la sesión")
  historyTitle.setFont(historyTitle.getFont.deriveFont(Font.BOLD, 17f))
  private val historyModel = new DefaultListModel[String]()
  private val historyList = new JList[String](historyModel)
  historyList.setVisibleRowCount(6)
  historyList.setFont(historyList.getFont.deriveFont(16f))
  private val historyPanel = new JPanel(new BorderLayout(0, 6))
  historyPanel.setOpaque(false)
  historyPanel.add(historyTitle, BorderLayout.NORTH)
  historyPanel.add(new JScrollPane(historyList), BorderLayout.CENTER)
  refreshHistory()
  private val rollButton = ButtonStyler.create("Lanzar", true, 220, 56, 18f)
  rollButton.addActionListener(_ => rollDice())
  private val backButton = ButtonStyler.create("Volver a personajes", true, 230, 54, 17f)
  backButton.addActionListener(_ => onBack())

  private val center = new JPanel(new BorderLayout(0, 24))
  center.setOpaque(false)
  center.add(controls, BorderLayout.NORTH)
  center.add(status, BorderLayout.CENTER)
  center.add(historyPanel, BorderLayout.SOUTH)
  private val footer = new JPanel()
  footer.setOpaque(false)
  footer.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 26, 20))
  footer.add(rollButton)
  footer.add(backButton)

  add(title, BorderLayout.NORTH)
  add(center, BorderLayout.CENTER)
  add(footer, BorderLayout.SOUTH)

  private def rollDice(): Unit =
    val dieType = dieTypeSelector.getSelectedItem.asInstanceOf[DieType]
    val quantity = quantitySelector.getValue.asInstanceOf[Int]
    onRoll(dieType, quantity) match
      case Right(roll) =>
        val individualResults = roll.results.mkString(" + ")
        status.setText(s"<html><div style='text-align:center'>${roll.notation}<br/>$individualResults<br/><b>Total: ${roll.total}</b></div></html>")
        refreshHistory()
      case Left(message) => JOptionPane.showMessageDialog(this, message, "No se pudo lanzar", JOptionPane.ERROR_MESSAGE)

  private def refreshHistory(): Unit =
    historyModel.clear()
    loadHistory().foreach { roll =>
      val time = DateTimeFormatter.ofPattern("HH:mm:ss").format(roll.rolledAt.atZone(ZoneId.systemDefault()))
      historyModel.addElement(s"$time — ${roll.notation}: ${roll.results.mkString(" + ")} = ${roll.total}")
    }

  private def createLabel(text: String): JLabel =
    val label = new JLabel(text)
    label.setForeground(Color.WHITE)
    label.setFont(label.getFont.deriveFont(Font.PLAIN, 18f))
    label

  override protected def paintComponent(graphics: Graphics): Unit =
    super.paintComponent(graphics)
    val graphics2D = graphics.asInstanceOf[Graphics2D]
    BackgroundRenderer.fill(graphics2D, Assets.woodBackground(), getWidth, getHeight)
    BackgroundRenderer.drawCentered(graphics2D, background, getWidth, getHeight)
    graphics2D.setColor(new Color(0, 0, 0, 145))
    graphics2D.fillRect(0, 0, getWidth, getHeight)
