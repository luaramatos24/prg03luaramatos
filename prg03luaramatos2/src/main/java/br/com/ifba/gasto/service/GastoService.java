package br.com.ifba.gasto.service;

import br.com.ifba.conta.entity.Conta;
import br.com.ifba.conta.repository.ContaRepository;
import br.com.ifba.etiqueta.entity.Etiqueta;
import br.com.ifba.etiqueta.repository.EtiquetaRepository;
import br.com.ifba.gasto.entity.Gasto;
import br.com.ifba.gasto.repository.GastoRepository;
import br.com.ifba.pagamento.entity.FormaPagamento;
import br.com.ifba.pagamento.repository.FormaPagamentoRepository;
import br.com.ifba.usuario.entity.Usuario;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Regras de negócio dos gastos (RF01 a RF08). */
@Slf4j
@Service
@RequiredArgsConstructor
public class GastoService {
    private final GastoRepository gastoRepository;
    private final ContaRepository contaRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final FormaPagamentoRepository formaPagamentoRepository;

    public void salvar(Gasto gasto) {
        if (gasto.getDescricao() == null || gasto.getDescricao().isBlank()) {
            throw new IllegalArgumentException("Informe a descrição.");
        }
        if (gasto.getValor() == null || gasto.getValor().signum() <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
        if (gasto.getData() == null) {
            throw new IllegalArgumentException("Informe a data.");
        }
        if (gasto.getCategoria() == null) {
            throw new IllegalArgumentException("Escolha a categoria.");
        }
        gastoRepository.save(gasto);
        log.info("Gasto salvo: id {}", gasto.getId());
    }

    public List<Gasto> listar(Long usuarioId) {
        return gastoRepository.findByUsuarioIdOrderByDataDesc(usuarioId);
    }

    public void excluir(Long id) {
        gastoRepository.deleteById(id);
        log.info("Gasto excluído: id {}", id);
    }

    public BigDecimal total(List<Gasto> gastos) {
        return gastos.stream().map(Gasto::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, BigDecimal> totalPorCategoria(List<Gasto> gastos) {
        return gastos.stream().collect(Collectors.groupingBy(
                g -> g.getCategoria().getNome(),
                TreeMap::new,
                Collectors.reducing(BigDecimal.ZERO, Gasto::getValor, BigDecimal::add)));
    }

    public List<FormaPagamento> formasPagamento() {
        return formaPagamentoRepository.findAll();
    }

    /** Busca a conta do usuário pelo nome ou cria uma nova. */
    public Conta obterConta(Usuario usuario, String nome) {
        String nomeConta = nome == null || nome.isBlank() ? "Carteira" : nome.trim();
        return contaRepository.findByTitularId(usuario.getId()).stream()
                .filter(c -> c.getNome().equalsIgnoreCase(nomeConta))
                .findFirst()
                .orElseGet(() -> contaRepository.save(new Conta(usuario, nomeConta, 0)));
    }

    /** Converte "casa, urgente" em etiquetas, reaproveitando as existentes. */
    public Set<Etiqueta> obterEtiquetas(Usuario usuario, String texto) {
        List<Etiqueta> existentes = etiquetaRepository.findByUsuarioId(usuario.getId());
        Set<Etiqueta> resultado = new HashSet<>();
        for (String parte : texto.split(",")) {
            String nome = parte.trim().toLowerCase();
            if (nome.isEmpty()) {
                continue;
            }
            resultado.add(existentes.stream()
                    .filter(e -> e.getNome().equals(nome))
                    .findFirst()
                    .orElseGet(() -> {
                        Etiqueta nova = etiquetaRepository.save(new Etiqueta(nome, usuario));
                        existentes.add(nova);
                        return nova;
                    }));
        }
        return resultado;
    }
}
