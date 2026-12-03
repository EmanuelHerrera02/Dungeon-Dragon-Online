package dndonline.ui.grafica

import javax.swing.JPanel
import dndonline.model.Campaign

trait StartScreenFactory:
  def createStartScreen(onEnter: () => Unit): ScreenView

trait MenuScreenFactory:
  def createMenuScreen(onNewGame: () => Unit, onLoadGame: () => Unit, onExit: () => Unit): ScreenView

trait GameScreenFactory:
  def createGameScreen(onMainMenu: () => Unit, onExit: () => Unit): ScreenView

trait CampaignListScreenFactory:
  def createCampaignListScreen(
      campaigns: Seq[Campaign],
      onCreateCampaign: String => Either[String, Campaign],
      onSelectCampaign: Campaign => Unit,
      onBack: () => Unit
  ): ScreenView

trait ScreenFactory extends StartScreenFactory, MenuScreenFactory, GameScreenFactory, CampaignListScreenFactory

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

  override def createCampaignListScreen(
      campaigns: Seq[Campaign],
      onCreateCampaign: String => Either[String, Campaign],
      onSelectCampaign: Campaign => Unit,
      onBack: () => Unit
  ): ScreenView =
    ScreenView(new CampaignListPanel(
      background = Assets.screenBackground(Assets.ScreenBackground.Menu),
      campaigns = campaigns,
      onCreateCampaign = onCreateCampaign,
      onSelectCampaign = onSelectCampaign,
      onBack = onBack
    ))

final case class ScreenView(root: JPanel)
