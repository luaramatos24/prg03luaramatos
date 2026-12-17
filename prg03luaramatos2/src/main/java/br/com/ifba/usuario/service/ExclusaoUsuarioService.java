package br.com.ifba.usuario.service;

import br.com.ifba.categoria.repository.CategoriaRepository;
import br.com.ifba.conta.repository.ContaRepository;
import br.com.ifba.etiqueta.repository.EtiquetaRepository;
import br.com.ifba.gasto.repository.GastoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Exclui o usuário junto com os dados que pertencem a ele. */
@Service
@RequiredArgsConstructor
public class ExclusaoUsuarioService {
    private final GastoRepository gastoRepository;
    private final CategoriaRepository categoriaRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final ContaRepository contaRepository;
    private final IUsuarioService usuarioService;

    @Transactional
    public void excluir(Long id) {
        gastoRepository.deleteAll(gastoRepository.findByUsuarioIdOrderByDataDesc(id));
        categoriaRepository.deleteAll(categoriaRepository.findByUsuarioIdOrderByNome(id));
        etiquetaRepository.deleteAll(etiquetaRepository.findByUsuarioId(id));
        contaRepository.deleteAll(contaRepository.findByTitularId(id));
        usuarioService.excluir(id);
    }
}
