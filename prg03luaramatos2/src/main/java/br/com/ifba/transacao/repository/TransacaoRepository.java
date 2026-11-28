package br.com.ifba.transacao.repository;

import br.com.ifba.transacao.entity.Transacao;
import br.com.ifba.transacao.enums.TipoTransacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    @Query("SELECT t FROM Transacao t "
            + "WHERE t.tipo = :tipo "
            + "AND t.valor >= :valorMinimo "
            + "ORDER BY t.valor DESC")
    List<Transacao> buscarPorTipoEValorMinimo(
            @Param("tipo") TipoTransacao tipo,
            @Param("valorMinimo") double valorMinimo
    );
}