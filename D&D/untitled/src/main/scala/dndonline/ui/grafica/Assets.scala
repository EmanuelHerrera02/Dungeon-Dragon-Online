package dndonline.ui.grafica

import java.awt.image.BufferedImage
import java.nio.file.{Files, Path, Paths}
import java.util.concurrent.ConcurrentHashMap
import javax.imageio.ImageIO

object Assets:
  enum ScreenBackground(val fileName: String):
    case Start extends ScreenBackground("Pantalla Principal.png")
    case Menu extends ScreenBackground("Menu Principal.png")

  private val cache = new ConcurrentHashMap[String, BufferedImage]()
  private val fallbackBaseDir: Path = Paths.get("gráficos", "Pantallas")

  def screenBackground(background: ScreenBackground): BufferedImage =
    image(background.fileName)

  def image(fileName: String): BufferedImage =
    cache.computeIfAbsent(fileName, loadImage)

  private def loadImage(fileName: String): BufferedImage =
    val resourcePath = s"/gráficos/Pantallas/$fileName"
    Option(getClass.getResourceAsStream(resourcePath)) match
      case Some(stream) =>
        try
          val image = ImageIO.read(stream)
          if image == null then
            throw new IllegalStateException(s"No se pudo leer el recurso: $resourcePath")
          image
        finally stream.close()
      case None =>
        val path = fallbackBaseDir.resolve(fileName)
        if !Files.exists(path) then
          throw new IllegalStateException(s"No se encontró el recurso: ${path.toAbsolutePath}")
        val image = ImageIO.read(path.toFile)
        if image == null then
          throw new IllegalStateException(s"No se pudo leer el archivo: ${path.toAbsolutePath}")
        image
