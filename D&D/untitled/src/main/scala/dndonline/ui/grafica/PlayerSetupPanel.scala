package dndonline.ui.grafica

import java.awt.{BorderLayout, Color, Dimension, Font, GridBagConstraints, GridBagLayout, Insets}
import java.awt.image.BufferedImage
import javax.swing.{JLabel, JOptionPane, JPanel, JTextField, SwingConstants}

final class PlayerSetupPanel(
    background: BufferedImage,
    onContinue: String => Either[String, Unit]
) extends JPanel(new GridBagLayout):

  setOpaque(false)

  private val title = new JLabel("Configuración del jugador")
  title.setForeground(Color.WHITE)
  title.setFont(title.getFont.deriveFont(Font.BOLD, 36f))
  title.setHorizontalAlignment(SwingConstants.CENTER)

  private val instruction = new JLabel("Escribe tu nombre para comenzar")
  instruction.setForeground(new Color(235, 235, 235))
  instruction.setFont(instruction.getFont.deriveFont(Font.PLAIN, 18f))
  instruction.setHorizontalAlignment(SwingConstants.CENTER)

  private val nameField = new JTextField(24)
  nameField.setFont(nameField.getFont.deriveFont(18f))
  nameField.setPreferredSize(new Dimension(360, 44))

  private val continueButton = ButtonStyler.create("Continuar", centered = true, width = 260, height = 56, fontSize = 18f)
  continueButton.addActionListener(_ =>
    val playerName = nameField.getText.trim
    if playerName.nonEmpty then
      onContinue(playerName) match
        case Right(_) => ()
        case Left(message) => JOptionPane.showMessageDialog(
          this,
          s"No se pudo guardar la configuración: $message",
          "Error de configuración",
          JOptionPane.ERROR_MESSAGE
        )
    else JOptionPane.showMessageDialog(
      this,
      "Escribe un nombre para continuar.",
      "Nombre requerido",
      JOptionPane.WARNING_MESSAGE
    )
  )
  nameField.addActionListener(_ => continueButton.doClick())

  private val content = new JPanel(new BorderLayout(0, 22))
  content.setOpaque(false)
  content.add(title, BorderLayout.NORTH)

  private val fields = new JPanel(new GridBagLayout)
  fields.setOpaque(false)
  private val constraints = new GridBagConstraints()
  constraints.gridx = 0
  constraints.gridy = 0
  constraints.insets = new Insets(0, 0, 18, 0)
  fields.add(instruction, constraints)
  constraints.gridy = 1
  fields.add(nameField, constraints)
  constraints.gridy = 2
  constraints.insets = new Insets(24, 0, 0, 0)
  fields.add(continueButton, constraints)
  content.add(fields, BorderLayout.CENTER)

  private val contentConstraints = new GridBagConstraints()
  contentConstraints.gridx = 0
  contentConstraints.gridy = 0
  contentConstraints.weightx = 1.0
  contentConstraints.weighty = 1.0
  contentConstraints.anchor = GridBagConstraints.CENTER
  add(content, contentConstraints)

  override protected def paintComponent(graphics: java.awt.Graphics): Unit =
    super.paintComponent(graphics)
    val graphics2D = graphics.asInstanceOf[java.awt.Graphics2D]
    BackgroundRenderer.fill(graphics2D, Assets.woodBackground(), getWidth, getHeight)
    BackgroundRenderer.drawCentered(graphics2D, background, getWidth, getHeight)
    graphics2D.setColor(new Color(0, 0, 0, 140))
    graphics2D.fillRect(0, 0, getWidth, getHeight)
