package br.com.ifba.usuario.service;

import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class UsuarioServiceRepositoryTest {

    @Test
    void naoDeveSalvarUsuarioComLoginJaCadastrado() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        UsuarioService service = new UsuarioService(repository);

        Usuario usuario = new Usuario(
                "Ana Silva", "12345678900", "ana", "123"
        );

        when(repository.existsByLogin("ana")).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.salvar(usuario)
        );

        verify(repository, never()).save(usuario);
    }
}