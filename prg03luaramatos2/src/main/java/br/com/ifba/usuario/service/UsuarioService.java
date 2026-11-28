package br.com.ifba.usuario.service;

import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.repository.UsuarioRepository;
import infrastructure.dao.UsuarioIDao;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService implements IUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioIDao usuarioDao;

    @Autowired
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioDao = null;
    }

    public UsuarioService(UsuarioIDao usuarioDao) {
        this.usuarioDao = usuarioDao;
        this.usuarioRepository = null;
    }

    @Override
    public void salvar(Usuario usuario) {
        if (usuarioRepository != null) {
            if (usuarioRepository.existsByLogin(usuario.getLogin())) {
                throw new IllegalArgumentException("Login já cadastrado.");
            }
            usuarioRepository.save(usuario);
        } else {
            usuarioDao.save(usuario);
        }
    }

    @Override
    public void atualizar(Usuario usuario) {
        if (usuarioRepository != null) {
            usuarioRepository.save(usuario);
        } else {
            usuarioDao.update(usuario);
        }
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
        if (usuarioRepository != null) {
            return usuarioRepository.findByLogin(login);
        }
        return usuarioDao.findByLogin(login);
    }

    @Override
    public boolean autenticar(String login, String senha) {
        Usuario usuario = buscarPorLogin(login);
        return usuario != null && usuario.autenticar(login, senha);
    }
}