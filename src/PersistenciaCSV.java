import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Guarda y lee la informacion del sistema en archivos CSV (valores separados por comas).
 * Se usan dos archivos dentro de una carpeta:
 *   colaboradores.csv -> id, nombre, capacidad diaria
 *   entregas.csv      -> id, cliente, direccion, descripcion, fecha, prioridad, estado, responsable
 * Solo se usan clases que ya vienen con Java, sin bibliotecas externas.
 */
public class PersistenciaCSV {
    private static final String ENCABEZADO_COLABORADORES = "id,nombre,capacidadDiaria";
    private static final String ENCABEZADO_ENTREGAS =
            "id,cliente,direccion,descripcion,fecha,prioridad,estado,responsable";

    private final Path carpeta;
    private final Path archivoColaboradores;
    private final Path archivoEntregas;

    public PersistenciaCSV(Path carpeta) {
        this.carpeta = carpeta;
        this.archivoColaboradores = carpeta.resolve("colaboradores.csv");
        this.archivoEntregas = carpeta.resolve("entregas.csv");
    }

    /** Indica si ya existen datos guardados de una ejecucion anterior. */
    public boolean hayDatosGuardados() {
        return Files.exists(archivoColaboradores) || Files.exists(archivoEntregas);
    }

    /** Escribe en los archivos CSV todos los colaboradores y entregas del gestor. */
    public void guardar(GestorEntregas gestor) throws IOException {
        Files.createDirectories(carpeta);

        List<String> lineas = new ArrayList<>();
        lineas.add(ENCABEZADO_COLABORADORES);
        for (Colaborador c : gestor.getColaboradores()) {
            lineas.add(unir(c.getId(), c.getNombre(), String.valueOf(c.getCapacidadDiaria())));
        }
        Files.write(archivoColaboradores, lineas, StandardCharsets.UTF_8);

        lineas = new ArrayList<>();
        lineas.add(ENCABEZADO_ENTREGAS);
        for (Entrega e : gestor.getEntregas()) {
            String responsable = e.getResponsable() == null ? "" : e.getResponsable().getId();
            lineas.add(unir(e.getId(), e.getCliente(), e.getDireccion(), e.getDescripcion(),
                    Formato.fecha(e.getFechaProgramada()), e.getPrioridad().name(),
                    e.getEstado().name(), responsable));
        }
        Files.write(archivoEntregas, lineas, StandardCharsets.UTF_8);
    }

    /**
     * Lee los archivos CSV y agrega su contenido al gestor.
     * Si un archivo falta o tiene una linea con datos incorrectos, se lanza un error
     * que indica el archivo y la linea, para no trabajar con informacion incompleta.
     */
    public void cargar(GestorEntregas gestor) throws IOException {
        // Se revisa que existan los dos archivos; si falta uno, los datos estarian incompletos
        for (Path archivo : List.of(archivoColaboradores, archivoEntregas)) {
            if (!Files.exists(archivo)) {
                throw new IOException("No se encontro el archivo " + archivo.getFileName());
            }
        }

        // Primero los colaboradores, porque las entregas los usan como responsables
        Map<String, Colaborador> colaboradores = new HashMap<>();
        List<String> lineas = Files.readAllLines(archivoColaboradores, StandardCharsets.UTF_8);
        for (int i = 1; i < lineas.size(); i++) { // la linea 0 es el encabezado
            if (lineas.get(i).isBlank()) continue;
            try {
                List<String> campos = separar(lineas.get(i), 3);
                Colaborador c = new Colaborador(campos.get(0), campos.get(1), Integer.parseInt(campos.get(2)));
                if (colaboradores.put(c.getId(), c) != null) {
                    throw new IllegalArgumentException("el colaborador " + c.getId() + " esta repetido");
                }
                gestor.agregarColaborador(c);
            } catch (RuntimeException ex) {
                throw errorDeLinea("colaboradores.csv", i, ex);
            }
        }

        Set<String> ids = new HashSet<>();
        lineas = Files.readAllLines(archivoEntregas, StandardCharsets.UTF_8);
        for (int i = 1; i < lineas.size(); i++) {
            if (lineas.get(i).isBlank()) continue;
            try {
                List<String> campos = separar(lineas.get(i), 8);
                String id = campos.get(0);
                if (!id.matches("E\\d+")) {
                    throw new IllegalArgumentException("el id " + id + " no es valido");
                }
                if (!ids.add(id)) {
                    throw new IllegalArgumentException("la entrega " + id + " esta repetida");
                }
                LocalDate fecha = Formato.leerFecha(campos.get(4));
                Prioridad prioridad = Prioridad.valueOf(campos.get(5));
                EstadoEntrega estado = EstadoEntrega.valueOf(campos.get(6));
                Colaborador responsable = null;
                if (!campos.get(7).isEmpty()) {
                    responsable = colaboradores.get(campos.get(7));
                    if (responsable == null) {
                        throw new IllegalArgumentException("no existe el colaborador " + campos.get(7));
                    }
                }
                // Se recrea la entrega tal como estaba guardada (mismo id, estado y responsable)
                Entrega e = new Entrega(id, campos.get(1), campos.get(2), campos.get(3), fecha, prioridad);
                e.asignar(responsable);
                e.setEstadoInicial(estado);
                gestor.agregarEntregaGuardada(e);
            } catch (RuntimeException ex) {
                throw errorDeLinea("entregas.csv", i, ex);
            }
        }
    }

    private static IOException errorDeLinea(String archivo, int indice, RuntimeException causa) {
        return new IOException("Error en " + archivo + ", linea " + (indice + 1) + ": " + causa.getMessage(), causa);
    }

    // ---- Formato CSV ----
    // Si un texto tiene comas o comillas (por ejemplo "Heredia, centro"), se escribe
    // entre comillas para que no se confunda con la separacion de columnas.

    private static String unir(String... campos) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) linea.append(',');
            String campo = campos[i] == null ? "" : campos[i];
            if (campo.contains(",") || campo.contains("\"")) {
                campo = "\"" + campo.replace("\"", "\"\"") + "\"";
            }
            linea.append(campo);
        }
        return linea.toString();
    }

    /** Separa una linea CSV en columnas y revisa que tenga la cantidad esperada. */
    private static List<String> separar(String linea, int columnasEsperadas) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char ch = linea.charAt(i);
            if (entreComillas) {
                if (ch == '"' && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    actual.append('"'); // dos comillas seguidas representan una comilla dentro del texto
                    i++;
                } else if (ch == '"') {
                    entreComillas = false;
                } else {
                    actual.append(ch);
                }
            } else if (ch == '"') {
                entreComillas = true;
            } else if (ch == ',') {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(ch);
            }
        }
        campos.add(actual.toString());
        if (campos.size() != columnasEsperadas) {
            throw new IllegalArgumentException("se esperaban " + columnasEsperadas
                    + " columnas y se encontraron " + campos.size());
        }
        return campos;
    }
}
