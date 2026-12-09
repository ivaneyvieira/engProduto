package br.com.astrosoft.framework.model.planilha

import org.apache.poi.ss.usermodel.HorizontalAlignment

fun interface ProduceValue<B, T : Any?> {
  fun value(bean: B): T
}

data class Column<B, T : Any?>(
    val header: String,
    val pattern: String?,
    val alignmentH: EAlignment?,
    val width: Int?,
    val wrapText: Boolean,
    val hasTotal: Boolean,
    val property: ProduceValue<B, T>) {
  val width256: Int? = width?.let { it * 256 }
}

enum class EAlignment(val haling: HorizontalAlignment) {
  CENTER(HorizontalAlignment.CENTER),
  LEFT(HorizontalAlignment.LEFT),
  RIGHT(HorizontalAlignment.RIGHT),
  FILL(HorizontalAlignment.FILL),
  JUSTIFY(HorizontalAlignment.JUSTIFY),
  GENERAL(HorizontalAlignment.GENERAL)
}