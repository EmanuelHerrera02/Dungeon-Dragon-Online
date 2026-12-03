package dndonline.ui.grafica

import java.awt.Dimension
import javax.swing.{JFrame, WindowConstants}
import dndonline.model.{Campaign, Player, PlayerProfile}
import dndonline.repository.{CampaignCatalog, CharacterCatalog, CharacterSheetDocumentStore, CharacterSheetStore, DiceRollHistory, InMemoryCampaignCatalog, InMemoryCharacterCatalog, InMemoryCharacterSheetStore, InMemoryDiceRollHistory}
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
    characterSheetDocuments: Option[CharacterSheetDocumentStore] = None,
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
    try
      val playerName = currentPlayer.fold("")(_.name)
      characterSheetDocuments.foreach(_.ensurePdf(character, playerName))
      val sheetScreen = ScreenView(new CharacterSheetPanel(
        background = Assets.screenBackground(Assets.ScreenBackground.Menu),
        character = character,
        initialSheet = characterSheetStore.load(character),
        onSaveSheet = saveCharacterSheet,
        onOpenPdf = () => openCharacterSheetPdf(character),
        onReloadPdf = () => reloadCharacterSheet(character),
        onExportSheet = path => exportCharacterSheet(character, path),
        onImportSheet = path => importCharacterSheet(character, playerName, path),
        pdfAvailable = characterSheetDocuments.isDefined,
        onBack = () => screens.show("characters")
      ))
      screens.register("character-sheet", sheetScreen)
      screens.show("character-sheet")
    catch
      case NonFatal(error) =>
        javax.swing.JOptionPane.showMessageDialog(frame, Option(error.getMessage).getOrElse("No se pudo cargar la hoja PDF."), "Error de hoja", javax.swing.JOptionPane.ERROR_MESSAGE)

  private def saveCharacterSheet(sheet: dndonline.model.CharacterSheet): Either[String, Unit] =
    try
      characterSheetStore.save(sheet)
      Right(())
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo guardar la hoja."))

  private def exportCharacterSheet(character: dndonline.model.Character, target: Path): Either[String, Unit] =
    withCharacterSheetDocuments(_.exportPdf(character, target))

  private def importCharacterSheet(character: dndonline.model.Character, playerName: String, source: Path): Either[String, dndonline.model.CharacterSheet] =
    try Right(characterSheetDocuments.getOrElse(throw new IllegalStateException("El almacén PDF no está disponible")).importPdf(character, playerName, source))
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo importar la hoja."))

  private def openCharacterSheetPdf(character: dndonline.model.Character): Either[String, Unit] =
    try
      val pdfPath = characterSheetDocuments.getOrElse(throw new IllegalStateException("El almacén PDF no está disponible")).pdfPath(character)
      if !java.awt.Desktop.isDesktopSupported then throw new UnsupportedOperationException("No hay una aplicación de escritorio disponible para abrir el PDF")
      java.awt.Desktop.getDesktop.open(pdfPath.toFile)
      Right(())
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo abrir el PDF."))

  private def reloadCharacterSheet(character: dndonline.model.Character): Either[String, dndonline.model.CharacterSheet] =
    try Right(characterSheetStore.load(character))
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo recargar el PDF."))

  private def withCharacterSheetDocuments(action: CharacterSheetDocumentStore => Unit): Either[String, Unit] =
    try
      action(characterSheetDocuments.getOrElse(throw new IllegalStateException("El almacén PDF no está disponible")))
      Right(())
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("No se pudo procesar la hoja PDF."))

  private def createCharacter(name: String, campaign: Campaign, player: Player): Either[String, dndonline.model.Character] =
    try
      val character = characterCatalog.create(name, campaign, player)
      characterSheetDocuments.foreach(_.ensurePdf(character, player.name))
      Right(character)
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
      characterSheetDocuments: Option[CharacterSheetDocumentStore] = None,
      diceRoller: DiceRoller = new SecureDiceRoller(),
      diceRollHistory: DiceRollHistory = new InMemoryDiceRollHistory
  ): GameApp =
    new GameApp(new ScreenManager, ScreenFactory.default, initialPlayer, onPlayerConfigured, campaignCatalog, characterCatalog, characterSheetStore, characterSheetDocuments, diceRoller, diceRollHistory)
