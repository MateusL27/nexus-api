package nexus_api.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import nexus_api.model.Usuario;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.br.CPF;

public record UsuarioRequest(

        @NotBlank(message = "O nome não deve ser vazio")
        String nome,

        @NotBlank(message = "O email não deve ser vazio")
        @Email(message = "O email deve ser um email válido")
        String email,

        @NotBlank(message = "O cpf não deve ser vazio")
        @CPF(message = "O cpf deve ser um cpf válido")
        String cpf,

        @NotBlank(message = "A senha não pode ser vazia")
        @Length(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String senha
) {

    public Usuario toEntity(){

        Usuario usuario = new Usuario();

        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setCpf(cpf);
        usuario.setSenha(senha);

        return usuario;
    }
}
