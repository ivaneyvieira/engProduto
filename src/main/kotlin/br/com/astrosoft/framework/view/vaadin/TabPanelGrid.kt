package br.com.astrosoft.framework.view.vaadin

import br.com.astrosoft.framework.model.printText.IPrinter
import br.com.astrosoft.framework.view.vaadin.helper.ITabPanel
import br.com.astrosoft.framework.view.vaadin.helper.UIThread
import br.com.astrosoft.framework.view.vaadin.helper.list
import br.com.astrosoft.framework.viewmodel.IViewUI
import br.com.astrosoft.produto.model.beans.Rota
import com.github.mvysny.karibudsl.v10.horizontalLayout
import com.github.mvysny.karibudsl.v10.isExpand
import com.vaadin.flow.component.UI
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.grid.GridVariant.*
import com.vaadin.flow.component.orderedlayout.HorizontalLayout
import com.vaadin.flow.component.orderedlayout.VerticalLayout
import com.vaadin.flow.component.progressbar.ProgressBar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.time.delay
import java.time.Duration
import kotlin.reflect.KClass

abstract class TabPanelGrid<T : Any>(classGrid: KClass<T>) : ITabPanel {
  val scope = CoroutineScope(
    SupervisorJob() + Dispatchers.Default
  )
  protected val gridPanel: Grid<T> = Grid(classGrid.java, false)
  protected abstract fun HorizontalLayout.toolBarConfig()
  protected abstract fun Grid<T>.gridPanel()
  private val progressIndeterminate = progressIndeterminate()
  
  private fun progressIndeterminate(): ProgressBar {
    return ProgressBar().apply {
      this.isVisible = false
      this.setWidthFull()
      this.isIndeterminate = false
    }
  }

  private val ui = UI.getCurrent()
  
  fun loadingGrid() {
    progressIndeterminate.isVisible = true
    progressIndeterminate.isIndeterminate = false
    progressIndeterminate.value = 0.0
    scope.launch {
      var posicao = 0.00
      while(posicao <= 0.99) {
        posicao = progressIndeterminate.value
        val resto = 1.0 - posicao
        ui.access {
          progressIndeterminate.value = posicao + resto / 20
        }
        delay(Duration.ofMillis(150))
      }
      ui.access {
        progressIndeterminate.isIndeterminate = true
      }
    }
  }
  
  override fun createComponent() = VerticalLayout().apply {
    this.setSizeFull()
    isMargin = false
    isPadding = false
    
    add(progressIndeterminate)
    
    horizontalLayout {
      setWidthFull()
      toolBarConfig()
    }
    
    gridPanel.apply {
      isExpand = true
      isMultiSort = true
      addThemeVariants(LUMO_COMPACT, LUMO_ROW_STRIPES, LUMO_COLUMN_BORDERS)
      gridPanel()
    }
    addAndExpand(gridPanel)
  }
  
  fun updateGrid(itens: List<T>) {
    progressIndeterminate.isVisible = false
    gridPanel.emptyStateText = ""
    gridPanel.deselectAll()
    gridPanel.setItems(itens)
    gridPanel.recalculateColumnWidths()
  }
  
  fun listBeans() = gridPanel.list()
  
  fun itensSelecionados(): List<T> {
    val selecionados = gridPanel.selectedItems.toList()
    return listBeans().filter {
      selecionados.contains(it)
    }
  }
  
  override fun printerPreview(
      showPrinter: Boolean,
      rota: Rota?,
      loja: Int,
      showPrintBunton: Boolean,
      actionSave: ((SubWindowPrinter) -> Unit)?,
      printEvent: (impressora: String) -> Unit): IPrinter {
    val print = printerUser()
    return PrinterPreview(showPrinter, print, rota, loja, showPrintBunton, actionSave, printEvent)
  }
  
  open fun printerUser(): List<String> = emptyList()
  
  override fun execThread(block: () -> Unit) {
    UIThread(UI.getCurrent(), block).start()
  }
  
  override fun viewUI(): IViewUI {
    return VaadinViewUI()
  }
}

class VaadinViewUI : IViewUI {
  val ui = UI.getCurrent()
  
  override fun update(exec: () -> Unit) {
    ui.access {
      exec()
    }
  }
  
  override fun isAttached(): Boolean {
    return ui.isAttached
  }
}