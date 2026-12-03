package dndonline.model

final case class AbilityScores(
    strength: Int,
    dexterity: Int,
    constitution: Int,
    intelligence: Int,
    wisdom: Int,
    charisma: Int
):
  private val scores = Seq(strength, dexterity, constitution, intelligence, wisdom, charisma)
  require(scores.forall(score => score >= 1 && score <= 30), "Los atributos deben estar entre 1 y 30")

object AbilityScores:
  val average: AbilityScores = AbilityScores(10, 10, 10, 10, 10, 10)

  def modifier(score: Int): Int =
    require(score >= 1 && score <= 30, "El atributo debe estar entre 1 y 30")
    Math.floorDiv(score - 10, 2)

final case class CharacterSheet(
    characterId: String,
    campaignId: String,
    ancestry: String,
    characterClass: String,
    level: Int,
    background: String,
    appearance: String,
    personality: String,
    abilityScores: AbilityScores,
    currentHitPoints: Int,
    maximumHitPoints: Int,
    armorClass: Int,
    speed: Int
):
  require(characterId.trim.nonEmpty, "La hoja debe pertenecer a un personaje")
  require(campaignId.trim.nonEmpty, "La hoja debe pertenecer a una campaña")
  require(level >= 1, "El nivel debe ser al menos 1")
  require(currentHitPoints >= 0, "Los puntos de golpe actuales no pueden ser negativos")
  require(maximumHitPoints >= 1, "Los puntos de golpe máximos deben ser positivos")
  require(currentHitPoints <= maximumHitPoints, "Los puntos de golpe actuales no pueden superar el máximo")
  require(armorClass >= 0, "La clase de armadura no puede ser negativa")
  require(speed >= 0, "La velocidad no puede ser negativa")

  def proficiencyBonus: Int =
    math.min(6, 2 + (level - 1) / 4)

  def initiativeModifier: Int =
    AbilityScores.modifier(abilityScores.dexterity)

  def passivePerception: Int =
    10 + AbilityScores.modifier(abilityScores.wisdom)

object CharacterSheet:
  def empty(character: Character): CharacterSheet =
    CharacterSheet(
      characterId = character.id,
      campaignId = character.campaignId,
      ancestry = "",
      characterClass = "",
      level = 1,
      background = "",
      appearance = "",
      personality = "",
      abilityScores = AbilityScores.average,
      currentHitPoints = 1,
      maximumHitPoints = 1,
      armorClass = 10,
      speed = 30
    )
