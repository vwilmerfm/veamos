//package bo.gob.ine;
//
//import jakarta.inject.Inject;
//import org.eclipse.microprofile.reactive.messaging.Channel;
//import io.smallrye.mutiny.Multi;
//import jakarta.ws.rs.GET;
//import jakarta.ws.rs.Path;
//import jakarta.ws.rs.Produces;
//import jakarta.ws.rs.core.MediaType;
//import org.jboss.resteasy.reactive.RestStreamElementType;
//
//@Path("/dashboard")
//public class DashboardResource {
//
//    @Inject
//    @Channel("dashboard-out") // Se conecta al emisor del Processor
//    Multi<Encuesta> encuestasStream;
//
//    @GET
//    @Path("/stream")
//    @Produces(MediaType.SERVER_SENT_EVENTS) // Tipo MIME mágico para streaming
//    @RestStreamElementType(MediaType.APPLICATION_JSON)
//    public Multi<Encuesta> stream() {
//        return encuestasStream;
//    }
//}

//package bo.gob.ine;
//
//import jakarta.inject.Inject;
//import org.eclipse.microprofile.reactive.messaging.Channel;
//import io.smallrye.mutiny.Multi;
//import jakarta.ws.rs.GET;
//import jakarta.ws.rs.Path;
//import jakarta.ws.rs.Produces;
//import jakarta.ws.rs.core.MediaType;
//import org.jboss.resteasy.reactive.RestStreamElementType;
//
//import java.util.List; // Importante añadir esto
//
//@Path("/dashboard")
//public class DashboardResource {
//
//    @Inject
//    @Channel("dashboard-out")
//    Multi<Encuesta> encuestasStream;
//
//    // 1. EL FLUJO EN VIVO (SSE)
//    @GET
//    @Path("/stream")
//    @Produces(MediaType.SERVER_SENT_EVENTS)
//    @RestStreamElementType(MediaType.APPLICATION_JSON)
//    public Multi<Encuesta> stream() {
//        return encuestasStream;
//    }
//
//    // 2. EL NUEVO ENDPOINT PARA EL HISTORIAL
//    @GET
//    @Path("/historial")
//    @Produces(MediaType.APPLICATION_JSON)
//    public List<Encuesta> obtenerHistorial() {
//        // Devolvemos la lista que está en el Processor
//        return EncuestaProcessor.HISTORIAL_MEMORIA;
//    }
//}

package bo.gob.ine;

import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni; // Importante para la BD
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestStreamElementType;

import java.util.List;

@Path("/dashboard")
public class DashboardResource {

    @Inject
    @Channel("dashboard-out")
    Multi<Encuesta> encuestasStream;

    // 1. EL FLUJO EN VIVO (SSE)
    @GET
    @Path("/stream")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.APPLICATION_JSON)
    public Multi<Encuesta> stream() {
        return encuestasStream;
    }

    // 2. EL HISTORIAL (Directo desde PostgreSQL)
    @GET
    @Path("/historial")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<List<Encuesta>> obtenerHistorial() {
        // Le pedimos a Panache Reactivo las últimas 20 encuestas ordenadas por ID descendente
        return Encuesta.<Encuesta>find("ORDER BY id DESC").page(0, 20).list();
    }
}