package br.com.ifba.gasto.repository;

import br.com.ifba.gasto.entity.Gasto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GastoRepository extends JpaRepository<Gasto, Long> {
    List<Gasto> findByUsuarioIdOrderByDataDesc(Long usuarioId);

    boolean existsByCategoriaId(Long categoriaId);
}
