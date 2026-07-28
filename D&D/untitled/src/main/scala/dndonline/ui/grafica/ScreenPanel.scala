package dndonline.ui.grafica

import java.awt.*
import java.awt.image.BufferedImage
import javax.swing.*

final class ScreenPanel(
    background: BufferedImage,
    title: String,
    subtitle: String,
    actions: Seq[ScreenAction],
    screenLayout: ScreenLayout
) extends JPanel(new GridBagLayout):

  setOpaque(false)

  private val content = new JPanel(new GridBagLayout)
  content.setOpaque(false)

  private val titleLabel = new JLabel(title)
  titleLabel.setForeground(Color.WHITE)
  titleLabel.setFont(titleLabel.getFont.deriveFont(Font.BOLD, screenLayout.titleSize))
  titleLabel.setHorizontalAlignment(if screenLayout.centeredContent then SwingConstants.CENTER else SwingConstants.LEFT)

  private val subtitleLabel = new JLabel(subtitle)
  subtitleLabel.setForeground(new Color(235, 235, 235))
  subtitleLabel.setFont(subtitleLabel.getFont.deriveFont(Font.PLAIN, screenLayout.subtitleSize))
  subtitleLabel.setHorizontalAlignment(if screenLayout.centeredContent then SwingConstants.CENTER else SwingConstants.LEFT)

  private val textPanel = new JPanel()
  textPanel.setOpaque(false)
  textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS))
  textPanel.setAlignmentX(if screenLayout.centeredContent then Component.CENTER_ALIGNMENT else Component.LEFT_ALIGNMENT)
  textPanel.add(titleLabel)
  textPanel.add(Box.createVerticalStrut(8))
  textPanel.add(subtitleLabel)

  private val buttonPanel = new JPanel(new GridBagLayout)
  buttonPanel.setOpaque(false)

  private val buttonColumn = new JPanel()
  buttonColumn.setOpaque(false)
  buttonColumn.setLayout(new BoxLayout(buttonColumn, BoxLayout.Y_AXIS))
  buttonColumn.setAlignmentX(if screenLayout.centeredContent then Component.CENTER_ALIGNMENT else Component.LEFT_ALIGNMENT)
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
  constraints.anchor = screenLayout.anchor
  constraints.insets = screenLayout.insets

  content.add(centerPanel, constraints)
  add(content)

  override protected def paintComponent(g: Graphics): Unit =
    super.paintComponent(g)
    val g2 = g.asInstanceOf[Graphics2D]
    BackgroundRenderer.fill(g2, Assets.woodBackground(), getWidth, getHeight)
    BackgroundRenderer.drawCentered(g2, background, getWidth, getHeight)
    g2.setColor(new Color(0, 0, 0, 120))
    g2.fillRect(0, 0, getWidth, getHeight)

  private def createButton(text: String): JButton =
    ButtonStyler.create(text, screenLayout.centeredContent, screenLayout.buttonWidth)
