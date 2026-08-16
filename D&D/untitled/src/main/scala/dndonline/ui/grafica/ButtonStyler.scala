package dndonline.ui.grafica

import java.awt.{Color, Component, Cursor, Dimension, Font}
import javax.swing.{BorderFactory, JButton}

object ButtonStyler:
  def create(
      text: String,
      centered: Boolean,
      width: Int,
      height: Int = 48,
      fontSize: Float = 16f
  ): JButton =
    val button = new JButton(text)
    button.setAlignmentX(if centered then Component.CENTER_ALIGNMENT else Component.LEFT_ALIGNMENT)
    button.setFocusPainted(false)
    button.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22))
    button.setBackground(new Color(32, 32, 32, 220))
    button.setForeground(Color.WHITE)
    button.setFont(button.getFont.deriveFont(Font.BOLD, fontSize))
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR))
    val size = new Dimension(width, height)
    button.setPreferredSize(size)
    button.setMaximumSize(size)
    button.setMinimumSize(size)
    button
