package dndonline.repository

import dndonline.model.{Campaign, Player}
import scala.collection.mutable

trait CampaignCatalog:
  def create(name: String, creator: Player): Campaign
  def list(): Seq[Campaign]
  def find(campaignId: String): Option[Campaign]

final class InMemoryCampaignCatalog extends CampaignCatalog:
  private val campaigns = mutable.LinkedHashMap.empty[String, Campaign]

  override def create(name: String, creator: Player): Campaign =
    val campaign = Campaign.draft(name, creator.id)
    campaigns.put(campaign.id, campaign)
    campaign

  override def list(): Seq[Campaign] = campaigns.values.toSeq

  override def find(campaignId: String): Option[Campaign] = campaigns.get(campaignId)
