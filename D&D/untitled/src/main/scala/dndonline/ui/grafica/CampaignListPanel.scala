package dndonline.ui.grafica

import java.awt.{BorderLayout, Color, Font, Graphics, Graphics2D}
import java.awt.image.BufferedImage
import javax.swing.{DefaultListModel, JLabel, JList, JOptionPane, JPanel, JScrollPane, SwingConstants}
import dndonline.model.Campaign
import scala.collection.mutable.ArrayBuffer

final class CampaignListPanel(
    background: BufferedImage,
    campaigns: Seq[Campaign],
    onCreateCampaign: String => Either[String, Campaign],
    onSelectCampaign: Campaign => Unit,
    onBack: () => Unit
) extends JPanel(new BorderLayout(0, 24)):

  setOpaque(false)

  private val title = new JLabel("Campañas disponibles", SwingConstants.CENTER)
  title.setForeground(Color.WHITE)
  title.setFont(title.getFont.deriveFont(Font.BOLD, 36f))
  title.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 20, 0, 20))

  private val visibleCampaigns = ArrayBuffer.from(campaigns)
  private val campaignModel = new DefaultListModel[String]()
  visibleCampaigns.foreach(campaign => campaignModel.addElement(campaign.name))

  private val campaignList = new JList[String](campaignModel)
  campaignList.setFont(campaignList.getFont.deriveFont(20f))
  campaignList.setVisibleRowCount(8)
  campaignList.setFixedCellHeight(48)

  private val emptyMessage = new JLabel("Todavía no hay campañas.", SwingConstants.CENTER)
  emptyMessage.setForeground(Color.WHITE)
  emptyMessage.setFont(emptyMessage.getFont.deriveFont(Font.PLAIN, 20f))

  private val listContainer = new JPanel(new BorderLayout())
  listContainer.setOpaque(false)
  private val scrollPane = new JScrollPane(campaignList)
  scrollPane.setBorder(javax.swing.BorderFactory.createEmptyBorder())
  updateListContents()

  private val createButton = ButtonStyler.create("Crear campaña", centered = true, width = 230, height = 54, fontSize = 17f)
  createButton.addActionListener(_ => promptForCampaignName())

  private val selectButton = ButtonStyler.create("Seleccionar", centered = true, width = 230, height = 54, fontSize = 17f)
  selectButton.setEnabled(false)
  selectButton.addActionListener(_ => selectCurrentCampaign())
  campaignList.addListSelectionListener(_ => selectButton.setEnabled(campaignList.getSelectedIndex >= 0))
  campaignList.addMouseListener(new java.awt.event.MouseAdapter:
    override def mouseClicked(event: java.awt.event.MouseEvent): Unit =
      if event.getClickCount == 2 then selectCurrentCampaign()
  )

  private val backButton = ButtonStyler.create("Volver al menú", centered = true, width = 230, height = 54, fontSize = 17f)
  backButton.addActionListener(_ => onBack())

  private val footer = new JPanel()
  footer.setOpaque(false)
  footer.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 26, 20))
  footer.add(createButton)
  footer.add(selectButton)
  footer.add(backButton)

  add(title, BorderLayout.NORTH)
  add(listContainer, BorderLayout.CENTER)
  add(footer, BorderLayout.SOUTH)

  private def promptForCampaignName(): Unit =
    Option(JOptionPane.showInputDialog(this, "Nombre de la campaña:", "Crear campaña", JOptionPane.PLAIN_MESSAGE))
      .map(_.trim)
      .filter(_.nonEmpty)
      .foreach { name =>
        onCreateCampaign(name) match
          case Right(campaign) =>
            visibleCampaigns += campaign
            campaignModel.addElement(campaign.name)
            updateListContents()
            campaignList.setSelectedIndex(campaignModel.size() - 1)
          case Left(message) =>
            JOptionPane.showMessageDialog(this, message, "No se pudo crear la campaña", JOptionPane.ERROR_MESSAGE)
      }

  private def selectCurrentCampaign(): Unit =
    val index = campaignList.getSelectedIndex
    if index >= 0 && index < visibleCampaigns.size then
      onSelectCampaign(visibleCampaigns(index))

  private def updateListContents(): Unit =
    listContainer.removeAll()
    if visibleCampaigns.isEmpty then listContainer.add(emptyMessage, BorderLayout.CENTER)
    else listContainer.add(scrollPane, BorderLayout.CENTER)
    listContainer.revalidate()
    listContainer.repaint()

  override protected def paintComponent(graphics: Graphics): Unit =
    super.paintComponent(graphics)
    val graphics2D = graphics.asInstanceOf[Graphics2D]
    BackgroundRenderer.fill(graphics2D, Assets.woodBackground(), getWidth, getHeight)
    BackgroundRenderer.drawCentered(graphics2D, background, getWidth, getHeight)
    graphics2D.setColor(new Color(0, 0, 0, 145))
    graphics2D.fillRect(0, 0, getWidth, getHeight)
