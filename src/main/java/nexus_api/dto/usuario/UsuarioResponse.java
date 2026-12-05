package nexus_api.dto.usuario;

import nexus_api.model.Usuario;

import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String nome,
        String email,
        String cpf,
        boolean ativo
) {

    public static UsuarioResponse toResponse(Usuario usuario){

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getCpf(),
                usuario.isAtivo());

    }
}
