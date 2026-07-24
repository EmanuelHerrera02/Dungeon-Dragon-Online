package dndonline.ui.grafica

import javax.swing.{JFrame, JOptionPane, JPanel}

trait ScreenFactory:
  def createStartScreen(frame: JFrame, onEnter: () => Unit): ScreenView
  def createMenuScreen(frame: JFrame): ScreenView

object ScreenFactory:
  def default: ScreenFactory = DefaultScreenFactory

private object DefaultScreenFactory extends ScreenFactory:
  override def createStartScreen(frame: JFrame, onEnter: () => Unit): ScreenView =
    val panel = new ScreenPanel(
      background = Assets.load("Pantalla Principal.png"),
      title = "D&D Online",
      subtitle = "Aventura, exploración y combate",
      actions = Seq(
        ScreenAction("Entrar", () => onEnter()),
        ScreenAction("Salir", () => frame.dispose())
      )
    )
    ScreenView(panel)

  override def createMenuScreen(frame: JFrame): ScreenView =
    val panel = new ScreenPanel(
      background = Assets.load("Menu Principal.png"),
      title = "Menú principal",
      subtitle = "Selecciona una opción para continuar",
      actions = Seq(
        ScreenAction(
          "Nueva partida",
          () => JOptionPane.showMessageDialog(
            frame,
            "La lógica de partida se añadirá después de esta base de navegación.",
            "Nueva partida",
            JOptionPane.INFORMATION_MESSAGE
          )
        ),
        ScreenAction(
          "Cargar partida",
          () => JOptionPane.showMessageDialog(
            frame,
            "La carga de partidas se añadirá en una iteración posterior.",
            "Cargar partida",
            JOptionPane.INFORMATION_MESSAGE
          )
        ),
        ScreenAction("Salir", () => frame.dispose())
      )
    )
    ScreenView(panel)

final case class ScreenView(root: JPanel)
