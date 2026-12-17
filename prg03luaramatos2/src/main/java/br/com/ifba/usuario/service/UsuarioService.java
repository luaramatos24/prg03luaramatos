package br.com.ifba.usuario.service;

import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.repository.UsuarioRepository;
import infrastructure.dao.UsuarioIDao;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UsuarioService implements IUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioIDao usuarioDao;

    // Sobrecargas mantidas para os testes unitários e para compatibilidade com o DAO legado.
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioDao = null;
    }

    public UsuarioService(UsuarioIDao usuarioDao) {
        this.usuarioRepository = null;
        this.usuarioDao = usuarioDao;
    }

    @Override
    public void salvar(Usuario usuario) {
        log.info("Salvando usuário: {}", usuario.getLogin());
        try {
            if (usuarioRepository != null) {
                if (usuarioRepository.existsByLogin(usuario.getLogin())) {
                    log.warn("Tentativa de cadastro com login já existente: {}", usuario.getLogin());
                    throw new IllegalArgumentException("Login já cadastrado.");
                }
                usuarioRepository.save(usuario);
            } else {
                usuarioDao.save(usuario);
            }
            log.info("Usuário cadastrado: {}", usuario.getLogin());
        } catch (RuntimeException e) {
            log.error("Falha ao salvar usuário: {}", usuario.getLogin(), e);
            throw e;
        }
    }

    @Override
    public void atualizar(Usuario usuario) {
        if (usuarioRepository != null) {
            usuarioRepository.save(usuario);
        } else {
            usuarioDao.update(usuario);
        }
        log.info("Usuário atualizado: {}", usuario.getLogin());
    }

    @Override
    public void excluir(Long id) {
        if (usuarioRepository != null) {
            usuarioRepository.deleteById(id);
        } else {
            Usuario usuario = usuarioDao.findById(id);
            if (usuario != null) {
                usuarioDao.delete(usuario);
            }
        }
        log.info("Solicitada exclusão do usuário de id: {}", id);
    }

    @Override
    public Usuario buscarPorId(Long id) {
        if (usuarioRepository != null) {
            return usuarioRepository.findById(id).orElse(null);
        }
        return usuarioDao.findById(id);
    }

    @Override
    public List<Usuario> listarTodos() {
        if (usuarioRepository != null) {
            return usuarioRepository.findAll();
        }
        return usuarioDao.findAll();
    }

    @Override
    public Usuario buscarPorLogin(String login) {
        Usuario usuario = usuarioRepository != null
                ? usuarioRepository.findByLogin(login)
                : usuarioDao.findByLogin(login);

        if (usuario == null) {
            log.warn("Login inexistente: {}", login);
        } else {
            log.debug("Usuário localizado: {}", login);
        }
        return usuario;
    }

    @Override
    public boolean autenticar(String login, String senha) {
        Usuario usuario = buscarPorLogin(login);
        boolean autenticado = usuario != null && usuario.autenticar(login, senha);
        log.debug("Resultado da autenticação para {}: {}", login, autenticado);
        return autenticado;
    }
}
