package dndonline

import javax.swing.SwingUtilities
import javax.swing.JOptionPane
import dndonline.model.{Player, PlayerDataDirectories, PlayerProfile}
import dndonline.repository.{FileCampaignCatalog, FileCharacterCatalog, FileCharacterSheetStore, LocalPlayerProfileStore}
import dndonline.ui.grafica.GameApp
import scala.util.control.NonFatal

object Main:
  def main(args: Array[String]): Unit =
    SwingUtilities.invokeLater(new Runnable:
      override def run(): Unit =
        try
          val directories = PlayerDataDirectories.default()
          directories.prepare()
          val profileStore = new LocalPlayerProfileStore(directories)
          val campaignCatalog = new FileCampaignCatalog(directories)
          val characterSheetStore = new FileCharacterSheetStore(directories)
          val initialProfile = profileStore.load()
          GameApp(
            initialPlayer = initialProfile.map(Player.fromProfile),
            onPlayerConfigured = name => savePlayer(name, profileStore),
            campaignCatalog = campaignCatalog,
            characterCatalog = new FileCharacterCatalog(directories),
            characterSheetStore = characterSheetStore,
            characterSheetDocuments = Some(characterSheetStore)
          ).show()
        catch
          case NonFatal(error) =>
            JOptionPane.showMessageDialog(
              null,
              s"No se pudo cargar la configuración del jugador: ${Option(error.getMessage).getOrElse("Error desconocido")}",
              "Error de inicio",
              JOptionPane.ERROR_MESSAGE
            )
    )

  private def savePlayer(name: String, profileStore: LocalPlayerProfileStore): Either[String, Player] =
    try
      val profile = PlayerProfile(name.trim)
      profileStore.save(profile)
      Right(Player.fromProfile(profile))
    catch
      case NonFatal(error) => Left(Option(error.getMessage).getOrElse("Error desconocido"))
