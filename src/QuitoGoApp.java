/*
    Universidad de las Americas (UDLA) - Campus Park
    Carrera: Ingenieria en Ciberseguridad
    Materia: Programacion III
    Estudiantes: Juan Daniel Acosta, Daniel Argoti, Ignacio Eguez y Bernardo Utreras.
    Proyecto: Avance 2 Proyecto Final “Plataforma de Optimización de Movilidad Comunitaria (Quito GO)”

*/

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.PriorityQueue;
import java.util.Stack;
import java.util.ArrayList;
import java.util.List;

public class QuitoGoApp extends JFrame {

    // Estructuras de Datos
    private PriorityQueue<Pasajero> colaSolicitudes;
    private Stack<Asignacion> pilaBitacora;

    // Control Avanzado de Flota para manejar rutas independientes
    static class VehiculoFlota {
        String idVehiculo;
        String rutaAsignada;
        int asientosOcupados;

        public VehiculoFlota(String idVehiculo, String rutaAsignada, int asientosOcupados) {
            this.idVehiculo = idVehiculo;
            this.rutaAsignada = rutaAsignada;
            this.asientosOcupados = asientosOcupados;
        }
    }
    private List<VehiculoFlota> flotaActiva;
    private int contadorVehiculos = 1;

    // Componentes de la Interfaz Gráfica
    private DefaultListModel<String> modeloColaLista;
    private DefaultListModel<String> modeloPilaLista;
    private JList<String> listaCola;
    private JList<String> listaPila;

    // Datos de las Rutas (Nombres, Costo por Km, Total Km)
    private final String[] nombresRutas = {
            "Quitumbe - El Portal",
            "Rio Coca - Centro Histórico",
            "Magdalena - Guamani",
            "Labrador - Carolina"
    };
    private final double[] tarifaPorKm = {0.15, 0.39, 0.18, 0.45};
    private final double[] distanciaKm = {23.0, 7.5, 10.8, 4.0};

    public QuitoGoApp() {
        colaSolicitudes = new PriorityQueue<>();
        pilaBitacora = new Stack<>();
        flotaActiva = new ArrayList<>();

        setTitle("Quito GO - Alpha Testing (Progreso 2)");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Módulo: Gestión de Pasajeros", crearModuloSolicitudes());
        tabbedPane.addTab("Módulo: Bitácora de Asignaciones", crearModuloBitacora());

        add(tabbedPane);
    }

    private JPanel crearModuloSolicitudes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelFormulario = new JPanel(new GridLayout(7, 2, 5, 5));
        TitledBorder formBorder = BorderFactory.createTitledBorder("Ingresar Nueva Solicitud de Viaje");
        formBorder.setTitleColor(new Color(0, 200, 200));
        panelFormulario.setBorder(formBorder);

        panelFormulario.add(new JLabel("Número de Cédula:"));
        JTextField txtCedula = new JTextField();
        panelFormulario.add(txtCedula);

