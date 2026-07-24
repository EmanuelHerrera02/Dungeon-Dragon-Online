package dndonline.ui.grafica

final case class ScreenAction(text: String, handler: () => Unit)
