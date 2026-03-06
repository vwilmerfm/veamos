//package bo.gob.ine;
//
//import io.smallrye.reactive.messaging.annotations.Blocking;
//import org.eclipse.microprofile.reactive.messaging.Incoming;
//import jakarta.enterprise.context.ApplicationScoped;
//
//@ApplicationScoped
//public class EncuestaProcessor {
//
//    // 1. Escuchamos el canal de entrada "encuestas-entrada"
//    // 2. @Blocking le dice a Quarkus: "Este método puede tardar, no bloquees el sistema".
//
//    @Incoming("encuestas-entrada")
//    @Blocking
//    public void procesar(Encuesta encuesta) throws InterruptedException {
//
//        // Simulamos que guardar en BD o validar tarda 2 segundos
//        System.out.println(">> [Procesador] Recibida encuesta de: " + encuesta.encuestadorId);
//        System.out.println(">> [Procesador] Validando datos...");
//
//        Thread.sleep(2000); // Simulamos carga de trabajo pesada
//
//        System.out.println(">> [Procesador] ¡Encuesta guardada exitosamente!");
//        System.out.println("-------------------------------------------------");
//    }
//}


//package bo.gob.ine;
//
//import io.quarkus.hibernate.reactive.panache.Panache;
//import org.eclipse.microprofile.reactive.messaging.Incoming;
//import jakarta.enterprise.context.ApplicationScoped;
//import io.smallrye.mutiny.Uni;
//
//@ApplicationScoped
//public class EncuestaProcessor {
//
//    @Incoming("encuestas-entrada")
//    // OJO: Quitamos @Blocking porque .persist() es no-bloqueante
//    public Uni<Void> procesar(Encuesta encuesta) {
//
//        System.out.println(">> [Procesador] Recibida: " + encuesta.encuestadorId);
//
//        // Panache.withTransaction abre una transacción reactiva
//        // Intentamos guardar
//        return Panache.withTransaction(encuesta::persist
//                )
//                // Si todo sale bien:
//                .onItem().invoke(() -> System.out.println(">> [BD] ¡Guardada con ID: " + encuesta.id + "!"))
//                // Convertimos el resultado a Void (Kafka solo quiere saber si terminamos)
//                .replaceWithVoid();
//    }
//}

//package bo.gob.ine;
//
//import io.smallrye.reactive.messaging.annotations.Blocking;
//import org.eclipse.microprofile.reactive.messaging.Incoming;
//import org.eclipse.microprofile.reactive.messaging.Outgoing; // <-- Importación nueva
//import jakarta.enterprise.context.ApplicationScoped;
//
//@ApplicationScoped
//public class EncuestaProcessor {
//
//    @Incoming("encuestas-entrada")
//    @Outgoing("dashboard-out") // <-- 1. Le decimos que envíe el resultado a este canal
//    @Blocking
//    public Encuesta procesar(Encuesta encuesta) throws InterruptedException {
//
//        System.out.println(">> [Procesador] Recibida encuesta de: " + encuesta.encuestadorId);
//        System.out.println(">> [Procesador] Validando datos...");
//
//        Thread.sleep(2000);
//
//        System.out.println(">> [Procesador] ¡Encuesta guardada exitosamente!");
//        System.out.println("-------------------------------------------------");
//
//        // 2. En lugar de void, retornamos el objeto para que fluya hacia el dashboard
//        return encuesta;
//    }
//}

//package bo.gob.ine;
//
//import io.smallrye.reactive.messaging.annotations.Blocking;
//import org.eclipse.microprofile.reactive.messaging.Incoming;
//import org.eclipse.microprofile.reactive.messaging.Outgoing;
//import jakarta.enterprise.context.ApplicationScoped;
//
//import java.util.List;
//import java.util.concurrent.CopyOnWriteArrayList;
//
//@ApplicationScoped
//public class EncuestaProcessor {
//
//    // NUESTRA "BASE DE DATOS" EN MEMORIA (Segura para concurrencia)
//    public static final List<Encuesta> HISTORIAL_MEMORIA = new CopyOnWriteArrayList<>();
//
//    @Incoming("encuestas-entrada")
//    @Outgoing("dashboard-out")
//    @Blocking
//    public Encuesta procesar(Encuesta encuesta) throws InterruptedException {
//
//        System.out.println(">> [Procesador] Recibida encuesta de: " + encuesta.encuestadorId);
//        Thread.sleep(2000); // Simulamos carga de trabajo
//
//        // --- NUEVA LÓGICA: Guardar en caché ---
//        // Añadimos la encuesta nueva al principio de la lista (índice 0)
//        HISTORIAL_MEMORIA.add(0, encuesta);
//
//        // Mantenemos solo las últimas 20 para no llenar la RAM del servidor
//        if (HISTORIAL_MEMORIA.size() > 20) {
//            HISTORIAL_MEMORIA.remove(HISTORIAL_MEMORIA.size() - 1);
//        }
//        // --------------------------------------
//
//        System.out.println(">> [Procesador] ¡Guardada en caché exitosamente!");
//        System.out.println("-------------------------------------------------");
//
//        return encuesta;
//    }
//}

package bo.gob.ine;

import io.quarkus.hibernate.reactive.panache.Panache;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import jakarta.enterprise.context.ApplicationScoped;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;

@ApplicationScoped
public class EncuestaProcessor {

    @Inject
    @Channel("dashboard-out")
    Emitter<Encuesta> dashboardEmitter;

    @Incoming("encuestas-entrada")
    public Uni<Void> procesar(Encuesta encuesta) {

        System.out.println(">> [Procesador] Recibida encuesta de: " + encuesta.encuestadorId);

        // 1. Guardamos en PostgreSQL de forma reactiva (no bloqueante)
        return Panache.withTransaction(() -> encuesta.persist())
                .onItem().invoke(() -> {
                    System.out.println(">> [BD] ¡Guardada en PostgreSQL con ID: " + encuesta.id + "!");

                    // 2. Una vez guardada en BD, la enviamos al flujo en vivo (SSE)
                    dashboardEmitter.send(encuesta);
                })
                // Convertimos el resultado a Void para que Kafka sepa que terminamos
                .replaceWithVoid();
    }
}