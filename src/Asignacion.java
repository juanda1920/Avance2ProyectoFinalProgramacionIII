/*
    Universidad de las Americas (UDLA) - Campus Park
    Carrera: Ingenieria en Ciberseguridad
    Materia: Programacion III
    Estudiantes: Juan Daniel Acosta, Daniel Argoti, Ignacio Eguez y Bernardo Utreras.
    Proyecto: Avance 2 Proyecto Final “Plataforma de Optimización de Movilidad Comunitaria (Quito GO)”

*/

import java.text.SimpleDateFormat;
import java.util.Date;

public class Asignacion {
    Pasajero pasajero;
    String conductor;
    String hora;

    public Asignacion(Pasajero pasajero, String conductor) {
        this.pasajero = pasajero;
        this.conductor = conductor;
        this.hora = new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    @Override
    public String toString() {
        return "[" + hora + "] " + conductor + " (" + pasajero.rutaSimulada + ") lleva a " + pasajero.nombre + " [+$" + String.format("%.2f", pasajero.aporteEconomico) + "]";
    }
}