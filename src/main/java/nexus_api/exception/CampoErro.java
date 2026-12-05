package nexus_api.exception;

public record CampoErro(
        String campo,
        String mensagem
) {
}
