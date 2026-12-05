package nexus_api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nexus_api.dto.usuario.UsuarioRequest;
import nexus_api.dto.usuario.UsuarioResponse;
import nexus_api.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;

@RestController
@RequestMapping("/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@RequestBody @Valid UsuarioRequest usuarioRequest){

        UsuarioResponse usuarioResponse = usuarioService.cadastrar(usuarioRequest);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(usuarioResponse.id())
                .toUri();

        return ResponseEntity.created(location).body(usuarioResponse);
    }

}
