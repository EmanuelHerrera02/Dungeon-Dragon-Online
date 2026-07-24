package dndonline.ui.grafica

import java.awt.{Color, Component, Cursor, Dimension, Font}
import javax.swing.{BorderFactory, JButton}

object ButtonStyler:
  def create(text: String, centered: Boolean, width: Int): JButton =
    val button = new JButton(text)
    button.setAlignmentX(if centered then Component.CENTER_ALIGNMENT else Component.LEFT_ALIGNMENT)
    button.setFocusPainted(false)
    button.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22))
    button.setBackground(new Color(32, 32, 32, 220))
    button.setForeground(Color.WHITE)
    button.setFont(button.getFont.deriveFont(Font.BOLD, 16f))
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR))
    button.setMaximumSize(new Dimension(width, 48))
    button
