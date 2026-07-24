package dndonline.ui.grafica

import java.awt.image.BufferedImage
import java.nio.file.{Files, Path, Paths}
import javax.imageio.ImageIO

object Assets:
  private val baseDir: Path = Paths.get("gráficos", "Pantallas")

  def load(fileName: String): BufferedImage =
    val resourcePath = s"/gráficos/Pantallas/$fileName"
    Option(getClass.getResourceAsStream(resourcePath)) match
      case Some(stream) =>
        try ImageIO.read(stream)
        finally stream.close()
      case None =>
        val path = baseDir.resolve(fileName)
        if !Files.exists(path) then
          throw new IllegalStateException(s"No se encontró el recurso: ${path.toAbsolutePath}")
        ImageIO.read(path.toFile)
