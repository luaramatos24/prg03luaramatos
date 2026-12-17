package br.com.ifba.categoria.service;

import br.com.ifba.categoria.entity.Categoria;
import br.com.ifba.categoria.repository.CategoriaRepository;
import br.com.ifba.gasto.repository.GastoRepository;
import br.com.ifba.usuario.entity.Usuario;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoriaService {
    private static final List<String> PADRAO = List.of("Alimentação", "Transporte", "Lazer", "Outras");

    private final CategoriaRepository categoriaRepository;
    private final GastoRepository gastoRepository;

    /** Lista as categorias do usuário, criando as padrão no primeiro acesso. */
    public List<Categoria> listar(Usuario usuario) {
        List<Categoria> categorias = categoriaRepository.findByUsuarioIdOrderByNome(usuario.getId());
        if (categorias.isEmpty()) {
            PADRAO.forEach(nome -> categoriaRepository.save(new Categoria(nome, usuario)));
            categorias = categoriaRepository.findByUsuarioIdOrderByNome(usuario.getId());
        }
        return categorias;
    }

    public void salvar(Categoria categoria) {
        String nome = categoria.getNome() == null ? "" : categoria.getNome().trim();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Informe o nome da categoria.");
        }
        boolean repetida = categoriaRepository.findByUsuarioIdOrderByNome(categoria.getUsuario().getId())
                .stream()
                .anyMatch(c -> c.getNome().equalsIgnoreCase(nome) && !c.getId().equals(categoria.getId()));
        if (repetida) {
            throw new IllegalArgumentException("Essa categoria já existe.");
        }
        categoria.setNome(nome);
        categoriaRepository.save(categoria);
        log.info("Categoria salva: {}", nome);
    }

    public void excluir(Categoria categoria) {
        if (gastoRepository.existsByCategoriaId(categoria.getId())) {
            throw new IllegalArgumentException("Há gastos nessa categoria. Altere-os antes de excluir.");
        }
        categoriaRepository.delete(categoria);
        log.info("Categoria excluída: {}", categoria.getId());
    }
}
