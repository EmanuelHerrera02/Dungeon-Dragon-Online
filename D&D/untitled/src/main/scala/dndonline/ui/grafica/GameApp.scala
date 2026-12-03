package dndonline.ui.grafica

import java.awt.Dimension
import javax.swing.{JFrame, WindowConstants}
import dndonline.model.{Player, PlayerProfile}
import dndonline.repository.{CampaignCatalog, InMemoryCampaignCatalog}
import scala.util.control.NonFatal

final class GameApp(
    screens: ScreenManager,
    factory: ScreenFactory,
    initialPlayer: Option[Player] = None,
    onPlayerConfigured: String => Either[String, Player] = name => Right(Player.fromProfile(PlayerProfile(name))),
    campaignCatalog: CampaignCatalog = new InMemoryCampaignCatalog
):
  private val frame = new JFrame("D&D Online")
  private val controller: AppController = DefaultAppController(frame, screens)
  private var currentPlayer: Option[Player] = initialPlayer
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
  private val setupScreen = ScreenView(new PlayerSetupPanel(
    background = Assets.screenBackground(Assets.ScreenBackground.Start),
    onContinue = name =>
      onPlayerConfigured(name).map { player =>
        currentPlayer = Some(player)
        frame.setTitle(s"D&D Online — ${player.name}")
        screens.show("start")
        ()
      }
  ))
  private val campaignListScreen = factory.createCampaignListScreen(
    campaigns = campaignCatalog.list(),
    onCreateCampaign = createCampaign,
    onSelectCampaign = campaign => controller.selectCampaign(campaign),
    onBack = () => controller.start()
  )

  private def createCampaign(name: String): Either[String, dndonline.model.Campaign] =
    currentPlayer.toRight("No se encontró el perfil del jugador.").flatMap { player =>
      try Right(campaignCatalog.create(name, player))
      catch
        case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo guardar la campaña."))
    }

  def show(): Unit =
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE)
    frame.setMinimumSize(new Dimension(1280, 720))
    frame.setSize(1280, 720)
    frame.setLocationRelativeTo(null)
    frame.setResizable(true)
    screens.register("start", startScreen)
    screens.register("menu", menuScreen)
    screens.register("game", gameScreen)
    screens.register("setup", setupScreen)
    screens.register("campaigns", campaignListScreen)
    frame.setContentPane(screens.root)
    frame.setTitle(initialPlayer.fold("D&D Online")(player => s"D&D Online — ${player.name}"))
    screens.show(if initialPlayer.isDefined then "start" else "setup")
    frame.setVisible(true)

object GameApp:
  def apply(
      initialPlayer: Option[Player] = None,
      onPlayerConfigured: String => Either[String, Player] = name => Right(Player.fromProfile(PlayerProfile(name))),
      campaignCatalog: CampaignCatalog = new InMemoryCampaignCatalog
  ): GameApp =
    new GameApp(new ScreenManager, ScreenFactory.default, initialPlayer, onPlayerConfigured, campaignCatalog)
