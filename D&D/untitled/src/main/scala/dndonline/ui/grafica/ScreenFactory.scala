package dndonline.ui.grafica

import javax.swing.JPanel

trait StartScreenFactory:
  def createStartScreen(onEnter: () => Unit): ScreenView

trait MenuScreenFactory:
  def createMenuScreen(onNewGame: () => Unit, onLoadGame: () => Unit, onExit: () => Unit): ScreenView

trait GameScreenFactory:
  def createGameScreen(onMainMenu: () => Unit, onExit: () => Unit): ScreenView

trait ScreenFactory extends StartScreenFactory, MenuScreenFactory, GameScreenFactory

object ScreenFactory:
  def default: ScreenFactory = DefaultScreenFactory

private object DefaultScreenFactory extends ScreenFactory:
  override def createStartScreen(onEnter: () => Unit): ScreenView =
    val panel = new StartScreenPanel(
      background = Assets.screenBackground(Assets.ScreenBackground.Start),
      onEnter = () => onEnter(),
      screenLayout = ScreenLayout.Start
    )
    ScreenView(panel)

  override def createMenuScreen(onNewGame: () => Unit, onLoadGame: () => Unit, onExit: () => Unit): ScreenView =
    val panel = new ScreenPanel(
      background = Assets.screenBackground(Assets.ScreenBackground.Menu),
      title = "Menú principal",
      subtitle = "Selecciona una opción para continuar",
      actions = Seq(
        ScreenAction("Nueva partida", () => onNewGame()),
        ScreenAction("Cargar partida", () => onLoadGame()),
        ScreenAction("Salir", () => onExit())
      ),
      screenLayout = ScreenLayout.Menu
    )
    ScreenView(panel)

  override def createGameScreen(onMainMenu: () => Unit, onExit: () => Unit): ScreenView =
    val panel = new GameScreenPanel(
      background = Assets.tableBackground(),
      onMainMenu = () => onMainMenu(),
      onExit = () => onExit()
    )
    ScreenView(panel)

final case class ScreenView(root: JPanel)
