package dndonline.ui.grafica

import java.awt.*
import java.awt.image.BufferedImage
import javax.swing.*

final class ScreenPanel(
    background: BufferedImage,
    title: String,
    subtitle: String,
    actions: Seq[ScreenAction]
) extends JPanel(new GridBagLayout):

  setOpaque(false)

  private val content = new JPanel(new GridBagLayout)
  content.setOpaque(false)

  private val titleLabel = new JLabel(title)
  titleLabel.setForeground(Color.WHITE)
  titleLabel.setFont(titleLabel.getFont.deriveFont(Font.BOLD, 44f))

  private val subtitleLabel = new JLabel(subtitle)
  subtitleLabel.setForeground(new Color(235, 235, 235))
  subtitleLabel.setFont(subtitleLabel.getFont.deriveFont(Font.PLAIN, 18f))

  private val textPanel = new JPanel()
  textPanel.setOpaque(false)
  textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS))
  textPanel.add(titleLabel)
  textPanel.add(Box.createVerticalStrut(8))
  textPanel.add(subtitleLabel)

  private val buttonPanel = new JPanel(new GridBagLayout)
  buttonPanel.setOpaque(false)

  private val buttonColumn = new JPanel()
  buttonColumn.setOpaque(false)
  buttonColumn.setLayout(new BoxLayout(buttonColumn, BoxLayout.Y_AXIS))
  actions.zipWithIndex.foreach { (action, index) =>
    if index > 0 then buttonColumn.add(Box.createVerticalStrut(12))
    val button = createButton(action.text)
    button.addActionListener(_ => action.handler())
    buttonColumn.add(button)
  }
  buttonPanel.add(buttonColumn)

  private val centerPanel = new JPanel(new BorderLayout(0, 28))
  centerPanel.setOpaque(false)
  centerPanel.add(textPanel, BorderLayout.NORTH)
  centerPanel.add(buttonPanel, BorderLayout.CENTER)

  private val constraints = new GridBagConstraints()
  constraints.gridx = 0
  constraints.gridy = 0
  constraints.weightx = 1.0
  constraints.weighty = 1.0
  constraints.anchor = GridBagConstraints.SOUTHWEST
  constraints.insets = new Insets(0, 72, 72, 72)

  content.add(centerPanel, constraints)
  add(content)

  override protected def paintComponent(g: Graphics): Unit =
    super.paintComponent(g)
    val g2 = g.asInstanceOf[Graphics2D]
    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
    drawBackground(g2)
    g2.setColor(new Color(0, 0, 0, 120))
    g2.fillRect(0, 0, getWidth, getHeight)

  private def drawBackground(g2: Graphics2D): Unit =
    val panelWidth = math.max(getWidth, 1)
    val panelHeight = math.max(getHeight, 1)
    val imageWidth = background.getWidth
    val imageHeight = background.getHeight
    val scale = math.min(
      panelWidth.toDouble / imageWidth.toDouble,
      panelHeight.toDouble / imageHeight.toDouble
    )
    val drawWidth = math.round(imageWidth * scale).toInt
    val drawHeight = math.round(imageHeight * scale).toInt
    val x = (panelWidth - drawWidth) / 2
    val y = (panelHeight - drawHeight) / 2
    g2.setColor(Color.BLACK)
    g2.fillRect(0, 0, panelWidth, panelHeight)
    g2.drawImage(background, x, y, drawWidth, drawHeight, null)

  private def createButton(text: String): JButton =
    val button = new JButton(text)
    button.setAlignmentX(Component.LEFT_ALIGNMENT)
    button.setFocusPainted(false)
    button.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22))
    button.setBackground(new Color(32, 32, 32, 220))
    button.setForeground(Color.WHITE)
    button.setFont(button.getFont.deriveFont(Font.BOLD, 16f))
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR))
    button.setMaximumSize(new Dimension(240, 48))
    button
