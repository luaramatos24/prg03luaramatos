package br.com.ifba.gasto.service;

import br.com.ifba.categoria.entity.Categoria;
import br.com.ifba.conta.repository.ContaRepository;
import br.com.ifba.etiqueta.repository.EtiquetaRepository;
import br.com.ifba.gasto.entity.Gasto;
import br.com.ifba.gasto.repository.GastoRepository;
import br.com.ifba.pagamento.repository.FormaPagamentoRepository;
import br.com.ifba.usuario.entity.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GastoServiceTest {
    private final GastoRepository repository = mock(GastoRepository.class);
    private final GastoService service = new GastoService(repository, mock(ContaRepository.class),
            mock(EtiquetaRepository.class), mock(FormaPagamentoRepository.class));

    private Gasto gasto(String valor, String nomeCategoria) {
        Gasto g = new Gasto();
        g.setDescricao("Teste");
        g.setValor(new BigDecimal(valor));
        g.setData(LocalDate.of(2026, 12, 1));
        g.setCategoria(new Categoria(nomeCategoria, new Usuario("Ana", "111", "ana", "123")));
        return g;
    }

    @Test
    void deveSalvarGastoValido() {
        Gasto g = gasto("10.00", "Lazer");
        service.salvar(g);
        verify(repository).save(g);
    }

    @Test
    void naoDeveSalvarValorZerado() {
        assertThrows(IllegalArgumentException.class, () -> service.salvar(gasto("0", "Lazer")));
        verifyNoInteractions(repository);
    }

    @Test
    void deveSomarOTotalEPorCategoria() {
        List<Gasto> gastos = List.of(gasto("10.50", "Lazer"), gasto("4.50", "Lazer"), gasto("5.00", "Transporte"));
        assertEquals(new BigDecimal("20.00"), service.total(gastos));
        assertEquals(new BigDecimal("15.00"), service.totalPorCategoria(gastos).get("Lazer"));
    }
}
