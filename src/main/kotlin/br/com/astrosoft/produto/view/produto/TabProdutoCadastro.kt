package br.com.astrosoft.produto.view.produto

import br.com.astrosoft.framework.view.config.AppConfig
import br.com.astrosoft.framework.view.vaadin.TabPanelGrid
import br.com.astrosoft.framework.view.vaadin.center
import br.com.astrosoft.framework.view.vaadin.helper.*
import br.com.astrosoft.framework.view.vaadin.helper.DialogHelper.showQuestion
import br.com.astrosoft.produto.model.beans.*
import br.com.astrosoft.produto.model.planilha.PlanilhaCadastro
import br.com.astrosoft.produto.viewmodel.produto.ITabProdutoCadastro
import br.com.astrosoft.produto.viewmodel.produto.TabProdutoCadastroViewModel
import com.github.mvysny.karibudsl.v10.*
import com.vaadin.flow.component.HasComponents
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.icon.VaadinIcon
import com.vaadin.flow.component.orderedlayout.HorizontalLayout
import com.vaadin.flow.component.select.Select
import com.vaadin.flow.component.textfield.IntegerField
import com.vaadin.flow.component.textfield.TextField
import com.vaadin.flow.component.textfield.TextFieldVariant
import com.vaadin.flow.data.value.ValueChangeMode
import org.vaadin.stefan.LazyDownloadButton
import java.io.ByteArrayInputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class TabProdutoCadastro(val viewModel: TabProdutoCadastroViewModel) :
    TabPanelGrid<ProdutoCadastro>(ProdutoCadastro::class), ITabProdutoCadastro {
  private lateinit var edtPesquisa: TextField
  private lateinit var edtProduto: TextField
  private lateinit var edtFornecedor: IntegerField
  private lateinit var edtTributo: TextField
  private lateinit var edtRotulo: TextField
  private lateinit var edtTipo: IntegerField
  private lateinit var edtCl: IntegerField
  private lateinit var cmbCartacer: Select<ECaracter>
  private lateinit var cmbLetraDup: Select<ELetraDup>
  private lateinit var cmbValidade: Select<EValidade>
  private lateinit var cmbConsumo: Select<EConsumo>
  
  private lateinit var cmbTipoValidade: Select<ETipoValidade>
  private lateinit var cmbRegistroValidade: Select<ERegistroValidade>
  private lateinit var edtValidade: IntegerField
  
  override fun HorizontalLayout.toolBarConfig() {
    verticalLayout {
      this.isSpacing = false
      this.isPadding = false
      this.isMargin = false
      
      horizontalLayout {
        this.isPadding = false
        this.isMargin = false
        edtPesquisa = textField("Pesquisa") {
          this.width = "6rem"
          this.isClearButtonVisible = true
          valueChangeMode = ValueChangeMode.LAZY
          this.valueChangeTimeout = 1500
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        
        edtProduto = textField("Produto") {
          this.width = "5rem"
          this.isClearButtonVisible = true
          valueChangeMode = ValueChangeMode.LAZY
          this.valueChangeTimeout = 1500
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        
        edtFornecedor = integerField("Fornecedor") {
          this.width = "6rem"
          this.isClearButtonVisible = true
          valueChangeMode = ValueChangeMode.LAZY
          this.valueChangeTimeout = 1500
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        edtTributo = textField("Tributo") {
          this.width = "6rem"
          this.isClearButtonVisible = true
          valueChangeMode = ValueChangeMode.LAZY
          this.valueChangeTimeout = 1500
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        edtRotulo = textField("Rotulo") {
          this.width = "6rem"
          this.isClearButtonVisible = true
          valueChangeMode = ValueChangeMode.LAZY
          this.valueChangeTimeout = 1500
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        edtTipo = integerField("Tipo") {
          this.width = "6rem"
          this.isClearButtonVisible = true
          valueChangeMode = ValueChangeMode.LAZY
          this.valueChangeTimeout = 1500
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        edtCl = integerField("C Lucro") {
          this.width = "6rem"
          this.isClearButtonVisible = true
          valueChangeMode = ValueChangeMode.LAZY
          this.valueChangeTimeout = 1500
          addValueChangeListener {
            viewModel.updateView()
          }
        }
      }
      
      horizontalLayout {
        cmbCartacer = select("Caracter") {
          this.width = "6rem"
          this.setItems(ECaracter.entries)
          this.setItemLabelGenerator { item ->
            item.descricao
          }
          this.value = ECaracter.TODOS
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        cmbConsumo = select("Consumo") {
          this.width = "6rem"
          this.setItems(EConsumo.entries)
          this.setItemLabelGenerator { item ->
            item.descricao
          }
          this.value = EConsumo.TODOS
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        
        cmbLetraDup = select("Letra Dup") {
          this.width = "6rem"
          this.setItems(ELetraDup.entries)
          this.setItemLabelGenerator { item ->
            item.descricao
          }
          this.value = ELetraDup.TODOS
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        
        button("Mudar") {
          onClick {
            val itens = itensSelecionados()
            if (itens.isEmpty()) {
              DialogHelper.showError("Nenhum item selecionado")
            } else {
              val bean = itens.agrupa()
              val dialog = DialogCadastro(viewModel = viewModel, bean = bean)
              dialog.open()
            }
          }
        }
        
        downloadExcel(PlanilhaCadastro())
      }
      
      horizontalLayout {
        cmbValidade = select("Validade") {
          this.width = "6rem"
          this.setItems(EValidade.entries)
          this.setItemLabelGenerator { item ->
            item.descricao
          }
          this.value = EValidade.Todas
          addValueChangeListener {
            viewModel.updateView()
          }
        }
        
        cmbTipoValidade = select("Tipo") {
          this.width = "6rem"
          this.setItems(ETipoValidade.entries)
          this.value = ETipoValidade.MES
          this.setItemLabelGenerator {
            it.descricao
          }
        }
        cmbRegistroValidade = select("Salva") {
          this.width = "8rem"
          this.setItems(ERegistroValidade.entries)
          this.value = ERegistroValidade.CADASTRO
          this.setItemLabelGenerator {
            it.descricao
          }
        }
        edtValidade = integerField("Validade") {
          this.width = "5rem"
          this.addThemeVariants(TextFieldVariant.LUMO_ALIGN_RIGHT)
        }
        button("Modifica") {
          icon = VaadinIcon.PLUS_CIRCLE.create()
          onClick {
            showQuestion("Confirma o processamento?") {
              viewModel.modificaValidade()
            }
          }
        }
      }
    }
  }
  
  override fun Grid<ProdutoCadastro>.gridPanel() {
    this.addClassName("styling")
    selectionMode = Grid.SelectionMode.MULTI
    this.addColumnSeq("Seq", width = "50px")
    columnGrid(ProdutoCadastro::codigo, header = "Cód", width = "80px").right()
    columnGrid(ProdutoCadastro::descricao, header = "Descrição").expand()
    columnGrid(ProdutoCadastro::unidade, header = "Un")
    columnGrid(ProdutoCadastro::convEnt, header = "Conv Ent")
    columnGrid(ProdutoCadastro::rotulo, header = "Rotulo")
    columnGrid(ProdutoCadastro::tributacao, header = "Trib").center()
    columnGrid(ProdutoCadastro::forn, header = "Forn")
    columnGrid(ProdutoCadastro::abrev, header = "Abrev")
    columnGrid(ProdutoCadastro::ncm, header = "NCM").right()
    columnGrid(ProdutoCadastro::tipo, header = "Tipo")
    columnGrid(ProdutoCadastro::clno, header = "CL", width = "80px")
    columnGrid(ProdutoCadastro::refForn, header = "Ref Forn", width = "150px").right()
    columnGrid(ProdutoCadastro::pesoBruto, header = "P.Bruto")
    columnGrid(ProdutoCadastro::uGar, header = "U.Gar")
    columnGrid(ProdutoCadastro::tGar, header = "T.Gar")
    columnGrid(ProdutoCadastro::validadeDesc, header = "Val Desc")
    columnGrid(ProdutoCadastro::emb, header = "Emb")
    columnGrid(ProdutoCadastro::foraLinha, header = "F.Linha")
    columnGrid(ProdutoCadastro::saldo, header = "Saldo", width = "80px").right()
    columnGrid(ProdutoCadastro::configSt, header = "Conf St")
  }
  
  override fun filtro(): FiltroProdutoCadastro {
    return FiltroProdutoCadastro(
      pesquisa = edtPesquisa.value ?: "",
      codigo = edtProduto.value ?: "",
      vendno = edtFornecedor.value ?: 0,
      taxno = edtTributo.value ?: "",
      rotulo = edtRotulo.value ?: "",
      typeno = edtTipo.value ?: 0,
      clno = edtCl.value ?: 0,
      caracter = cmbCartacer.value ?: ECaracter.TODOS,
      letraDup = cmbLetraDup.value ?: ELetraDup.TODOS,
      validade = cmbValidade.value ?: EValidade.Todas,
      consumo = cmbConsumo.value ?: EConsumo.TODOS,
    )
  }
  
  override fun updateProdutos(produtos: List<ProdutoCadastro>) {
    updateGrid(produtos)
  }
  
  override fun produtosSelecionados(): List<ProdutoCadastro> {
    return itensSelecionados()
  }
  
  override fun infoModifica(): InfoModifica {
    return InfoModifica(
      tipo = cmbTipoValidade.value,
      validade = edtValidade.value ?: 0,
      registro = cmbRegistroValidade.value
    )
  }
  
  override fun isAuthorized(): Boolean {
    val username = AppConfig.userLogin() as? UserSaci
    return username?.produtoCadastro == true
  }
  
  override val label: String
    get() = "Cadastro"
  
  override fun updateComponent() {
    viewModel.updateView()
  }
  
  override fun printerUser(): List<String> {
    val user = AppConfig.userLogin() as? UserSaci
    return user?.impressoraProduto.orEmpty().toList()
  }
  
  private fun filename(): String {
    val sdf = DateTimeFormatter.ofPattern("yyMMddHHmmss")
    val textTime = LocalDateTime.now().format(sdf)
    return "cadastro$textTime.xlsx"
  }
  
  private fun HasComponents.downloadExcel(planilha: PlanilhaCadastro) {
    val button = LazyDownloadButton(VaadinIcon.TABLE.create(), { filename() }, {
      val bytes = planilha.write(itensSelecionados())
      ByteArrayInputStream(bytes)
    })
    button.text = "Planilha"
    button.addThemeVariants(ButtonVariant.LUMO_SMALL)
    add(button)
  }
}

private fun List<ProdutoCadastro>.agrupa(): ProdutoCadastro {
  val bean = ProdutoCadastro()
  bean.forn = this.distinctBy { it.forn }.let {
    if (it.size == 1) {
      it.firstOrNull()?.forn
    } else {
      null
    }
  }
  bean.tipo = this.distinctBy { it.tipo }.let {
    if (it.size == 1) {
      it.firstOrNull()?.tipo
    } else {
      null
    }
  }
  bean.clno = this.distinctBy { it.clno }.let {
    if (it.size == 1) {
      it.firstOrNull()?.clno
    } else {
      null
    }
  }
  bean.ncm = this.distinctBy { it.ncm }.let {
    if (it.size == 1) {
      it.firstOrNull()?.ncm
    } else {
      null
    }
  }
  bean.rotulo = this.distinctBy { it.rotulo }.let {
    if (it.size == 1) {
      it.firstOrNull()?.rotulo
    } else {
      null
    }
  }
  bean.tributacao = this.distinctBy { it.tributacao }.let {
    if (it.size == 1) {
      it.firstOrNull()?.tributacao
    } else {
      null
    }
  }
  return bean
}
