package br.com.astrosoft.produto.viewmodel.precificacao

open class TabCalculadoraViewModel(viewModel: PrecificacaoViewModel) : TabPrecificacaoAbstractViewModel(viewModel) {
  override val subView
    get() = viewModel.view.tabPrecificacaoViewModel
}

