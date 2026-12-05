package nexus_api.validator;

import lombok.RequiredArgsConstructor;
import nexus_api.exception.RecursoDuplicadoException;
import nexus_api.model.Usuario;
import nexus_api.repository.UsuarioRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsuarioValidator {

    private final UsuarioRepository usuarioRepository;

    public void validarCadastroExistente(Usuario usuario){

        if(usuarioRepository.existsByEmail(usuario.getEmail())){
            throw new RecursoDuplicadoException("Email já cadastrado!");
        }

        if(usuarioRepository.existsByCpf(usuario.getCpf())){
            throw new RecursoDuplicadoException("Cpf já cadastrado!");
        }
    }
}
