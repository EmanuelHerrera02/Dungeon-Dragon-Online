package dndonline.ui.grafica

import java.awt.CardLayout
import javax.swing.JPanel

final class ScreenManager:
  private val layout = new CardLayout()
  val root: JPanel = new JPanel(layout)

  def register(name: String, screen: ScreenView): Unit =
    root.add(screen.root, name)

  def show(name: String): Unit =
    layout.show(root, name)
