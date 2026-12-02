package br.com.astrosoft.framework.view.vaadin

import br.com.astrosoft.framework.model.printText.IPrinter
import br.com.astrosoft.framework.view.vaadin.helper.ITabPanel
import br.com.astrosoft.framework.view.vaadin.helper.UIThread
import br.com.astrosoft.framework.view.vaadin.helper.list
import br.com.astrosoft.framework.viewmodel.IViewUI
import br.com.astrosoft.produto.model.beans.Rota
import com.github.mvysny.karibudsl.v10.horizontalLayout
import com.github.mvysny.karibudsl.v10.isExpand
import com.github.mvysny.karibudsl.v10.progressBar
import com.vaadin.flow.component.UI
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.grid.GridVariant.*
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.orderedlayout.HorizontalLayout
import com.vaadin.flow.component.orderedlayout.VerticalLayout
import kotlin.reflect.KClass

abstract class TabPanelGrid<T : Any>(classGrid: KClass<T>) : ITabPanel {
  protected val gridPanel: Grid<T> = Grid(classGrid.java, false)
  protected abstract fun HorizontalLayout.toolBarConfig()
  protected abstract fun Grid<T>.gridPanel()
  private val progressIndeterminate = progressIndeterminate()
 
  private fun progressIndeterminate(): VerticalLayout {
    return VerticalLayout().apply {
      this.isVisible = false
      this.setWidthFull()
      alignItems = FlexComponent.Alignment.CENTER
      progressBar {
        this.width = "100%"
        isIndeterminate = true
        //this.element.style.set("--vaadin-progress-bar-height", "1rem")
      }
    }
  }
  
  fun loadingGrid() {
    progressIndeterminate.isVisible = true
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