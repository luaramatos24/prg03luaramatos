package infrastructure.dao;

import br.com.ifba.usuario.entity.Usuario;
import java.util.List;

public interface UsuarioIDao {

    void save(Usuario usuario);

    void update(Usuario usuario);

    void delete(Usuario usuario);

    Usuario findById(Long id);

    List<Usuario> findAll();

    Usuario findByLogin(String login);
}
