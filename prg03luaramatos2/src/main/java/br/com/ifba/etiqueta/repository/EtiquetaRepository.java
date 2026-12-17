package br.com.ifba.etiqueta.repository;

import br.com.ifba.etiqueta.entity.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {
    List<Etiqueta> findByUsuarioId(Long usuarioId);
}
