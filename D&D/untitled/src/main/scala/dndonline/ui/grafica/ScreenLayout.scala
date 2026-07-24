package dndonline.ui.grafica

import java.awt.{GridBagConstraints, Insets}

final case class ScreenLayout(
    anchor: Int,
    insets: Insets,
    centeredContent: Boolean,
    titleSize: Float,
    subtitleSize: Float,
    buttonWidth: Int
)

object ScreenLayout:
  val Start: ScreenLayout =
    ScreenLayout(
      anchor = GridBagConstraints.SOUTH,
      insets = new Insets(0, 0, 72, 0),
      centeredContent = true,
      titleSize = 34f,
      subtitleSize = 18f,
      buttonWidth = 240
    )

  val Menu: ScreenLayout =
    ScreenLayout(
      anchor = GridBagConstraints.CENTER,
      insets = new Insets(0, 0, 0, 0),
      centeredContent = true,
      titleSize = 38f,
      subtitleSize = 18f,
      buttonWidth = 260
    )
