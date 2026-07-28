package dndonline.ui.grafica

import java.awt.{Color, Graphics2D, RenderingHints}
import java.awt.image.BufferedImage

object BackgroundRenderer:
  def fill(g2: Graphics2D, background: BufferedImage, panelWidth: Int, panelHeight: Int): Unit =
    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)

    val safePanelWidth = math.max(panelWidth, 1)
    val safePanelHeight = math.max(panelHeight, 1)

    g2.setColor(Color.BLACK)
    g2.fillRect(0, 0, safePanelWidth, safePanelHeight)
    g2.drawImage(background, 0, 0, safePanelWidth, safePanelHeight, null)

  def drawCentered(g2: Graphics2D, background: BufferedImage, panelWidth: Int, panelHeight: Int): Unit =
    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)

    val safePanelWidth = math.max(panelWidth, 1)
    val safePanelHeight = math.max(panelHeight, 1)
    val imageWidth = background.getWidth
    val imageHeight = background.getHeight
    val scale = math.min(
      safePanelWidth.toDouble / imageWidth.toDouble,
      safePanelHeight.toDouble / imageHeight.toDouble
    )
    val drawWidth = math.round(imageWidth * scale).toInt
    val drawHeight = math.round(imageHeight * scale).toInt
    val x = (safePanelWidth - drawWidth) / 2
    val y = (safePanelHeight - drawHeight) / 2

    g2.drawImage(background, x, y, drawWidth, drawHeight, null)
