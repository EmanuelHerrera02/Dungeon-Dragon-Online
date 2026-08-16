package dndonline.ui.grafica

import java.awt.Dimension
import javax.swing.{JFrame, WindowConstants}

final class GameApp(
    screens: ScreenManager,
    factory: ScreenFactory
):
  private val frame = new JFrame("D&D Online")
  private val controller: AppController = DefaultAppController(frame, screens)
  private val startScreen = factory.createStartScreen(() => controller.start())
  private val menuScreen = factory.createMenuScreen(
    () => controller.newGame(),
    () => controller.loadGame(),
    () => controller.exit()
  )
  private val gameScreen = factory.createGameScreen(
    () => controller.start(),
    () => controller.exit()
  )

  def show(): Unit =
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE)
    frame.setMinimumSize(new Dimension(1280, 720))
    frame.setSize(1280, 720)
    frame.setLocationRelativeTo(null)
    frame.setResizable(true)
    screens.register("start", startScreen)
    screens.register("menu", menuScreen)
    screens.register("game", gameScreen)
    frame.setContentPane(screens.root)
    screens.show("start")
    frame.setVisible(true)

object GameApp:
  def apply(): GameApp =
    new GameApp(new ScreenManager, ScreenFactory.default)
