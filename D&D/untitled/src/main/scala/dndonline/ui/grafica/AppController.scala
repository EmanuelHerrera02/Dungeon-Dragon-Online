package dndonline.ui.grafica

import javax.swing.{JFrame, JOptionPane}
import dndonline.model.Campaign

trait AppController:
  def start(): Unit
  def newGame(): Unit
  def selectCampaign(campaign: Campaign): Unit
  def loadGame(): Unit
  def exit(): Unit

final class DefaultAppController(frame: JFrame, screens: ScreenManager) extends AppController:
  override def start(): Unit =
    screens.show("menu")

  override def newGame(): Unit =
    screens.show("campaigns")

  override def selectCampaign(campaign: Campaign): Unit =
    frame.setTitle(s"D&D Online — ${campaign.name}")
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
