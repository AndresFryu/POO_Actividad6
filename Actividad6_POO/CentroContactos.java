package Actividad6_POO;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Centro de Contactos con tema oscuro.
 * Permite agregar, editar, eliminar, buscar y filtrar contactos por etiqueta.
 *
 * Compilar:  javac -encoding UTF-8 *.java
 * Ejecutar:  java CentroContactos
 */
public class CentroContactos extends JFrame {

    // ---------- Colores del tema oscuro ----------
    private static final Color FONDO = new Color(15, 15, 22);
    private static final Color PANEL = new Color(26, 26, 38);
    private static final Color FILA_ALTERNA = new Color(31, 31, 44);
    private static final Color CAMPO = new Color(38, 38, 54);
    private static final Color BORDE = new Color(58, 58, 80);
    private static final Color TEXTO = new Color(232, 232, 242);
    private static final Color TEXTO_SUAVE = new Color(150, 150, 172);
    private static final Color ACENTO = new Color(124, 92, 255);
    private static final Color SELECCION = new Color(62, 50, 140);
    private static final Color ROJO = new Color(214, 72, 84);
    private static final Color ROJO_CLARO = new Color(255, 120, 130);
    private static final Color VERDE_CLARO = new Color(110, 220, 160);

    private static final Font FUENTE = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FUENTE_NEGRITA = new Font("SansSerif", Font.BOLD, 13);

    // ---------- Datos ----------
    private final GestorContactos gestor = new GestorContactos();
    private List<Contacto> visibles = new ArrayList<>(); // contactos que se ven en la tabla
    private Contacto contactoEnEdicion = null;           // null = estamos creando uno nuevo
    private String filtroEtiqueta = null;                // null = todas las etiquetas
    private boolean cargandoTabla = false;

    // ---------- Componentes ----------
    private JTextField txtNombre, txtTelefono, txtCorreo, txtUsuario, txtBuscar;
    private final Map<String, JCheckBox> checks = new LinkedHashMap<>();
    private final Map<String, BotonRedondo> chips = new LinkedHashMap<>();
    private BotonRedondo btnGuardar, btnLimpiar, btnEliminar;
    private JLabel lblTituloForm, lblContador, lblMensaje;
    private DefaultTableModel modelo;
    private JTable tabla;

