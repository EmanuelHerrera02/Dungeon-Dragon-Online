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
  private val screensBaseDir: Path = Paths.get("gráficos", "Pantallas")
  private val fondosBaseDir: Path = Paths.get("gráficos", "Fondos")

  def screenBackground(background: ScreenBackground): BufferedImage =
    image(screensBaseDir, background.fileName)

  def woodBackground(): BufferedImage =
    image(fondosBaseDir, "Fondo Madera.png")

  def tableBackground(): BufferedImage =
    image(fondosBaseDir, "Fondo.png")

  def image(baseDir: Path, fileName: String): BufferedImage =
    cache.computeIfAbsent(s"${baseDir.toString}/$fileName", _ => loadImage(baseDir, fileName))

  private def loadImage(baseDir: Path, fileName: String): BufferedImage =
    val resourcePath = s"/${baseDir.toString.replace('\\', '/')}/$fileName"
    Option(getClass.getResourceAsStream(resourcePath)) match
      case Some(stream) =>
        try
          val image = ImageIO.read(stream)
          if image == null then
            throw new IllegalStateException(s"No se pudo leer el recurso: $resourcePath")
          image
        finally stream.close()
      case None =>
        val path = baseDir.resolve(fileName)
        if !Files.exists(path) then
          throw new IllegalStateException(s"No se encontró el recurso: ${path.toAbsolutePath}")
        val image = ImageIO.read(path.toFile)
        if image == null then
          throw new IllegalStateException(s"No se pudo leer el archivo: ${path.toAbsolutePath}")
        image
