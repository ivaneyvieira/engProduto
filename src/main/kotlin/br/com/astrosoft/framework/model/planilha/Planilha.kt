package br.com.astrosoft.framework.model.planilha

import org.apache.poi.ss.usermodel.*
import org.apache.poi.ss.util.CellReference
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFSheet
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*
import kotlin.reflect.KProperty1

open class Planilha<B>(private val sheatName: String) {
  protected var headerStyle: XSSFCellStyle? = null
  protected var bottonStyle: XSSFCellStyle? = null
  protected val columns: MutableList<Column<B, *>> = mutableListOf()
  var styleHeader: StyleCell = StyleCell(pattern = null, alignmentH = null, wrapText = false)
  
  data class StyleCell(val pattern: String?, val alignmentH: EAlignment?, val wrapText: Boolean)
  
  private val mapStyles = mutableMapOf<StyleCell, CellStyle>()
  
  private fun Workbook.createStyle(pattern: String?, alignmentH: EAlignment?, wrapText: Boolean): CellStyle {
    val styleCell = StyleCell(pattern = pattern, alignmentH = alignmentH, wrapText)
    return mapStyles.getOrPut(styleCell) {
      val style = this.createCellStyle()
      if (styleCell.pattern != null) {
        style.dataFormat = this.creationHelper.createDataFormat().getFormat(styleCell.pattern)
      }
      if (styleCell.alignmentH != null) {
        style.alignment = styleCell.alignmentH.haling
      }
      style.wrapText = styleCell.wrapText
      style
    }
  }
  
  @JvmName("campoString")
  fun columnSheet(
      property: KProperty1<B, String?>, header: String,
      alignmentH: EAlignment? = null,
      width: Int? = null,
      wrapText: Boolean = false,
      hasTotal: Boolean = false,
  ) {
    val campo = Column<B, String>(
      header = header, pattern = null, alignmentH = alignmentH, width = width, wrapText = wrapText, hasTotal = hasTotal
    ) {
      property.get(it) ?: ""
    }
    columns.add(campo)
  }
  
  @JvmName("campoInt")
  fun columnSheet(
      property: KProperty1<B, Int?>,
      header: String,
      pattern: String? = "#,##0",
      alignmentH: EAlignment? = null,
      width: Int? = null,
      wrapText: Boolean = false,
      hasTotal: Boolean = false,
  ) {
    val campo = Column<B, Int>(
      header = header, pattern = pattern, alignmentH = alignmentH, width = width, wrapText, hasTotal = hasTotal
    ) {
      property.get(it) ?: 0
    }
    columns.add(campo)
  }
  
  @JvmName("campoDouble")
  fun columnSheet(
      property: KProperty1<B, Double?>,
      header: String,
      pattern: String? = "#,##0.00",
      alignmentH: EAlignment? = null,
      width: Int? = null,
      wrapText: Boolean = false,
      hasTotal: Boolean = false,
  ) {
    val campo = Column<B, Double>(
      header = header, pattern = pattern, alignmentH = alignmentH, width = width, wrapText, hasTotal = hasTotal
    ) {
      property.get(it) ?: 0.00
    }
    columns.add(campo)
  }
  
  @JvmName("campoDate")
  fun columnSheet(
      property: KProperty1<B, Date?>, header: String, pattern: String? = "dd/mm/yyyy",
      alignmentH: EAlignment? = null,
      width: Int? = null,
      wrapText: Boolean = false,
      hasTotal: Boolean = false,
  ) {
    val campo = Column<B, Date?>(
      header = header, pattern = pattern, alignmentH = alignmentH, width = width, wrapText, hasTotal = hasTotal
    ) {
      property.get(it)
    }
    columns.add(campo)
  }
  
  @JvmName("campoLocalDate")
  fun columnSheet(
      property: KProperty1<B, LocalDate?>, header: String, pattern: String? = "dd/mm/yyyy",
      alignmentH: EAlignment? = null,
      width: Int? = null,
      wrapText: Boolean = false,
      hasTotal: Boolean = false,
  ) {
    val campo = Column<B, LocalDate?>(
      header = header, pattern = pattern, alignmentH = alignmentH, width = width, wrapText, hasTotal = hasTotal
    ) {
      property.get(it)
    }
    columns.add(campo)
  }
  
  @JvmName("campoLocalTime")
  fun columnSheet(
      property: KProperty1<B, LocalTime?>, header: String, pattern: String? = "hh:MM",
      alignmentH: EAlignment? = null,
      width: Int? = null,
      wrapText: Boolean = false,
      hasTotal: Boolean = false,
  ) {
    val campo = Column<B, LocalTime?>(
      header = header, pattern = pattern, alignmentH = alignmentH, width = width, wrapText, hasTotal = hasTotal
    ) {
      property.get(it)
    }
    columns.add(campo)
  }
  
