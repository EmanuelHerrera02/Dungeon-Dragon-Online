package dndonline.ui.grafica

import java.awt.Dimension
import javax.swing.{JFrame, WindowConstants}
import dndonline.repository.{CampaignCatalog, InMemoryCampaignCatalog}

final class GameApp(
    screens: ScreenManager,
    factory: ScreenFactory,
    initialPlayerName: Option[String] = None,
    onPlayerConfigured: String => Either[String, Unit] = _ => Right(()),
    campaignCatalog: CampaignCatalog = new InMemoryCampaignCatalog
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
  private val setupScreen = ScreenView(new PlayerSetupPanel(
    background = Assets.screenBackground(Assets.ScreenBackground.Start),
    onContinue = name =>
      onPlayerConfigured(name).map { _ =>
        frame.setTitle(s"D&D Online — $name")
        screens.show("start")
      }
  ))
  private val campaignListScreen = factory.createCampaignListScreen(
    campaigns = campaignCatalog.list(),
    onBack = () => controller.start()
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
    screens.register("setup", setupScreen)
    screens.register("campaigns", campaignListScreen)
    frame.setContentPane(screens.root)
    frame.setTitle(initialPlayerName.fold("D&D Online")(name => s"D&D Online — $name"))
    screens.show(if initialPlayerName.isDefined then "start" else "setup")
    frame.setVisible(true)

object GameApp:
  def apply(
      initialPlayerName: Option[String] = None,
      onPlayerConfigured: String => Either[String, Unit] = _ => Right(()),
      campaignCatalog: CampaignCatalog = new InMemoryCampaignCatalog
  ): GameApp =
    new GameApp(new ScreenManager, ScreenFactory.default, initialPlayerName, onPlayerConfigured, campaignCatalog)
