package br.com.ifba.gasto.controller;

import br.com.ifba.categoria.entity.Categoria;
import br.com.ifba.categoria.service.CategoriaService;
import br.com.ifba.conta.entity.Conta;
import br.com.ifba.etiqueta.entity.Etiqueta;
import br.com.ifba.gasto.entity.Gasto;
import br.com.ifba.gasto.service.GastoService;
import br.com.ifba.pagamento.entity.FormaPagamento;
import br.com.ifba.usuario.entity.Usuario;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class GastoController {
    private final GastoService gastoService;
    private final CategoriaService categoriaService;

    public void salvar(Gasto gasto) { gastoService.salvar(gasto); }

    public List<Gasto> listar(Usuario usuario) { return gastoService.listar(usuario.getId()); }

    public void excluir(Long id) { gastoService.excluir(id); }

    public BigDecimal total(List<Gasto> gastos) { return gastoService.total(gastos); }

    public Map<String, BigDecimal> totalPorCategoria(List<Gasto> gastos) {
        return gastoService.totalPorCategoria(gastos);
    }

    public List<FormaPagamento> formasPagamento() { return gastoService.formasPagamento(); }

    public Conta obterConta(Usuario usuario, String nome) { return gastoService.obterConta(usuario, nome); }

    public Set<Etiqueta> obterEtiquetas(Usuario usuario, String texto) {
        return gastoService.obterEtiquetas(usuario, texto);
    }

    public List<Categoria> listarCategorias(Usuario usuario) { return categoriaService.listar(usuario); }

    public void salvarCategoria(Categoria categoria) { categoriaService.salvar(categoria); }

    public void excluirCategoria(Categoria categoria) { categoriaService.excluir(categoria); }
}
