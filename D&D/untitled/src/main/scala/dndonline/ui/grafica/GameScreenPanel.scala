package dndonline.ui.grafica

import java.awt.*
import java.awt.image.BufferedImage
import javax.swing.*

final class GameScreenPanel(
    background: BufferedImage,
    onMainMenu: () => Unit,
    onExit: () => Unit
) extends JPanel(new GridBagLayout):

  setOpaque(false)

  private var menuOpen = false

  private val toggleButton = ButtonStyler.create("menu", centered = false, width = 140, height = 56, fontSize = 18f)
  toggleButton.addActionListener(_ => setMenuOpen(!menuOpen))

  private val menuPanel = new JPanel(new GridBagLayout)
  menuPanel.setOpaque(false)
  menuPanel.setVisible(false)

  private val titleLabel = new JLabel("Menú principal")
  titleLabel.setForeground(Color.WHITE)
  titleLabel.setFont(titleLabel.getFont.deriveFont(Font.BOLD, 42f))
  titleLabel.setHorizontalAlignment(SwingConstants.CENTER)

  private val subtitleLabel = new JLabel("Selecciona una opción para continuar")
  subtitleLabel.setForeground(new Color(235, 235, 235))
  subtitleLabel.setFont(subtitleLabel.getFont.deriveFont(Font.PLAIN, 18f))
  subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER)

  private val textPanel = new JPanel()
  textPanel.setOpaque(false)
  textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS))
  textPanel.setAlignmentX(Component.CENTER_ALIGNMENT)
  textPanel.add(titleLabel)
  textPanel.add(Box.createVerticalStrut(8))
  textPanel.add(subtitleLabel)

  private val mainMenuButton = ButtonStyler.create("Menu principal", centered = true, width = 340, height = 60, fontSize = 18f)
  mainMenuButton.addActionListener(_ => onMainMenu())

  private val exitButton = ButtonStyler.create("Salir", centered = true, width = 340, height = 60, fontSize = 18f)
  exitButton.addActionListener(_ => onExit())

  private val buttonsPanel = new JPanel()
  buttonsPanel.setOpaque(false)
  buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS))
  buttonsPanel.setAlignmentX(Component.CENTER_ALIGNMENT)
  buttonsPanel.add(mainMenuButton)
  buttonsPanel.add(Box.createVerticalStrut(16))
  buttonsPanel.add(exitButton)

  private val menuCard = new JPanel(new BorderLayout(0, 30))
  menuCard.setOpaque(false)
  menuCard.add(textPanel, BorderLayout.NORTH)
  menuCard.add(buttonsPanel, BorderLayout.CENTER)

  private val menuConstraints = new GridBagConstraints()
  menuConstraints.gridx = 0
  menuConstraints.gridy = 0
  menuConstraints.weightx = 1.0
  menuConstraints.weighty = 1.0
  menuConstraints.anchor = GridBagConstraints.CENTER
  menuPanel.add(menuCard, menuConstraints)

  private val toggleConstraints = new GridBagConstraints()
  toggleConstraints.gridx = 0
  toggleConstraints.gridy = 1
  toggleConstraints.weightx = 1.0
  toggleConstraints.weighty = 0.0
  toggleConstraints.anchor = GridBagConstraints.SOUTHWEST
  toggleConstraints.insets = new Insets(0, 16, 16, 16)
  add(menuPanel, menuConstraints)
  add(toggleButton, toggleConstraints)

  private def setMenuOpen(open: Boolean): Unit =
    menuOpen = open
    menuPanel.setVisible(open)
    toggleButton.setText(if open then "volver" else "menu")
    revalidate()
    repaint()

  override protected def paintComponent(g: Graphics): Unit =
    super.paintComponent(g)
    val g2 = g.asInstanceOf[Graphics2D]
    BackgroundRenderer.fill(g2, Assets.woodBackground(), getWidth, getHeight)
    BackgroundRenderer.drawCentered(g2, background, getWidth, getHeight)
    if menuOpen then
      g2.setColor(new Color(0, 0, 0, 155))
      g2.fillRect(0, 0, getWidth, getHeight)
