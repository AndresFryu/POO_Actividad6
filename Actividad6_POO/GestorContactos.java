package Actividad6_POO;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Administra la lista de contactos: agregar, eliminar, filtrar,
 * y guardar/cargar en un archivo de texto (contactos.txt) para no perder los datos.
 */
public class GestorContactos {

    private static final Path ARCHIVO = Paths.get("contactos.txt");
    private static final String SEPARADOR = "\t"; // separa los campos en cada línea del archivo

    private final List<Contacto> contactos = new ArrayList<>();

    public GestorContactos() {
        cargar();
    }

    // ---------- Operaciones básicas ----------

    public void agregar(Contacto contacto) {
        contactos.add(contacto);
    }

    public void eliminar(Contacto contacto) {
        contactos.remove(contacto);
    }

    public int total() {
        return contactos.size();
    }

    /** Cuántos contactos tienen una etiqueta (null = todos). */
    public int contarPorEtiqueta(String etiqueta) {
        return filtrar(etiqueta, "").size();
    }

    /** ¿Ya existe ese usuario? Se ignora el contacto que se está editando. */
    public boolean existeUsuario(String usuario, Contacto ignorar) {
        for (Contacto c : contactos) {
            if (c != ignorar && c.getUsuario().equalsIgnoreCase(usuario)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Devuelve los contactos que cumplen el filtro.
     * @param etiqueta etiqueta a filtrar (null = todas)
     * @param texto    texto a buscar en nombre/teléfono/correo/usuario (vacío = no filtra)
     */
    public List<Contacto> filtrar(String etiqueta, String texto) {
        List<Contacto> resultado = new ArrayList<>();
        for (Contacto c : contactos) {
            boolean cumpleEtiqueta = (etiqueta == null) || c.tieneEtiqueta(etiqueta);
            boolean cumpleTexto = (texto == null) || texto.isEmpty() || c.coincideCon(texto);
            if (cumpleEtiqueta && cumpleTexto) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    // ---------- Archivo ----------

    /** Guarda todos los contactos en contactos.txt. Devuelve false si hubo un error. */
    public boolean guardar() {
        List<String> lineas = new ArrayList<>();
        for (Contacto c : contactos) {
            lineas.add(limpiar(c.getNombre()) + SEPARADOR
                    + limpiar(c.getTelefono()) + SEPARADOR
                    + limpiar(c.getCorreo()) + SEPARADOR
                    + limpiar(c.getUsuario()) + SEPARADOR
                    + String.join(";", c.getEtiquetas()));
        }
        try {
            Files.write(ARCHIVO, lineas, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            System.err.println("Error al guardar: " + e.getMessage());
            return false;
        }
    }

    private void cargar() {
        if (!Files.exists(ARCHIVO)) {
            return; // primera vez que se abre el programa: no hay nada que cargar
        }
        try {
            for (String linea : Files.readAllLines(ARCHIVO, StandardCharsets.UTF_8)) {
                String[] partes = linea.split(SEPARADOR, -1);
                if (partes.length < 5) {
                    continue; // línea dañada, se ignora
                }
                List<String> etiquetas = partes[4].isEmpty()
                        ? new ArrayList<>()
                        : Arrays.asList(partes[4].split(";"));
                contactos.add(new Contacto(partes[0], partes[1], partes[2], partes[3], etiquetas));
            }
        } catch (IOException e) {
            System.err.println("Error al cargar: " + e.getMessage());
        }
    }

    /** Quita tabuladores y saltos de línea para no romper el formato del archivo. */
    private String limpiar(String texto) {
        return texto.replace("\t", " ").replace("\n", " ").replace("\r", " ");
    }
}