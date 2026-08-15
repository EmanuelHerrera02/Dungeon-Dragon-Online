package dndonline.ui.grafica

import dndonline.model.LocalGame
import javax.swing.{JFrame, JOptionPane}

trait AppController:
  def start(): Unit
  def newGame(): Unit
  def loadGame(): Unit
  def exit(): Unit

final class DefaultAppController(frame: JFrame, screens: ScreenManager) extends AppController:
  private var currentGame: Option[LocalGame] = None

  override def start(): Unit =
    screens.show("menu")

  override def newGame(): Unit =
    currentGame = Some(LocalGame.initial())
    screens.show("game")

  override def loadGame(): Unit =
    JOptionPane.showMessageDialog(
      frame,
      "La carga de partidas se añadirá en una iteración posterior.",
      "Cargar partida",
      JOptionPane.INFORMATION_MESSAGE
    )

  override def exit(): Unit =
    frame.dispose()
