package nexus_api.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import nexus_api.dto.usuario.UsuarioRequest;
import nexus_api.dto.usuario.UsuarioResponse;
import nexus_api.model.Usuario;
import nexus_api.repository.UsuarioRepository;
import nexus_api.validator.UsuarioValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioValidator usuarioValidator;
    private final PasswordEncoder passwordEncoder;

    public UsuarioResponse cadastrar(UsuarioRequest usuarioRequest) {

        Usuario usuario = usuarioRequest.toEntity();

        normalizarDados(usuario);

        usuarioValidator.validarCadastroExistente(usuario);

        String senhaHash = passwordEncoder.encode(usuario.getSenha());
        usuario.setSenha(senhaHash);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        return UsuarioResponse.toResponse(usuarioSalvo);

    }


    private void normalizarDados(Usuario usuario){

        if(usuario.getNome() != null){
            usuario.setNome(usuario.getNome().trim());
        }

        if(usuario.getEmail() != null){
            usuario.setEmail(usuario.getEmail().trim().toLowerCase());
        }

        if(usuario.getCpf() != null){
            usuario.setCpf(usuario.getCpf().replaceAll("\\D", ""));
        }
    }
}