  private fun Sheet.row(bean: B) {
    val row = this.createRow(this.physicalNumberOfRows)
    
    columns.forEachIndexed { index, column ->
      val cellValue = column.property.value(bean)
      
      row.createCell(index).apply {
        when (cellValue) {
          is String        -> {
            this.cellStyle = workbook.createStyle("#,##0", column.alignmentH, column.wrapText)
            setCellValue(cellValue)
          }
          
          is Int           -> {
            this.cellStyle = workbook.createStyle("#,##0", column.alignmentH, column.wrapText)
            this.setCellValue(cellValue.toDouble())
          }
          
          is Number        -> {
            this.cellStyle = workbook.createStyle("#,##0.00", column.alignmentH, column.wrapText)
            this.setCellValue(cellValue.toDouble())
          }
          
          is Date          -> {
            this.cellStyle = workbook.createStyle("dd/mm/yyyy", column.alignmentH, column.wrapText)
            this.setCellValue(cellValue)
          }
          
          is LocalDate     -> {
            this.cellStyle = workbook.createStyle("dd/mm/yyyy", column.alignmentH, column.wrapText)
            this.setCellValue(cellValue)
          }
          
          is LocalDateTime -> {
            this.cellStyle = workbook.createStyle("hh:MM", column.alignmentH, column.wrapText)
            this.setCellValue(cellValue)
          }
          
          else             -> {
            this.cellStyle = workbook.createStyle(
              pattern = null, alignmentH = column.alignmentH, wrapText = column.wrapText
            )
            if (cellValue != null) setCellValue(cellValue.toString())
            else setCellValue("")
          }
        }
      }
    }
  }
  
  fun write(listBean: List<B>): ByteArray {
    val wb = XSSFWorkbook()
    headerStyle = wb.createCellStyle().apply {
      if (styleHeader.pattern != null) {
        this.dataFormat = wb.createDataFormat().getFormat(styleHeader.pattern)
      }
      this.wrapText = styleHeader.wrapText
      this.alignment = styleHeader.alignmentH?.haling ?: HorizontalAlignment.CENTER
      this.fillForegroundColor = IndexedColors.GREY_25_PERCENT.index
      this.fillPattern = FillPatternType.SOLID_FOREGROUND
      this.verticalAlignment = VerticalAlignment.TOP
      this.borderTop = BorderStyle.THIN
      this.borderBottom = BorderStyle.THIN
      this.borderLeft = BorderStyle.THIN
      this.borderRight = BorderStyle.THIN
      setFont(wb.createFont().apply {
        bold = true
      })
    }
    
    bottonStyle = wb.createCellStyle().apply {
      this.alignment = HorizontalAlignment.RIGHT
      this.borderTop = BorderStyle.THIN
      this.borderBottom = BorderStyle.THIN
      this.borderLeft = BorderStyle.THIN
      this.borderRight = BorderStyle.THIN
      setFont(wb.createFont().apply {
        bold = true
      })
    }
    
    val stNotas = wb.createSheet(sheatName).apply {
      this.beforeWrite()
      val headerRow = this.createRow(this.physicalNumberOfRows)
      val headers = columns.map { it.header }
      headers.forEachIndexed { index, header ->
        headerRow.createCell(index).apply {
          setCellValue(header)
          cellStyle = headerStyle
        }
      }
      
      val listTotal = listBean.size
      
      listBean.forEachIndexed { index, bean ->
        println("planilha $index/$listTotal")
        row(bean)
      }
      
      val hasTotal = columns.any { it.hasTotal }
      if (hasTotal) {
        val lastRow = lastRowNum
        val totalRow = createRow(lastRow + 1)
        totalRow.createCell(0).apply {
          setCellValue("TOTAIS")
          
          cellStyle = wb.createCellStyle().apply {
            this.cloneStyleFrom(bottonStyle)
            this.alignment = HorizontalAlignment.LEFT
          }
        }
        
        columns.forEachIndexed { index, column ->
          if (column.hasTotal) {
            totalRow.createCell(index).apply {
              val letraColuna = CellReference.convertNumToColString(index)
              cellFormula = "SUM(${letraColuna}2:$$letraColuna${totalRow.rowNum - 1})"
              cellStyle = bottonStyle.apply {
                this?.dataFormat = wb.creationHelper.createDataFormat().getFormat(column.pattern)
                this?.alignment = column.alignmentH?.haling ?: HorizontalAlignment.RIGHT
              }
            }
          }
        }
        
      }
    }
    
    columns.forEachIndexed { index, col ->
      val with256 = col.width256
      if (with256 != null) {
        stNotas.setColumnWidth(index, with256)
      } else {
        stNotas.autoSizeColumn(index)
      }
    }
    
    val outBytes = ByteArrayOutputStream()
    wb.write(outBytes)
    return outBytes.toByteArray()
  }
  
  protected open fun XSSFSheet.beforeWrite() {
  }
}



