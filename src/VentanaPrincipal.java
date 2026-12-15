import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class VentanaPrincipal extends JFrame {
    private GestorEntregas gestor;
    private PersistenciaCSV archivo; // guarda los cambios en los archivos CSV
    private JTable tablaEntregas;
    private DefaultTableModel modelo;
    private JComboBox<String> filtro;
    private boolean ordenado = false;

    public VentanaPrincipal(GestorEntregas gestor, PersistenciaCSV archivo) {
        super("Sistema de Control de Entregas");
        this.gestor = gestor;
        this.archivo = archivo;

        modelo = new DefaultTableModel(
                new String[]{"ID", "Cliente", "Dirección", "Fecha", "Prioridad", "Estado", "Responsable"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaEntregas = new JTable(modelo);
        tablaEntregas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Barra superior: filtro
        filtro = new JComboBox<>(new String[]{"TODAS", "PENDIENTE", "EN_RUTA", "ENTREGADA", "CANCELADA"});
        filtro.addActionListener(e -> { ordenado = false; refrescarTabla(); });
        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Fecha del sistema: " + Formato.fecha(gestor.getHoy()) + "    Filtrar por estado:"));
        arriba.add(filtro);

        // Botones
        JPanel botones = new JPanel(new GridLayout(0, 1, 5, 5));
        botones.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        agregarBoton(botones, "Registrar", this::registrar);
        agregarBoton(botones, "Ver detalle", this::verDetalle);
        agregarBoton(botones, "Asignar responsable", this::asignar);
        agregarBoton(botones, "Cambiar estado", this::cambiarEstado);
        agregarBoton(botones, "Cambiar prioridad", this::cambiarPrioridad);
        agregarBoton(botones, "Reprogramar", this::reprogramar);
        agregarBoton(botones, "Ordenar por prioridad", () -> { ordenado = true; refrescarTabla(); });
        agregarBoton(botones, "Resumen del día", this::resumen);
        agregarBoton(botones, "Salir", this::dispose);
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.add(botones, BorderLayout.NORTH);

        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(tablaEntregas), BorderLayout.CENTER);
        add(derecha, BorderLayout.EAST);

        refrescarTabla();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 450);
        setLocationRelativeTo(null);
    }

    private void agregarBoton(JPanel panel, String texto, Runnable accion) {
        JButton b = new JButton(texto);
        // Toda excepción de negocio se muestra como mensaje; el programa no se cae.
        b.addActionListener(e -> {
            try {
                accion.run();
            } catch (ValidacionException ex) {
                mostrarError(ex.getMessage());
            }
        });
        panel.add(b);
    }

    public void refrescarTabla() {
        List<Entrega> lista;
        if (ordenado) {
            lista = gestor.listarOrdenadas(gestor.getHoy());
        } else {
            String f = (String) filtro.getSelectedItem();
            lista = gestor.filtrarPorEstado("TODAS".equals(f) ? null : EstadoEntrega.valueOf(f));
        }
        modelo.setRowCount(0);
        for (Entrega e : lista) {
            modelo.addRow(new Object[]{
                    e.getId(), e.getCliente(), e.getDireccion(), Formato.fecha(e.getFechaProgramada()),
                    e.getPrioridad(), e.getEstado(),
                    e.getResponsable() == null ? "—" : e.getResponsable().toString()
            });
        }
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Guarda los datos en los archivos CSV despues de cada cambio.
    // Si no se puede guardar, se avisa al usuario y el programa sigue abierto.
    private void guardarCambios() {
        try {
            archivo.guardar(gestor);
        } catch (IOException ex) {
            mostrarError("No se pudieron guardar los cambios: " + ex.getMessage());
        }
    }

    private void info(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    private String idSeleccionado() {
        int fila = tablaEntregas.getSelectedRow();
        if (fila < 0) throw new ValidacionException("Seleccione una entrega de la tabla");
        return (String) modelo.getValueAt(fila, 0);
    }

    // ---- Acciones (solo delegan al gestor) ----

    private void registrar() {
        JTextField cliente = new JTextField();
        JTextField direccion = new JTextField();
        JTextField descripcion = new JTextField();
        JTextField fecha = new JTextField(Formato.fecha(gestor.getHoy()));
        JComboBox<Prioridad> prioridad = new JComboBox<>(Prioridad.values());
        Object[] campos = {
                "Cliente:", cliente, "Dirección:", direccion, "Descripción:", descripcion,
                "Fecha (dd/mm/aaaa):", fecha, "Prioridad:", prioridad
        };
        if (JOptionPane.showConfirmDialog(this, campos, "Registrar entrega",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        LocalDate f = Formato.leerFecha(fecha.getText());
        Entrega e = gestor.registrarEntrega(cliente.getText(), direccion.getText(), descripcion.getText(),
                f, (Prioridad) prioridad.getSelectedItem());
        guardarCambios();
        refrescarTabla();
        info("Entrega " + e.getId() + " registrada");
    }

    private void verDetalle() {
        Entrega e = gestor.consultar(idSeleccionado());
        info("ID: " + e.getId()
                + "\nCliente: " + e.getCliente()
                + "\nDirección: " + e.getDireccion()
                + "\nDescripción: " + (e.getDescripcion().isEmpty() ? "—" : e.getDescripcion())
                + "\nFecha: " + Formato.fecha(e.getFechaProgramada())
                + "\nPrioridad: " + e.getPrioridad()
                + "\nEstado: " + e.getEstado()
                + "\nResponsable: " + (e.getResponsable() == null ? "—" : e.getResponsable())
                + "\nPuntaje: " + e.calcularPuntaje(gestor.getHoy())
                + "\nAtrasada: " + (e.estaAtrasada(gestor.getHoy()) ? "Sí" : "No"));
    }

    private void asignar() {
        Colaborador c = gestor.asignarResponsable(idSeleccionado());
        guardarCambios();
        refrescarTabla();
        info("Asignada a " + c);
    }

    private void cambiarEstado() {
        String id = idSeleccionado();
        EstadoEntrega nuevo = (EstadoEntrega) JOptionPane.showInputDialog(this, "Nuevo estado:",
                "Cambiar estado", JOptionPane.QUESTION_MESSAGE, null, EstadoEntrega.values(), null);
        if (nuevo == null) return;
        gestor.cambiarEstado(id, nuevo);
        guardarCambios();
        refrescarTabla();
        info("Estado actualizado a " + nuevo);
    }

    private void cambiarPrioridad() {
        String id = idSeleccionado();
        Prioridad p = (Prioridad) JOptionPane.showInputDialog(this, "Nueva prioridad:",
                "Cambiar prioridad", JOptionPane.QUESTION_MESSAGE, null, Prioridad.values(), null);
        if (p == null) return;
        gestor.cambiarPrioridad(id, p);
        guardarCambios();
        refrescarTabla();
        info("Prioridad actualizada a " + p);
    }

    private void reprogramar() {
        String id = idSeleccionado();
        String texto = JOptionPane.showInputDialog(this, "Nueva fecha (dd/mm/aaaa):");
        if (texto == null) return;
        gestor.reprogramar(id, Formato.leerFecha(texto));
        guardarCambios();
        refrescarTabla();
        info("Entrega reprogramada");
    }

    private void resumen() {
        String texto = JOptionPane.showInputDialog(this, "Fecha del resumen (dd/mm/aaaa):",
                Formato.fecha(gestor.getHoy()));
        if (texto == null) return;
        ResumenDiario r = gestor.generarResumen(Formato.leerFecha(texto));
        JTextArea area = new JTextArea(r.toString());
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Resumen diario", JOptionPane.PLAIN_MESSAGE);
    }
}
