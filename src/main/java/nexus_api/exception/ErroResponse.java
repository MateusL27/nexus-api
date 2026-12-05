package nexus_api.exception;

import java.time.Instant;
import java.util.List;

public record ErroResponse(
        int status,
        String menssagem,
        Instant timestamp,
        List<CampoErro> campos
) {
    public ErroResponse(int status, String menssagem, List<CampoErro> campos){
        this(status, menssagem, Instant.now(), campos);
    }
}
