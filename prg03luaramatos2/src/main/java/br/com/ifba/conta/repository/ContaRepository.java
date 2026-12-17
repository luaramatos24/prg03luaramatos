package br.com.ifba.conta.repository;

import br.com.ifba.conta.entity.Conta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContaRepository extends JpaRepository<Conta, Long> {
    List<Conta> findByTitularId(Long titularId);
}
