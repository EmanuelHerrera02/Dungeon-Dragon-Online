package dndonline

import javax.swing.SwingUtilities
import dndonline.model.PlayerDataDirectories
import dndonline.ui.grafica.GameApp

object Main:
  def main(args: Array[String]): Unit =
    SwingUtilities.invokeLater(new Runnable:
      override def run(): Unit =
        PlayerDataDirectories.default().prepare()
        GameApp().show()
    )
