package dndonline.ui.grafica

import java.awt.Dimension
import javax.swing.{JFrame, WindowConstants}
import dndonline.model.{Campaign, Player, PlayerProfile}
import dndonline.repository.{CampaignCatalog, CharacterCatalog, CharacterSheetStore, CharacterSheetTransfer, DiceRollHistory, InMemoryCampaignCatalog, InMemoryCharacterCatalog, InMemoryCharacterSheetStore, InMemoryDiceRollHistory}
import dndonline.service.{DiceRoller, SecureDiceRoller}
import java.nio.file.Path
import scala.util.control.NonFatal

final class GameApp(
    screens: ScreenManager,
    factory: ScreenFactory,
    initialPlayer: Option[Player] = None,
    onPlayerConfigured: String => Either[String, Player] = name => Right(Player.fromProfile(PlayerProfile(name))),
    campaignCatalog: CampaignCatalog = new InMemoryCampaignCatalog,
    characterCatalog: CharacterCatalog = new InMemoryCharacterCatalog,
    characterSheetStore: CharacterSheetStore = new InMemoryCharacterSheetStore,
    diceRoller: DiceRoller = new SecureDiceRoller(),
    diceRollHistory: DiceRollHistory = new InMemoryDiceRollHistory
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
    onSelectCampaign = openCharacterList,
    onBack = () => controller.start()
  )

  private def createCampaign(name: String): Either[String, dndonline.model.Campaign] =
    currentPlayer.toRight("No se encontró el perfil del jugador.").flatMap { player =>
      try Right(campaignCatalog.create(name, player))
      catch
        case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo guardar la campaña."))
    }

  private def openCharacterList(campaign: Campaign): Unit =
    currentPlayer match
      case None =>
        javax.swing.JOptionPane.showMessageDialog(frame, "No se encontró el perfil del jugador.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE)
      case Some(player) =>
        val characterScreen = ScreenView(new CharacterListPanel(
          background = Assets.screenBackground(Assets.ScreenBackground.Menu),
          campaign = campaign,
          player = player,
          characters = characterCatalog.list(campaign, player),
          onCreateCharacter = name => createCharacter(name, campaign, player),
          onSelectCharacter = openCharacterSheet,
          onOpenDiceRoller = openDiceRoller,
          onBack = () => screens.show("campaigns")
        ))
        screens.register("characters", characterScreen)
        frame.setTitle(s"D&D Online — ${campaign.name}")
        screens.show("characters")

  private def openDiceRoller(): Unit =
    val diceScreen = ScreenView(new DiceRollerPanel(
      background = Assets.screenBackground(Assets.ScreenBackground.Menu),
      onRoll = (dieType, quantity) =>
        try
          val roll = diceRoller.roll(dieType, quantity)
          diceRollHistory.record(roll)
          Right(roll)
        catch
          case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo realizar la tirada.")),
      loadHistory = () => diceRollHistory.list(),
      onBack = () => screens.show("characters")
    ))
    screens.register("dice-roller", diceScreen)
    screens.show("dice-roller")

  private def openCharacterSheet(character: dndonline.model.Character): Unit =
    val sheetScreen = ScreenView(new CharacterSheetPanel(
      background = Assets.screenBackground(Assets.ScreenBackground.Menu),
      character = character,
      initialSheet = characterSheetStore.load(character),
      onSaveSheet = saveCharacterSheet,
      onExportSheet = path => exportCharacterSheet(character, path),
      onImportSheet = path => importCharacterSheet(character, path),
      onBack = () => screens.show("characters")
    ))
    screens.register("character-sheet", sheetScreen)
    screens.show("character-sheet")

  private def saveCharacterSheet(sheet: dndonline.model.CharacterSheet): Either[String, Unit] =
    try
      characterSheetStore.save(sheet)
      Right(())
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo guardar la hoja."))

  private def exportCharacterSheet(character: dndonline.model.Character, target: Path): Either[String, Unit] =
    try
      CharacterSheetTransfer.exportTo(characterSheetStore.load(character), target)
      Right(())
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo exportar la hoja."))

  private def importCharacterSheet(character: dndonline.model.Character, source: Path): Either[String, dndonline.model.CharacterSheet] =
    try Right(CharacterSheetTransfer.importFor(character, source))
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo importar la hoja."))

  private def createCharacter(name: String, campaign: Campaign, player: Player): Either[String, dndonline.model.Character] =
    try Right(characterCatalog.create(name, campaign, player))
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo guardar el personaje."))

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
      campaignCatalog: CampaignCatalog = new InMemoryCampaignCatalog,
      characterCatalog: CharacterCatalog = new InMemoryCharacterCatalog,
      characterSheetStore: CharacterSheetStore = new InMemoryCharacterSheetStore,
      diceRoller: DiceRoller = new SecureDiceRoller(),
      diceRollHistory: DiceRollHistory = new InMemoryDiceRollHistory
  ): GameApp =
    new GameApp(new ScreenManager, ScreenFactory.default, initialPlayer, onPlayerConfigured, campaignCatalog, characterCatalog, characterSheetStore, diceRoller, diceRollHistory)
