package dndonline.repository

import dndonline.model.{Campaign, Character, Player}
import scala.collection.mutable

trait CharacterCatalog:
  def create(name: String, campaign: Campaign, owner: Player): Character
  def list(campaign: Campaign, owner: Player): Seq[Character]

final class InMemoryCharacterCatalog extends CharacterCatalog:
  private val characters = mutable.LinkedHashMap.empty[String, Character]

  override def create(name: String, campaign: Campaign, owner: Player): Character =
    require(campaign.playerIds.contains(owner.id), "El jugador debe pertenecer a la campaña")
    val character = Character.create(name, campaign.id, owner.id)
    characters.put(character.id, character)
    character

  override def list(campaign: Campaign, owner: Player): Seq[Character] =
    characters.values
      .filter(character => character.campaignId == campaign.id && character.ownerPlayerId == owner.id)
      .toSeq

