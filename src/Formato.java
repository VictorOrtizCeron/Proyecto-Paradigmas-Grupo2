import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Utilidad para leer y mostrar fechas en formato dd/MM/yyyy. */
public class Formato {
    private static final DateTimeFormatter F =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static String fecha(LocalDate d) { return d.format(F); }

    public static LocalDate leerFecha(String texto) {
        try {
            return LocalDate.parse(texto.trim(), F);
        } catch (DateTimeParseException ex) {
            throw new ValidacionException("Fecha inválida: use el formato dd/mm/aaaa");
        }
    }
}
