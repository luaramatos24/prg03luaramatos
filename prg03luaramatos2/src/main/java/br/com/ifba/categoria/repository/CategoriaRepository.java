package br.com.ifba.categoria.repository;

import br.com.ifba.categoria.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByUsuarioIdOrderByNome(Long usuarioId);
}
