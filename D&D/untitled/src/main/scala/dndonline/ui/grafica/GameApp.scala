package dndonline.ui.grafica

import java.awt.Dimension
import javax.swing.{JFrame, WindowConstants}

final class GameApp:
  private val frame = new JFrame("D&D Online")
  private val screens = new ScreenRegistry(frame, ScreenFactory.default)

  def show(): Unit =
    screens.install()
    frame.setVisible(true)

final class ScreenRegistry(frame: JFrame, factory: ScreenFactory):
  private val startScreen = factory.createStartScreen(frame, showMenu)
  private val menuScreen = factory.createMenuScreen(frame)

  def install(): Unit =
    frame.setContentPane(startScreen.root)
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE)
    frame.setMinimumSize(new Dimension(1280, 720))
    frame.setSize(1280, 720)
    frame.setLocationRelativeTo(null)
    frame.setResizable(true)

  private def showMenu(): Unit =
    frame.setContentPane(menuScreen.root)
    frame.revalidate()
    frame.repaint()
