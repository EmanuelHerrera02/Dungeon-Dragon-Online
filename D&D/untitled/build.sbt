ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.8.4"

lazy val root = (project in file("."))
  .settings(
    name := "untitled",
    Compile / mainClass := Some("dndonline.Launcher"),
    Compile / unmanagedResources += baseDirectory.value / "Hoja de Personaje Editable.pdf",
    libraryDependencies += "org.apache.pdfbox" % "pdfbox" % "2.0.24"
  )
