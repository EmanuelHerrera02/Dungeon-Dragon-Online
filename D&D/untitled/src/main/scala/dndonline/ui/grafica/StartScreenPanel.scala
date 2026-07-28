package dndonline.ui.grafica

import java.awt.*
import java.awt.event.{MouseAdapter, MouseEvent}
import java.awt.image.BufferedImage
import javax.swing.*

final class StartScreenPanel(
    background: BufferedImage,
    onEnter: () => Unit,
    screenLayout: ScreenLayout
) extends JPanel(new GridBagLayout):

  setOpaque(false)
  setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR))

  private val content = new JPanel(new GridBagLayout)
  content.setOpaque(false)

  private val promptLabel = new JLabel("click para entrar")
  promptLabel.setFont(promptLabel.getFont.deriveFont(Font.BOLD, 22f))
  promptLabel.setHorizontalAlignment(SwingConstants.CENTER)
  promptLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR))

  private val textPanel = new JPanel(new GridBagLayout)
  textPanel.setOpaque(false)
  textPanel.setAlignmentX(Component.CENTER_ALIGNMENT)
  textPanel.add(promptLabel)

  private val constraints = new GridBagConstraints()
  constraints.gridx = 0
  constraints.gridy = 0
  constraints.weightx = 1.0
  constraints.weighty = 1.0
  constraints.anchor = screenLayout.anchor
  constraints.insets = screenLayout.insets

  content.add(textPanel, constraints)
  add(content)

  private val blinkAnimationPeriodMs = 3200.0
  private val minAlpha = 70
  private val maxAlpha = 255
  private val opacityAnimation = new OpacityAnimation(minAlpha, maxAlpha, blinkAnimationPeriodMs)

  private def updatePromptOpacity(): Unit =
    val alpha = opacityAnimation.alphaAt(System.nanoTime())
    promptLabel.setForeground(new Color(255, 255, 255, alpha))

  updatePromptOpacity()

  private val blinkTimer = new Timer(40, _ =>
    updatePromptOpacity()
    promptLabel.repaint()
  )
  blinkTimer.setRepeats(true)

  override def addNotify(): Unit =
    super.addNotify()
    if !blinkTimer.isRunning then blinkTimer.start()

  override def removeNotify(): Unit =
    if blinkTimer.isRunning then blinkTimer.stop()
    super.removeNotify()

  private val clickHandler = new MouseAdapter:
    override def mouseClicked(e: MouseEvent): Unit =
      onEnter()

  addMouseListener(clickHandler)
  content.addMouseListener(clickHandler)
  textPanel.addMouseListener(clickHandler)
  promptLabel.addMouseListener(clickHandler)

  override protected def paintComponent(g: Graphics): Unit =
    super.paintComponent(g)
    val g2 = g.asInstanceOf[Graphics2D]
    BackgroundRenderer.fill(g2, Assets.woodBackground(), getWidth, getHeight)
    BackgroundRenderer.drawCentered(g2, background, getWidth, getHeight)
    g2.setColor(new Color(0, 0, 0, 110))
    g2.fillRect(0, 0, getWidth, getHeight)