    public CentroContactos() {
        super("Centro de Contactos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout(16, 16));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(16, 16, 16, 16));

        add(crearPanelFormulario(), BorderLayout.WEST);
        add(crearPanelLista(), BorderLayout.CENTER);

        actualizarTabla();

        setSize(1120, 660);
        setMinimumSize(new Dimension(940, 560));
        setLocationRelativeTo(null);
    }

    // =====================================================================
    //  PANEL IZQUIERDO: formulario
    // =====================================================================
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PANEL);
        panel.setBorder(new CompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(20, 20, 20, 20)));
        panel.setPreferredSize(new Dimension(320, 0));

        int fila = 0;

        lblTituloForm = new JLabel("Nuevo contacto");
        lblTituloForm.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTituloForm.setForeground(TEXTO);
        agregarFila(panel, lblTituloForm, fila++, 0);

        txtNombre = new JTextField();
        txtTelefono = new JTextField();
        txtCorreo = new JTextField();
        txtUsuario = new JTextField();

        fila = agregarCampo(panel, "Nombre *", txtNombre, fila);
        fila = agregarCampo(panel, "Teléfono *", txtTelefono, fila);
        fila = agregarCampo(panel, "Correo", txtCorreo, fila);
        fila = agregarCampo(panel, "Usuario", txtUsuario, fila);

        // Etiquetas (se puede marcar más de una)
        agregarFila(panel, crearTextoCampo("Etiquetas * (puedes elegir varias)"), fila++, 14);
        JPanel panelChecks = new JPanel(new GridLayout(2, 2, 6, 8));
        panelChecks.setOpaque(false);
        for (String etiqueta : Contacto.ETIQUETAS) {
            JCheckBox cb = new JCheckBox(etiqueta);
            cb.setOpaque(false);
            cb.setFont(FUENTE_NEGRITA);
            cb.setForeground(colorEtiqueta(etiqueta));
            cb.setFocusPainted(false);
            cb.setCursor(new Cursor(Cursor.HAND_CURSOR));
            Icon icono = new IconoCheck(colorEtiqueta(etiqueta));
            cb.setIcon(icono);
            cb.setSelectedIcon(icono);
            checks.put(etiqueta, cb);
            panelChecks.add(cb);
        }
        agregarFila(panel, panelChecks, fila++, 8);

        // Mensajes de error / confirmación
        lblMensaje = new JLabel(" ");
        lblMensaje.setFont(FUENTE_NEGRITA);
        lblMensaje.setMinimumSize(new Dimension(10, 20));
        lblMensaje.setPreferredSize(new Dimension(10, 20));
        agregarFila(panel, lblMensaje, fila++, 12);

        // Botones
        btnGuardar = new BotonRedondo("Guardar contacto", ACENTO);
        btnLimpiar = new BotonRedondo("Limpiar", CAMPO);
        btnGuardar.addActionListener(e -> guardarContacto());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 8, 0));
        panelBotones.setOpaque(false);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnLimpiar);
        agregarFila(panel, panelBotones, fila++, 4);

        // Con Enter en cualquier campo también se guarda
        for (JTextField campo : new JTextField[]{txtNombre, txtTelefono, txtCorreo, txtUsuario}) {
            campo.addActionListener(e -> guardarContacto());
        }

        // Relleno para empujar todo hacia arriba
        GridBagConstraints relleno = new GridBagConstraints();
        relleno.gridy = fila;
        relleno.weighty = 1;
        panel.add(Box.createVerticalGlue(), relleno);

        return panel;
    }

    private int agregarCampo(JPanel panel, String titulo, JTextField campo, int fila) {
        estilizarCampo(campo);
        agregarFila(panel, crearTextoCampo(titulo), fila++, 14);
        agregarFila(panel, campo, fila++, 4);
        return fila;
    }

    private JLabel crearTextoCampo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    private void agregarFila(JPanel panel, Component c, int fila, int espacioArriba) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(espacioArriba, 0, 0, 0);
        panel.add(c, gbc);
    }

    private void estilizarCampo(JTextField t) {
        t.setBackground(CAMPO);
        t.setForeground(TEXTO);
        t.setCaretColor(TEXTO);
        t.setSelectionColor(ACENTO);
        t.setSelectedTextColor(Color.WHITE);
        t.setFont(FUENTE);
        t.setBorder(new CompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(8, 10, 8, 10)));
    }

    // =====================================================================
    //  PANEL DERECHO: búsqueda, filtros y tabla
    // =====================================================================
    private JPanel crearPanelLista() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        // ----- Parte de arriba: título, buscador y filtros -----
        JPanel arriba = new JPanel(new GridBagLayout());
        arriba.setOpaque(false);

        JLabel titulo = new JLabel("Mis contactos");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(TEXTO);
        agregarFila(arriba, titulo, 0, 0);

        // Campo de búsqueda con texto de ayuda (placeholder)
        txtBuscar = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(TEXTO_SUAVE);
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                    g2.drawString("Buscar por nombre, teléfono, correo o usuario...", in.left, y);
                    g2.dispose();
                }
            }
        };
        estilizarCampo(txtBuscar);
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { actualizarTabla(); }
            public void removeUpdate(DocumentEvent e)  { actualizarTabla(); }
            public void changedUpdate(DocumentEvent e) { actualizarTabla(); }
        });
        agregarFila(arriba, txtBuscar, 1, 12);

        // Chips de filtro por etiqueta
        JPanel panelChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelChips.setOpaque(false);
        crearChip(panelChips, "Todas");
        for (String etiqueta : Contacto.ETIQUETAS) {
            crearChip(panelChips, etiqueta);
        }
        agregarFila(arriba, panelChips, 2, 12);

        panel.add(arriba, BorderLayout.NORTH);

        // ----- Centro: la tabla -----
        modelo = new DefaultTableModel(new String[]{"Nombre", "Teléfono", "Correo", "Usuario", "Etiquetas"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false; // la edición se hace desde el formulario
            }
        };
        tabla = new JTable(modelo);
        tabla.setBackground(PANEL);
        tabla.setForeground(TEXTO);
        tabla.setFont(FUENTE);
        tabla.setRowHeight(36);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setAutoCreateRowSorter(true); // clic en el encabezado para ordenar
        tabla.setDefaultRenderer(Object.class, new RenderizadorCeldas());

        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setReorderingAllowed(false);
        encabezado.setBackground(CAMPO);
        encabezado.setPreferredSize(new Dimension(0, 38));
        encabezado.setDefaultRenderer(new RenderizadorEncabezado());

        // Al seleccionar una fila, sus datos pasan al formulario para editarlos
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || cargandoTabla) {
                return;
            }
            int fila = tabla.getSelectedRow();
            if (fila >= 0) {
                cargarEnFormulario(visibles.get(tabla.convertRowIndexToModel(fila)));
            }
        });

        // Tecla Supr para eliminar
        tabla.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "borrar");
        tabla.getActionMap().put("borrar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new LineBorder(BORDE, 1, true));
        scroll.getViewport().setBackground(PANEL);
        scroll.getVerticalScrollBar().setUI(new ScrollBarOscuro());
        scroll.getHorizontalScrollBar().setUI(new ScrollBarOscuro());
        JPanel esquina = new JPanel();
        esquina.setBackground(CAMPO);
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, esquina);
        panel.add(scroll, BorderLayout.CENTER);

        // ----- Abajo: contador y botón eliminar -----
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.setOpaque(false);

        lblContador = new JLabel(" ");
        lblContador.setFont(FUENTE);
        lblContador.setForeground(TEXTO_SUAVE);
        abajo.add(lblContador, BorderLayout.WEST);

        JLabel ayuda = new JLabel("Selecciona un contacto para editarlo   ");
        ayuda.setFont(FUENTE);
        ayuda.setForeground(TEXTO_SUAVE);

        btnEliminar = new BotonRedondo("Eliminar contacto", ROJO);
        btnEliminar.addActionListener(e -> eliminarSeleccionado());

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        derecha.setOpaque(false);
        derecha.add(ayuda);
        derecha.add(btnEliminar);
        abajo.add(derecha, BorderLayout.EAST);

        panel.add(abajo, BorderLayout.SOUTH);
        return panel;
    }

    private void crearChip(JPanel contenedor, String nombre) {
        BotonRedondo chip = new BotonRedondo(nombre, CAMPO);
        chip.setBorder(new EmptyBorder(7, 14, 7, 14));
        chip.addActionListener(e -> {
            filtroEtiqueta = nombre.equals("Todas") ? null : nombre;
            actualizarTabla();
        });
        chips.put(nombre, chip);
        contenedor.add(chip);
    }

    /** Pinta el chip activo con color y muestra cuántos contactos tiene cada etiqueta. */
    private void actualizarChips() {
        for (Map.Entry<String, BotonRedondo> entrada : chips.entrySet()) {
            String nombre = entrada.getKey();
            BotonRedondo chip = entrada.getValue();
            String etiqueta = nombre.equals("Todas") ? null : nombre;
            boolean activo = (filtroEtiqueta == null && etiqueta == null)
                    || (filtroEtiqueta != null && filtroEtiqueta.equals(etiqueta));

            chip.setText(nombre + "  " + gestor.contarPorEtiqueta(etiqueta));
            chip.setBackground(activo ? (etiqueta == null ? ACENTO : colorEtiqueta(etiqueta)) : CAMPO);
            chip.setForeground(activo ? Color.WHITE : TEXTO_SUAVE);
        }
    }

    // =====================================================================
    //  LÓGICA: guardar, editar, eliminar
    // =====================================================================
    private void guardarContacto() {
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String usuario = txtUsuario.getText().trim();
        List<String> etiquetas = etiquetasSeleccionadas();

        // ----- Validaciones -----
        if (nombre.isEmpty()) {
            mostrarMensaje("El nombre es obligatorio.", true);
            txtNombre.requestFocus();
            return;
        }
        if (!telefono.matches("\\+?[0-9 ()\\-]{7,20}")) {
            mostrarMensaje("El teléfono no es válido.", true);
            txtTelefono.requestFocus();
            return;
        }
        if (!correo.isEmpty() && !correo.matches("^[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+$")) {
            mostrarMensaje("El correo no es válido.", true);
            txtCorreo.requestFocus();
            return;
        }
        if (!usuario.isEmpty() && gestor.existeUsuario(usuario, contactoEnEdicion)) {
            mostrarMensaje("Ese usuario ya existe.", true);
            txtUsuario.requestFocus();
            return;
        }
        if (etiquetas.isEmpty()) {
            mostrarMensaje("Elige al menos una etiqueta.", true);
            return;
        }

        // ----- Crear o actualizar -----
        if (contactoEnEdicion == null) {
            gestor.agregar(new Contacto(nombre, telefono, correo, usuario, etiquetas));
            finalizarCambio("Contacto guardado.");
        } else {
            contactoEnEdicion.setNombre(nombre);
            contactoEnEdicion.setTelefono(telefono);
            contactoEnEdicion.setCorreo(correo);
            contactoEnEdicion.setUsuario(usuario);
            contactoEnEdicion.setEtiquetas(etiquetas);
            finalizarCambio("Contacto actualizado.");
        }
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarMensaje("Selecciona un contacto primero.", true);
            return;
        }
        Contacto contacto = visibles.get(tabla.convertRowIndexToModel(fila));
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar a " + contacto.getNombre() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            gestor.eliminar(contacto);
            finalizarCambio("Contacto eliminado.");
        }
    }

    /** Guarda en el archivo, limpia el formulario y refresca la tabla. */
    private void finalizarCambio(String textoOk) {
        boolean ok = gestor.guardar();
        limpiarFormulario();
        actualizarTabla();
        mostrarMensaje(ok ? textoOk : "No se pudo escribir el archivo.", !ok);
    }

    private List<String> etiquetasSeleccionadas() {
        List<String> lista = new ArrayList<>();
        for (Map.Entry<String, JCheckBox> e : checks.entrySet()) {
            if (e.getValue().isSelected()) {
                lista.add(e.getKey());
            }
        }
        return lista;
    }

    private void cargarEnFormulario(Contacto c) {
        contactoEnEdicion = c;
        txtNombre.setText(c.getNombre());
        txtTelefono.setText(c.getTelefono());
        txtCorreo.setText(c.getCorreo());
        txtUsuario.setText(c.getUsuario());
        for (Map.Entry<String, JCheckBox> e : checks.entrySet()) {
            e.getValue().setSelected(c.tieneEtiqueta(e.getKey()));
        }
        lblTituloForm.setText("Editando contacto");
        btnGuardar.setText("Actualizar contacto");
        btnLimpiar.setText("Cancelar");
        mostrarMensaje(" ", false);
    }

    private void limpiarFormulario() {
        contactoEnEdicion = null;
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtUsuario.setText("");
        for (JCheckBox cb : checks.values()) {
            cb.setSelected(false);
        }
        lblTituloForm.setText("Nuevo contacto");
        btnGuardar.setText("Guardar contacto");
        btnLimpiar.setText("Limpiar");
        tabla.clearSelection();
        mostrarMensaje(" ", false);
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setForeground(esError ? ROJO_CLARO : VERDE_CLARO);
    }

    /** Vuelve a llenar la tabla aplicando el filtro de etiqueta y el texto de búsqueda. */
    private void actualizarTabla() {
        cargandoTabla = true;
        visibles = gestor.filtrar(filtroEtiqueta, txtBuscar.getText().trim());
        modelo.setRowCount(0);
        for (Contacto c : visibles) {
            modelo.addRow(new Object[]{
                    c.getNombre(), c.getTelefono(), c.getCorreo(), c.getUsuario(), c.etiquetasComoTexto()
            });
        }
        // Si se está editando un contacto que sigue visible, se vuelve a marcar su fila
        if (contactoEnEdicion != null) {
            int indice = visibles.indexOf(contactoEnEdicion);
            if (indice >= 0) {
                int vista = tabla.convertRowIndexToView(indice);
                tabla.setRowSelectionInterval(vista, vista);
            }
        }
        cargandoTabla = false;

        lblContador.setText("Mostrando " + visibles.size() + " de " + gestor.total() + " contactos");
        actualizarChips();
    }

    // =====================================================================
    //  ESTILO: colores y componentes personalizados para el tema oscuro
    // =====================================================================
    static Color colorEtiqueta(String etiqueta) {
        switch (etiqueta) {
            case "Logística":   return new Color(255, 170, 60);
            case "Social":      return new Color(240, 100, 160);
            case "Universidad": return new Color(90, 170, 255);
            case "Trabajo":     return new Color(80, 200, 140);
            default:            return ACENTO;
        }
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    /** Botón con esquinas redondeadas y efecto al pasar el mouse. */
    private static class BotonRedondo extends JButton {
        BotonRedondo(String texto, Color fondo) {
            super(texto);
            setBackground(fondo);
            setForeground(Color.WHITE);
            setFont(FUENTE_NEGRITA);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setBorder(new EmptyBorder(10, 16, 10, 16));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = getBackground();
            if (getModel().isPressed()) {
                c = c.darker();
            } else if (getModel().isRollover()) {
                c = c.brighter();
            }
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Casilla de verificación cuadrada y del color de la etiqueta. */
    private static class IconoCheck implements Icon {
        private final Color color;

        IconoCheck(Color color) {
            this.color = color;
        }

        public int getIconWidth()  { return 18; }
        public int getIconHeight() { return 18; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (((AbstractButton) c).isSelected()) {
                g2.setColor(color);
                g2.fillRoundRect(x, y, 18, 18, 6, 6);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 4, y + 9, x + 8, y + 13);
                g2.drawLine(x + 8, y + 13, x + 14, y + 5);
            } else {
                g2.setColor(CAMPO);
                g2.fillRoundRect(x, y, 18, 18, 6, 6);
                g2.setColor(BORDE);
                g2.drawRoundRect(x, y, 17, 17, 6, 6);
            }
            g2.dispose();
        }
    }

    /** Dibuja las celdas de la tabla: filas alternas y etiquetas con color. */
    private static class RenderizadorCeldas extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(t, valor, seleccionada, false, fila, columna);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            if (seleccionada) {
                setBackground(SELECCION);
                setForeground(Color.WHITE);
            } else {
                setBackground(fila % 2 == 0 ? PANEL : FILA_ALTERNA);
                setForeground(TEXTO);
            }
            // Columna 4 = etiquetas: cada una se pinta con su color
            if (columna == 4 && !seleccionada && valor != null && !valor.toString().isEmpty()) {
                StringBuilder html = new StringBuilder("<html>");
                String[] partes = valor.toString().split(", ");
                for (int i = 0; i < partes.length; i++) {
                    html.append("<b><font color='").append(hex(colorEtiqueta(partes[i]))).append("'>")
                            .append(partes[i]).append("</font></b>");
                    if (i < partes.length - 1) {
                        html.append("<font color='#888888'>, </font>");
                    }
                }
                html.append("</html>");
                setText(html.toString());
            }
            return this;
        }
    }

    /** Encabezado oscuro de la tabla, con flecha de orden. */
    private static class RenderizadorEncabezado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(t, valor, false, false, fila, columna);
            String flecha = "";
            RowSorter<?> sorter = t.getRowSorter();
            if (sorter != null && !sorter.getSortKeys().isEmpty()) {
                RowSorter.SortKey clave = sorter.getSortKeys().get(0);
                if (clave.getColumn() == columna) {
                    if (clave.getSortOrder() == SortOrder.ASCENDING) {
                        flecha = "  ▲";
                    } else if (clave.getSortOrder() == SortOrder.DESCENDING) {
                        flecha = "  ▼";
                    }
                }
            }
            setText(valor + flecha);
            setBackground(CAMPO);
            setForeground(TEXTO_SUAVE);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setBorder(new EmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

    /** Barra de desplazamiento delgada y oscura. */
    private static class ScrollBarOscuro extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return botonVacio();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return botonVacio();
        }

        private JButton botonVacio() {
            JButton b = new JButton();
            Dimension cero = new Dimension(0, 0);
            b.setPreferredSize(cero);
            b.setMinimumSize(cero);
            b.setMaximumSize(cero);
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(PANEL);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(90, 90, 115));
            g2.fillRoundRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6, 8, 8);
            g2.dispose();
        }
    }

    /** Colores oscuros para los cuadros de diálogo (confirmar eliminación). */
    private static void configurarTema() {
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Button.background", ACENTO);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.select", ACENTO.darker());
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
    }

    public static void main(String[] args) {
        try {
            // Metal se ve igual en todos los sistemas y respeta los colores personalizados
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorada) {
            // si falla, se usa el aspecto por defecto
        }
        configurarTema();
        SwingUtilities.invokeLater(() -> new CentroContactos().setVisible(true));
    }
}