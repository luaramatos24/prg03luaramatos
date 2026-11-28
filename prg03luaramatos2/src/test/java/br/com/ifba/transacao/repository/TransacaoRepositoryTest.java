package br.com.ifba.transacao.repository;

import br.com.ifba.transacao.entity.Transacao;
import br.com.ifba.transacao.enums.TipoTransacao;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
@ContextConfiguration(classes = br.com.ifba.prg03luaramatos2.ProjetoApplication.class)
@EntityScan(basePackageClasses = Transacao.class)
@EnableJpaRepositories(basePackages = "br.com.ifba.transacao.repository")
public class TransacaoRepositoryTest {

    @Autowired
    private TransacaoRepository repository;

    @Test
    void deveBuscarTransacoesPorTipoEValorMinimoOrdenadasPorValor() {
        repository.save(new Transacao(100.0, "25/11/2026", TipoTransacao.RECEITA));
        repository.save(new Transacao(300.0, "25/11/2026", TipoTransacao.RECEITA));
        repository.save(new Transacao(200.0, "25/11/2026", TipoTransacao.DESPESA));

        List<Transacao> resultado = repository.buscarPorTipoEValorMinimo(
                TipoTransacao.RECEITA, 100.0
        );

        assertEquals(2, resultado.size());
        assertEquals(300.0, resultado.get(0).getValor());
        assertEquals(100.0, resultado.get(1).getValor());
    }
}