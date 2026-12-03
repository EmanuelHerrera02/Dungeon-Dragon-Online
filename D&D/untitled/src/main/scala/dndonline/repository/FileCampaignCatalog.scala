package dndonline.repository

import dndonline.model.{Campaign, Player, PlayerDataDirectories}
import java.nio.file.{Files, Path, StandardOpenOption}
import java.time.Instant
import java.util.Properties
import java.util.UUID
import scala.jdk.CollectionConverters.*
import scala.util.{Try, Using}

final class FileCampaignCatalog(directories: PlayerDataDirectories) extends CampaignCatalog:
  private val campaignFileName = "campaign.properties"

  override def create(name: String, creator: Player): Campaign =
    val campaign = Campaign.draft(name, creator.id)
    save(campaign)
    campaign

  override def list(): Seq[Campaign] =
    Files.createDirectories(directories.campaigns)
    val childDirectories = Using.resource(Files.list(directories.campaigns)) { paths =>
      paths.iterator().asScala.filter(path => Files.isDirectory(path)).toVector
    }
    childDirectories
      .flatMap(directory => readCampaign(directory.resolve(campaignFileName)))
      .sortBy(_.createdAt)

  override def find(campaignId: String): Option[Campaign] =
    campaignDirectory(campaignId)
      .map(_.resolve(campaignFileName))
      .flatMap(readCampaign)

  private def save(campaign: Campaign): Unit =
    val campaignDirectory = directoryFor(campaign.id)
    Files.createDirectories(campaignDirectory.resolve("characters"))

    val properties = new Properties()
    properties.setProperty("campaign.id", campaign.id)
    properties.setProperty("campaign.name", campaign.name)
    properties.setProperty("campaign.createdAt", campaign.createdAt.toString)
    properties.setProperty("campaign.creatorPlayerId", campaign.creatorPlayerId)
    properties.setProperty("campaign.masterPlayerId", campaign.masterPlayerId)
    properties.setProperty("campaign.playerCount", campaign.playerIds.size.toString)
    campaign.playerIds.toSeq.sorted.zipWithIndex.foreach { case (playerId, index) =>
      properties.setProperty(s"campaign.player.$index", playerId)
    }

    val metadataFile = campaignDirectory.resolve(campaignFileName)
    Using.resource(Files.newOutputStream(
      metadataFile,
      StandardOpenOption.CREATE_NEW,
      StandardOpenOption.WRITE
    )) { output =>
      properties.store(output, "D&D Online campaign")
    }

  private def readCampaign(metadataFile: Path): Option[Campaign] =
    if !Files.isRegularFile(metadataFile) then None
    else
      val properties = new Properties()
      Using.resource(Files.newInputStream(metadataFile)) { input =>
        properties.load(input)
      }
      val playerCount = properties.getProperty("campaign.playerCount").toInt
      val playerIds = (0 until playerCount).map { index =>
        properties.getProperty(s"campaign.player.$index")
      }.toSet
      val campaign = Campaign(
        id = properties.getProperty("campaign.id"),
        name = properties.getProperty("campaign.name"),
        createdAt = Instant.parse(properties.getProperty("campaign.createdAt")),
        creatorPlayerId = properties.getProperty("campaign.creatorPlayerId"),
        playerIds = playerIds,
        masterPlayerId = properties.getProperty("campaign.masterPlayerId")
      )
      require(
        metadataFile.getParent.getFileName.toString == campaign.id,
        "La carpeta de campaña debe coincidir con su identificador"
      )
      Some(campaign)

  private def campaignDirectory(campaignId: String): Option[Path] =
    Try(UUID.fromString(campaignId)).toOption
      .filter(_.toString == campaignId)
      .map(uuid => directories.campaigns.resolve(uuid.toString))
      .filter(path => Files.isDirectory(path))

  private def directoryFor(campaignId: String): Path =
    val uuid = UUID.fromString(campaignId)
    require(uuid.toString == campaignId, "El identificador de campaña debe ser un UUID canónico")
    directories.campaigns.resolve(uuid.toString)
