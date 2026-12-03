package dndonline.repository

import java.nio.file.{AtomicMoveNotSupportedException, Files, Path, StandardCopyOption}
import scala.jdk.CollectionConverters.*
import scala.util.Using
import scala.util.control.NonFatal
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget
import org.apache.pdfbox.pdmodel.interactive.form.{PDAcroForm, PDField, PDTextField}

object CharacterSheetTransfer:
  private val requiredFields = Set(
    "CharacterName",
    "CharacterName 2",
    "PlayerName",
    "ClassLevel",
    "Background",
    "Race",
    "AC",
    "Initiative",
    "Speed",
    "HPMax",
    "HPCurrent",
    "STRscore",
    "DEXscore",
    "CONscore",
    "INTscore",
    "WISscore",
    "CHAscore"
  )

  def createFromTemplate(template: Path, target: Path, values: Map[String, String]): Unit =
    Files.createDirectories(target.getParent)
    copyTemplate(template, target)
    try updateFields(target, values)
    catch
      case NonFatal(error) =>
        Files.deleteIfExists(target)
        throw error

  def updateFields(pdf: Path, values: Map[String, String]): Unit =
    val temporaryPdf = pdf.resolveSibling(s"${pdf.getFileName}.updating.pdf")
    Files.deleteIfExists(temporaryPdf)
    Using.resource(PDDocument.load(pdf.toFile)) { document =>
      if document.isEncrypted then document.setAllSecurityToBeRemoved(true)
      val form = requireEditableForm(document)
      values.foreach { case (name, value) =>
        val field = findField(form, name)
        require(field.isInstanceOf[PDTextField], s"El campo '$name' no es un campo de texto editable")
        field.asInstanceOf[PDTextField].setValue(value)
      }
      document.save(temporaryPdf.toFile)
    }
    try moveReplacing(temporaryPdf, pdf)
    catch
      case NonFatal(error) =>
        Files.deleteIfExists(temporaryPdf)
        throw error

  def readFields(pdf: Path): Map[String, String] =
    Using.resource(PDDocument.load(pdf.toFile)) { document =>
      val form = requireEditableForm(document)
      form.getFieldTree.asScala.map(field => field.getFullyQualifiedName -> field.getValueAsString).toMap
    }

  def exportPdf(source: Path, target: Path): Unit =
    Option(target.getParent).foreach(parent => Files.createDirectories(parent))
    if !source.toAbsolutePath.normalize.equals(target.toAbsolutePath.normalize) then
      Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING)

  def importPdf(source: Path, target: Path, values: Map[String, String]): Unit =
    Files.createDirectories(target.getParent)
    val temporaryCopy = target.resolveSibling(s"${target.getFileName}.importing.pdf")
    Files.copy(source, temporaryCopy, StandardCopyOption.REPLACE_EXISTING)
    try
      updateFields(temporaryCopy, values)
      moveReplacing(temporaryCopy, target)
    catch
      case NonFatal(error) =>
        Files.deleteIfExists(temporaryCopy)
        throw error

  private def copyTemplate(template: Path, target: Path): Unit =
    if Files.isRegularFile(template) then Files.copy(template, target)
    else
      val templateStream = Option(getClass.getResourceAsStream("/Hoja de Personaje Editable.pdf"))
        .getOrElse(throw new IllegalStateException(s"No se encontró la plantilla PDF: $template"))
      Using.resource(templateStream)(input => Files.copy(input, target))

  private def moveReplacing(source: Path, target: Path): Unit =
    try Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    catch
      case _: AtomicMoveNotSupportedException => Files.move(source, target, StandardCopyOption.REPLACE_EXISTING)

  private def requireEditableForm(document: PDDocument): PDAcroForm =
    val form: PDAcroForm = document.getDocumentCatalog.getAcroForm
    if form == null then throw new IllegalArgumentException("El PDF no contiene un formulario editable")
    val fields: Vector[PDField] = form.getFieldTree.iterator().asScala.toVector
    val names = fields.map(_.getFullyQualifiedName).toSet
    val missingFields = requiredFields.filter(name => !names.contains(name) && !names.exists(_.trim == name))
    require(missingFields.isEmpty, s"El PDF no coincide con la plantilla de personaje; faltan: ${missingFields.toSeq.sorted.mkString(", ")}")

    val pageWidgets = document.getPages.asScala.toVector.flatMap(_.getAnnotations.asScala)
      .collect { case widget: PDAnnotationWidget => widget }
    val fieldWidgets = fields.flatMap(_.getWidgets.asScala)
    val linkedWidgets = fieldWidgets.count(fieldWidget => pageWidgets.exists(_.getCOSObject == fieldWidget.getCOSObject))
    require(
      linkedWidgets == pageWidgets.size && fieldWidgets.size == pageWidgets.size,
      "El PDF tiene campos desconectados de sus controles editables"
    )
    form

  private def findField(form: PDAcroForm, requestedName: String) =
    Option(form.getField(requestedName)).orElse {
      val matches = form.getFieldTree.iterator().asScala.filter(_.getFullyQualifiedName.trim == requestedName.trim).toVector
      require(matches.size <= 1, s"El nombre del campo '$requestedName' no es único en la plantilla")
      matches.headOption
    }.getOrElse(throw new IllegalArgumentException(s"No existe el campo editable '$requestedName' en la plantilla"))
