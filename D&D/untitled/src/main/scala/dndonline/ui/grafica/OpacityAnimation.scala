package dndonline.ui.grafica

final class OpacityAnimation(
    private val minAlpha: Int,
    private val maxAlpha: Int,
    private val periodMs: Double
):
  private val startTimeNanos = System.nanoTime()

  def alphaAt(nowNanos: Long): Int =
    val elapsedMs = (nowNanos - startTimeNanos) / 1000000.0
    val cyclePosition = (elapsedMs % periodMs) / periodMs
    val eased = 0.5 - 0.5 * math.cos(cyclePosition * math.Pi * 2.0)
    (minAlpha + (maxAlpha - minAlpha) * eased).toInt
