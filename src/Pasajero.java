/*
    Universidad de las Americas (UDLA) - Campus Park
    Carrera: Ingenieria en Ciberseguridad
    Materia: Programacion III
    Estudiantes: Juan Daniel Acosta, Daniel Argoti, Ignacio Eguez y Bernardo Utreras.
    Proyecto: Avance 2 Proyecto Final “Plataforma de Optimización de Movilidad Comunitaria (Quito GO)”

*/

public class Pasajero implements Comparable<Pasajero> {
    String cedula;
    String nombre;
    String telefono;
    String prioridadTexto;
    int nivelPrioridad;
    int asientos;
    String rutaSimulada;
    double aporteEconomico; // Nuevo campo para guardar el cálculo de (tarifa * km * asientos)

    public Pasajero(String cedula, String nombre, String telefono, String prioridadTexto, int nivelPrioridad, int asientos, String rutaSimulada, double aporteEconomico) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.telefono = telefono;
        this.prioridadTexto = prioridadTexto;
        this.nivelPrioridad = nivelPrioridad;
        this.asientos = asientos;
        this.rutaSimulada = rutaSimulada;
        this.aporteEconomico = aporteEconomico;
    }

    @Override
    public int compareTo(Pasajero otro) {
        return Integer.compare(this.nivelPrioridad, otro.nivelPrioridad);
    }

    @Override
    public String toString() {
        return "[P" + nivelPrioridad + "] " + nombre + " | " + rutaSimulada + " | Asientos: " + asientos + " | Aporte: $" + String.format("%.2f", aporteEconomico);
    }
}