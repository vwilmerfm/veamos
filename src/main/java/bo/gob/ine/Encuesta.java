//package bo.gob.ine;
//
//public class Encuesta {
//    public String encuestadorId;
//    public String ubicacion;
//    public String datosJson; // Aquí iría todo el formulario
//
//    // Constructor vacío necesario para JSON
//    public Encuesta() {}
//
//    public Encuesta(String encuestadorId, String ubicacion, String datosJson) {
//        this.encuestadorId = encuestadorId;
//        this.ubicacion = ubicacion;
//        this.datosJson = datosJson;
//    }
//
//    // toString para verlo en consola luego
//    @Override
//    public String toString() {
//        return "Encuesta de " + encuestadorId + " en " + ubicacion;
//    }
//}

package bo.gob.ine;

import io.quarkus.hibernate.reactive.panache.PanacheEntity; // OJO: Paquete "reactive"
import jakarta.persistence.Entity;

@Entity
public class Encuesta extends PanacheEntity {

    public String encuestadorId;
    public String ubicacion;
    public String datosJson;

    public Encuesta() {}

    public Encuesta(String encuestadorId, String ubicacion, String datosJson) {
        this.encuestadorId = encuestadorId;
        this.ubicacion = ubicacion;
        this.datosJson = datosJson;
    }

    @Override
    public String toString() {
        return "Encuesta [id=" + id + ", encuestador=" + encuestadorId + "]";
    }
}