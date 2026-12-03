package dndonline.model

enum DieType(val label: String, val sides: Int):
  case D4 extends DieType("d4", 4)
  case D6 extends DieType("d6", 6)
  case D8 extends DieType("d8", 8)
  case D10 extends DieType("d10", 10)
  case D12 extends DieType("d12", 12)
  case D20 extends DieType("d20", 20)
  case D100 extends DieType("d100", 100)
