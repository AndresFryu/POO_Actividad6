package Actividad6_POO;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa un contacto guardado en el Centro de Contactos.
 * Los atributos son privados (encapsulamiento): se accede a ellos con getters y setters.
 */
public class Contacto {

    // Etiquetas disponibles en toda la aplicación.
    // Si quieres agregar otra, solo añádela aquí (y un color en CentroContactos.colorEtiqueta).
    public static final String[] ETIQUETAS = {"Logística", "Social", "Universidad", "Trabajo"};

    private String nombre;
    private String telefono;
    private String correo;
    private String usuario;
    private List<String> etiquetas;

    public Contacto(String nombre, String telefono, String correo, String usuario, List<String> etiquetas) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.usuario = usuario;
        this.etiquetas = new ArrayList<>(etiquetas);
    }

    // ---------- Getters ----------
    public String getNombre()   { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo()   { return correo; }
    public String getUsuario()  { return usuario; }

    public List<String> getEtiquetas() {
        return new ArrayList<>(etiquetas); // copia, para que nadie modifique la lista original
    }

    // ---------- Setters ----------
    public void setNombre(String nombre)     { this.nombre = nombre; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setCorreo(String correo)     { this.correo = correo; }
    public void setUsuario(String usuario)   { this.usuario = usuario; }

    public void setEtiquetas(List<String> etiquetas) {
        this.etiquetas = new ArrayList<>(etiquetas);
    }

    // ---------- Utilidades ----------

    /** Devuelve true si el contacto tiene esa etiqueta. */
    public boolean tieneEtiqueta(String etiqueta) {
        return etiquetas.contains(etiqueta);
    }

    /** Las etiquetas como texto: "Social, Trabajo". */
    public String etiquetasComoTexto() {
        return String.join(", ", etiquetas);
    }

    /** Devuelve true si el texto aparece en el nombre, teléfono, correo o usuario. */
    public boolean coincideCon(String texto) {
        String t = texto.toLowerCase();
        return nombre.toLowerCase().contains(t)
                || telefono.toLowerCase().contains(t)
                || correo.toLowerCase().contains(t)
                || usuario.toLowerCase().contains(t);
    }
}