        panelFormulario.add(new JLabel("Nombre del Pasajero:"));
        JTextField txtNombre = new JTextField();
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel("Teléfono de Contacto:"));
        JTextField txtTelefono = new JTextField();
        panelFormulario.add(txtTelefono);

        panelFormulario.add(new JLabel("Condición / Prioridad:"));
        String[] prioridades = {"Tercera Edad / Embarazo (Alta)", "Estudiante Universitario (Media)", "Usuario Regular (Baja)"};
        JComboBox<String> comboPrioridad = new JComboBox<>(prioridades);
        panelFormulario.add(comboPrioridad);

        panelFormulario.add(new JLabel("Asientos a reservar (Máx 4):"));
        SpinnerModel spinnerModel = new SpinnerNumberModel(1, 1, 4, 1);
        JSpinner spinnerAsientos = new JSpinner(spinnerModel);
        panelFormulario.add(spinnerAsientos);

        // NUEVO: ComboBox para seleccionar la ruta
        panelFormulario.add(new JLabel("Ruta de Destino:"));
        JComboBox<String> comboRuta = new JComboBox<>(nombresRutas);
        panelFormulario.add(comboRuta);

        JButton btnAgregar = new JButton("Encolar Solicitud");
        btnAgregar.setBackground(new Color(0, 120, 215));
        panelFormulario.add(new JLabel());
        panelFormulario.add(btnAgregar);

        modeloColaLista = new DefaultListModel<>();
        listaCola = new JList<>(modeloColaLista);
        JScrollPane scrollCola = new JScrollPane(listaCola);
        TitledBorder listBorder = BorderFactory.createTitledBorder("Cola de Espera (Ordenada por Prioridad Algorítmica)");
        listBorder.setTitleColor(new Color(0, 200, 200));
        scrollCola.setBorder(listBorder);

        btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String cedula = txtCedula.getText().trim();
                String telefono = txtTelefono.getText().trim();
                String nombre = txtNombre.getText().trim();

                if (!validarCedula(cedula)) {
                    JOptionPane.showMessageDialog(null, "Cédula inválida.", "Error", JOptionPane.ERROR_MESSAGE); return;
                }
                if (nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Ingrese nombre.", "Error", JOptionPane.ERROR_MESSAGE); return;
                }
                if (!telefono.matches("0\\d{9}")) {
                    JOptionPane.showMessageDialog(null, "Teléfono inválido.", "Error", JOptionPane.ERROR_MESSAGE); return;
                }

                int nivelPrioridad = comboPrioridad.getSelectedIndex() + 1;
                int asientos = (Integer) spinnerAsientos.getValue();
                int indiceRuta = comboRuta.getSelectedIndex();
                String nombreRuta = nombresRutas[indiceRuta];

                // CÁLCULO MATEMÁTICO: Tarifa * Distancia * Asientos
                double calculoAporte = tarifaPorKm[indiceRuta] * distanciaKm[indiceRuta] * asientos;

                Pasajero p = new Pasajero(cedula, nombre, telefono, comboPrioridad.getSelectedItem().toString(), nivelPrioridad, asientos, nombreRuta, calculoAporte);

                colaSolicitudes.add(p);
                actualizarVistaCola();

                txtCedula.setText(""); txtNombre.setText(""); txtTelefono.setText("");
                spinnerAsientos.setValue(1); comboPrioridad.setSelectedIndex(0); comboRuta.setSelectedIndex(0);
            }
        });

        panel.add(panelFormulario, BorderLayout.NORTH);
        panel.add(scrollCola, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearModuloBitacora() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAsignar = new JButton("Asignar Vehículo)");
        btnAsignar.setBackground(new Color(30, 130, 76));
        btnAsignar.setForeground(Color.WHITE);

        JButton btnDeshacer = new JButton("Deshacer Asignación)");
        btnDeshacer.setBackground(new Color(192, 57, 43));
        btnDeshacer.setForeground(Color.WHITE);

        panelControles.add(btnAsignar);
        panelControles.add(btnDeshacer);

        modeloPilaLista = new DefaultListModel<>();
        listaPila = new JList<>(modeloPilaLista);
        JScrollPane scrollPila = new JScrollPane(listaPila);
        TitledBorder pilaBorder = BorderFactory.createTitledBorder("Bitácora LIFO (El tope de la pila es el viaje más reciente)");
        pilaBorder.setTitleColor(new Color(0, 200, 200));
        scrollPila.setBorder(pilaBorder);

        // ALGORITMO ACTUALIZADO DE ASIGNACIÓN (Validando Ruta y Capacidad)
        btnAsignar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (colaSolicitudes.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No hay pasajeros en espera.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                Pasajero atendido = colaSolicitudes.poll();
                actualizarVistaCola();

                String idVehiculoAsignado = null;

                // Buscar un vehículo que comparta LA MISMA RUTA y tenga asientos libres
                for (VehiculoFlota v : flotaActiva) {
                    if (v.rutaAsignada.equals(atendido.rutaSimulada) && (v.asientosOcupados + atendido.asientos <= 5)) {
                        idVehiculoAsignado = v.idVehiculo;
                        v.asientosOcupados += atendido.asientos;
                        break;
                    }
                }

                // Si no hay ninguno que cumpla ambas condiciones, se crea un vehículo nuevo
                if (idVehiculoAsignado == null) {
                    idVehiculoAsignado = "Vehículo_" + String.format("%02d", contadorVehiculos++);
                    flotaActiva.add(new VehiculoFlota(idVehiculoAsignado, atendido.rutaSimulada, atendido.asientos));
                }

                Asignacion nuevaAsignacion = new Asignacion(atendido, idVehiculoAsignado);
                pilaBitacora.push(nuevaAsignacion);
                actualizarVistaPila();

                JOptionPane.showMessageDialog(null, "Pasajero asignado a " + idVehiculoAsignado + "\nGenerando un aporte económico de: $" + String.format("%.2f", atendido.aporteEconomico), "Asignación Exitosa", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnDeshacer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (pilaBitacora.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Bitácora vacía.", "Error", JOptionPane.ERROR_MESSAGE); return;
                }

                Asignacion cancelada = pilaBitacora.pop();
                actualizarVistaPila();

                // Liberar asientos en la flota activa
                for (VehiculoFlota v : flotaActiva) {
                    if (v.idVehiculo.equals(cancelada.conductor)) {
                        v.asientosOcupados -= cancelada.pasajero.asientos;
                        break;
                    }
                }

                colaSolicitudes.add(cancelada.pasajero);
                actualizarVistaCola();
            }
        });

        panel.add(panelControles, BorderLayout.NORTH);
        panel.add(scrollPila, BorderLayout.CENTER);
        return panel;
    }

    private void actualizarVistaCola() {
        modeloColaLista.clear();
        PriorityQueue<Pasajero> copia = new PriorityQueue<>(colaSolicitudes);
        int posicion = 1;
        while (!copia.isEmpty()) {
            modeloColaLista.addElement(posicion + ". " + copia.poll().toString());
            posicion++;
        }
    }

    private void actualizarVistaPila() {
        modeloPilaLista.clear();
        for (int i = pilaBitacora.size() - 1; i >= 0; i--) {
            modeloPilaLista.addElement(pilaBitacora.get(i).toString());
        }
    }

    public static boolean validarCedula(String x) {
        try {
            int suma = 0;
            if (x == null || x.length() != 10) return false;
            int a[] = new int[5]; int b[] = new int[5];
            int c = 0; int d = 1;
            for (int i = 0; i < 5; i++) {
                a[i] = Integer.parseInt(String.valueOf(x.charAt(c))); c += 2;
                if (i < 4) { b[i] = Integer.parseInt(String.valueOf(x.charAt(d))); d += 2; }
            }
            for (int i = 0; i < a.length; i++) {
                a[i] *= 2; if (a[i] > 9) a[i] -= 9;
                suma += a[i] + b[i];
            }
            int dec = ((suma / 10) + 1) * 10;
            if ((dec - suma) == Integer.parseInt(String.valueOf(x.charAt(9)))) return true;
            else if (suma % 10 == 0 && x.charAt(9) == '0') return true;
            else return false;
        } catch (Exception ex) { return false; }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            Color darkBg = new Color(30, 30, 30); Color darkPanel = new Color(45, 45, 48); Color textLight = new Color(220, 220, 220); Color inputBg = new Color(60, 63, 65);
            UIManager.put("Panel.background", darkPanel); UIManager.put("Label.foreground", textLight); UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("TextField.background", inputBg); UIManager.put("TextField.foreground", textLight); UIManager.put("ComboBox.background", inputBg); UIManager.put("ComboBox.foreground", textLight);
            UIManager.put("List.background", darkBg); UIManager.put("List.foreground", new Color(138, 226, 52));
            UIManager.put("TabbedPane.background", darkPanel); UIManager.put("TabbedPane.foreground", textLight); UIManager.put("OptionPane.background", darkPanel); UIManager.put("OptionPane.messageForeground", textLight);
        } catch (Exception e) {}

        SwingUtilities.invokeLater(() -> { new QuitoGoApp().setVisible(true); });
    }
}