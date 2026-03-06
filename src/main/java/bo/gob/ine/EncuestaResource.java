package bo.gob.ine;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/ingesta")
public class EncuestaResource {

    // 1. Inyectamos el "tubo" (Channel) por donde enviaremos los datos
    // El nombre "encuestas-salida" lo configuraremos luego.
    @Inject
    @Channel("encuestas-salida")
    Emitter<Encuesta> emisor;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response recibirEncuesta(Encuesta encuesta) {

        // 2. Enviamos el mensaje a Kafka (Fire and Forget)
        // Esto es instantáneo, no espera a que se guarde en disco.
        emisor.send(encuesta);

        // 3. Respondemos al móvil inmediatamente
        return Response.accepted().entity("Encuesta recibida y en cola").build();
    }
}