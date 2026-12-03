package br.com.astrosoft.produto.viewmodel.produto

import br.com.astrosoft.framework.view.config.AppConfig
import br.com.astrosoft.framework.view.vaadin.helper.DialogHelper
import br.com.astrosoft.framework.viewmodel.ITabView
import br.com.astrosoft.framework.viewmodel.fail
import br.com.astrosoft.produto.model.beans.*
import br.com.astrosoft.produto.model.planilha.PlanilhaProdutoSaldo
import br.com.astrosoft.produto.model.printText.PrintProdutos
import kotlinx.coroutines.*

class TabProdutoGradeViewModel(val viewModel: ProdutoViewModel) {
  val scope = CoroutineScope(
    SupervisorJob() + Dispatchers.Default
  )
  
  var job: Job? = null
  
  fun findLoja(storeno: Int): Loja? {
    val lojas = Loja.allLojas()
    return lojas.firstOrNull { it.no == storeno }
  }
  
  fun findAllLojas(): List<Loja> {
    return Loja.allLojas()
  }
  
  fun updateView() = viewModel.exec {
    job?.cancel()
    
    val viewUI = subView.viewUI()
    val filtro = subView.filtro()
    job = scope.launch {
      try {
        viewUI.update {
          subView.loadingGrid()
        }
        val produtos = withContext(Dispatchers.IO) {
          ProdutoSaldo.findProdutoSaldo(filtro)
        }
        ensureActive()
        val currentJob = coroutineContext[Job]
        viewUI.update {
          if (job === currentJob && viewUI.isAttached()) {
            subView.updateProdutos(produtos)
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        fail(e.message ?: "Erro ao consultar produtos")
      }
    }
  }
  
  fun geraPlanilha(produtos: List<ProdutoSaldo>): ByteArray {
    val planilha = PlanilhaProdutoSaldo()
    return planilha.write(produtos)
  }
  
  fun imprimeProdutos() = viewModel.exec {
    val produtos = subView.produtosSelecionados()
    if (produtos.isEmpty()) {
      fail("Nenhum produto selecionado")
    }
    val filtro = subView.filtro()
    
    val report = PrintProdutos(filtro)
    
    report.print(
      dados = produtos, printer = subView.printerPreview(loja = 0)
    )
  }
  
  fun cadastraValidade() = viewModel.exec {
    val itens = subView.produtosSelecionados()
    val user = AppConfig.userLogin() as? UserSaci
    
    if (itens.isEmpty()) {
      fail("Nenhum produto selecionado")
    }
    
    val tipoValidade = 2
    val tempoValidade = itens.firstOrNull()?.mesesGarantia ?: 0
    
    subView.openValidade(tipoValidade, tempoValidade) { validade: ValidadeSaci ->
      if (validade.isErro() && user?.admin != true) {
        DialogHelper.showError("Os dados fornecidos para a validade estão incorretos:\n${validade.msgErro()}")
      } else {
        itens.forEach { item ->
          validade.prdno = item.prdno
          validade.save()
        }
        updateView()
      }
    }
  }
  
  fun ativaGrade() {
    subView.produtosSelecionados().forEach { prd ->
      prd.gradeInativa = false
      prd.salva()
    }
    updateView()
  }
  
  fun inativaGrade() {
    viewModel.view.showQuestion("Confirma Inativar Grade") {
      subView.produtosSelecionados().forEach { prd ->
        prd.gradeInativa = true
        prd.salva()
      }
      updateView()
    }
  }
  
  val subView
    get() = viewModel.view.tabProdutoGrade
}

interface ITabProdutoGrade : ITabView {
  fun filtro(): FiltroProdutoSaldo
  fun updateProdutos(produtos: List<ProdutoSaldo>)
  fun loadingGrid()
  fun produtosSelecionados(): List<ProdutoSaldo>
  fun openValidade(tipoValidade: Int, tempoValidade: Int, block: (ValidadeSaci) -> Unit)
}