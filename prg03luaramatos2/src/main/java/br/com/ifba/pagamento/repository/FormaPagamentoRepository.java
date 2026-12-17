package br.com.ifba.pagamento.repository;

import br.com.ifba.pagamento.entity.FormaPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormaPagamentoRepository extends JpaRepository<FormaPagamento, Long> {

}
