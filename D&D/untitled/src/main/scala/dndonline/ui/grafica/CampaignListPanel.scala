package dndonline.ui.grafica

import java.awt.{BorderLayout, Color, Font, Graphics, Graphics2D, Insets}
import java.awt.image.BufferedImage
import javax.swing.{DefaultListModel, JLabel, JList, JPanel, JScrollPane, SwingConstants}
import dndonline.model.Campaign

final class CampaignListPanel(
    background: BufferedImage,
    campaigns: Seq[Campaign],
    onBack: () => Unit
) extends JPanel(new BorderLayout(0, 24)):

  setOpaque(false)

  private val title = new JLabel("Campañas disponibles", SwingConstants.CENTER)
  title.setForeground(Color.WHITE)
  title.setFont(title.getFont.deriveFont(Font.BOLD, 36f))
  title.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 20, 0, 20))

  private val campaignModel = new DefaultListModel[String]()
  campaigns.foreach(campaign => campaignModel.addElement(campaign.name))

  private val campaignList = new JList[String](campaignModel)
  campaignList.setFont(campaignList.getFont.deriveFont(20f))
  campaignList.setVisibleRowCount(8)
  campaignList.setFixedCellHeight(48)

  private val listContainer = new JPanel(new BorderLayout())
  listContainer.setOpaque(false)
  if campaigns.isEmpty then
    val emptyMessage = new JLabel("Todavía no hay campañas.", SwingConstants.CENTER)
    emptyMessage.setForeground(Color.WHITE)
    emptyMessage.setFont(emptyMessage.getFont.deriveFont(Font.PLAIN, 20f))
    listContainer.add(emptyMessage, BorderLayout.CENTER)
  else
    val scrollPane = new JScrollPane(campaignList)
    scrollPane.setBorder(javax.swing.BorderFactory.createEmptyBorder())
    listContainer.add(scrollPane, BorderLayout.CENTER)

  private val backButton = ButtonStyler.create("Volver al menú", centered = true, width = 260, height = 56, fontSize = 18f)
  backButton.addActionListener(_ => onBack())

  private val footer = new JPanel()
  footer.setOpaque(false)
  footer.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 26, 20))
  footer.add(backButton)

  add(title, BorderLayout.NORTH)
  add(listContainer, BorderLayout.CENTER)
  add(footer, BorderLayout.SOUTH)

  override protected def paintComponent(graphics: Graphics): Unit =
    super.paintComponent(graphics)
    val graphics2D = graphics.asInstanceOf[Graphics2D]
    BackgroundRenderer.fill(graphics2D, Assets.woodBackground(), getWidth, getHeight)
    BackgroundRenderer.drawCentered(graphics2D, background, getWidth, getHeight)
    graphics2D.setColor(new Color(0, 0, 0, 145))
    graphics2D.fillRect(0, 0, getWidth, getHeight)
