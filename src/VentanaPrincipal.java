import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private JTable tabla;
    private DefaultTableModel modelo;
    private JLabel lblTotal;
    private JComboBox<String> comboInventarios;
    private JTextField txtBuscar;
    private TableRowSorter<DefaultTableModel> sorter;

    private Map<String, List<Producto>> inventarios = new HashMap<>();
    private Map<String, List<String>> columnasPorInventario = new HashMap<>();
    private String inventarioActual;

    private final DecimalFormat formatoDinero = new DecimalFormat("$ #,##0.00");

    public VentanaPrincipal() {

        setTitle("Inventario");
        setSize(1100, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        crearPanelSuperior();
        crearTabla();
        crearPanelInferior();

        cargarEstado();
        reconstruirTabla();
    }

    private void crearPanelSuperior() {

        JPanel top = new JPanel();

        comboInventarios = new JComboBox<>();
        JButton btnNuevo = new JButton("Nuevo Inventario");
        JButton btnEliminarInventario = new JButton("Eliminar Inventario");
        JButton btnImportar = new JButton("Importar CSV");
        JButton btnExportar = new JButton("Exportar CSV");
        JButton btnAgregar = new JButton("Agregar");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar Filas");

        txtBuscar = new JTextField(15);

        top.add(new JLabel("Inventario:"));
        top.add(comboInventarios);
        top.add(btnNuevo);
        top.add(btnEliminarInventario);
        top.add(btnImportar);
        top.add(btnExportar);
        top.add(btnAgregar);
        top.add(btnEditar);
        top.add(btnEliminar);
        top.add(new JLabel("Buscar:"));
        top.add(txtBuscar);

        add(top, BorderLayout.NORTH);

        btnNuevo.addActionListener(e -> {
            String nombre = JOptionPane.showInputDialog(this, "Nombre:");
            if (nombre != null && !nombre.isBlank()) {
                inventarios.put(nombre, new ArrayList<>());
                columnasPorInventario.put(nombre, new ArrayList<>());
                comboInventarios.addItem(nombre);
                comboInventarios.setSelectedItem(nombre);
                inventarioActual = nombre;
                guardarEstado();
            }
        });

        btnEliminarInventario.addActionListener(e -> eliminarInventario());

        comboInventarios.addActionListener(e -> {
            if (comboInventarios.getSelectedItem() != null) {
                inventarioActual = comboInventarios.getSelectedItem().toString();
                reconstruirTabla();
                guardarEstado();
            }
        });

        btnImportar.addActionListener(e -> importarCSV());
        btnExportar.addActionListener(e -> exportarCSV());
        btnAgregar.addActionListener(e -> agregarProducto());
        btnEditar.addActionListener(e -> editarProducto());
        btnEliminar.addActionListener(e -> eliminarFilasSeleccionadas());

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
    }

    private void crearTabla() {

        modelo = new DefaultTableModel();
        tabla = new JTable(modelo);

        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        sorter = new TableRowSorter<>(modelo);
        tabla.setRowSorter(sorter);

        add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    private void crearPanelInferior() {
        lblTotal = new JLabel("Total: $ 0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        add(lblTotal, BorderLayout.SOUTH);
    }

    private void reconstruirTabla() {

        modelo.setRowCount(0);
        modelo.setColumnCount(0);

        if (inventarioActual == null ||
                !columnasPorInventario.containsKey(inventarioActual)) {
            lblTotal.setText("Total: $ 0.00");
            return;
        }

        List<String> columnas = columnasPorInventario.get(inventarioActual);

        for (String col : columnas) {
            modelo.addColumn(col);
        }

        List<Producto> lista = inventarios.get(inventarioActual);

        if (lista != null) {
            for (Producto p : lista) {

                Vector<String> fila = new Vector<>();

                for (String col : columnas) {
                    fila.add(p.get(col));
                }

                modelo.addRow(fila);
            }
        }

        sorter.setModel(modelo);
        filtrar();
        calcularTotal();
    }

    private void filtrar() {

        String texto = txtBuscar.getText();

        if (texto.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
        }

        calcularTotal();
    }

    private void calcularTotal() {

        double total = 0;

        List<String> columnas = columnasPorInventario.get(inventarioActual);
        List<Producto> lista = inventarios.get(inventarioActual);

        if (columnas == null || lista == null) {
            lblTotal.setText("Total: $ 0.00");
            return;
        }

        for (String col : columnas) {

            String lower = col.toLowerCase();

            if (lower.contains("precio") ||
                lower.contains("costo") ||
                lower.contains("valor")) {

                for (int i = 0; i < tabla.getRowCount(); i++) {
                    int modelIndex = tabla.convertRowIndexToModel(i);
                    Producto p = lista.get(modelIndex);
                    try {
                        String valor = p.get(col);
                        if (valor != null && !valor.isBlank()) {
                            total += Double.parseDouble(valor.replace("$","").replace(",","").trim());
                        }
                    } catch (Exception ignored) {}
                }
                break;
            }
        }

        lblTotal.setText("Total: " + formatoDinero.format(total));
    }

    private void editarProducto() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una fila para editar.");
            return;
        }

        if (tabla.getSelectedRows().length > 1) {
            JOptionPane.showMessageDialog(this,
                    "Solo puedes editar una fila a la vez.");
            return;
        }

        int filaReal = tabla.convertRowIndexToModel(fila);

        List<String> columnas =
                columnasPorInventario.get(inventarioActual);

        Producto producto =
                inventarios.get(inventarioActual).get(filaReal);

        JPanel panel = new JPanel(new GridLayout(columnas.size(), 2));
        Map<String, JTextField> campos = new HashMap<>();

        for (String col : columnas) {

            JTextField field =
                    new JTextField(producto.get(col));

            panel.add(new JLabel(col));
            panel.add(field);

            campos.put(col, field);
        }

        int opcion = JOptionPane.showConfirmDialog(
                this, panel, "Editar Producto",
                JOptionPane.OK_CANCEL_OPTION);

        if (opcion == JOptionPane.OK_OPTION) {

            for (String col : columnas) {
                producto.set(col, campos.get(col).getText());
            }

            reconstruirTabla();
            guardarEstado();
        }
    }

    private void eliminarFilasSeleccionadas() {

        int[] filas = tabla.getSelectedRows();

        if (filas.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una o más filas.");
            return;
        }

        List<Producto> lista = inventarios.get(inventarioActual);

        for (int i = filas.length - 1; i >= 0; i--) {
            int filaModelo = tabla.convertRowIndexToModel(filas[i]);
            lista.remove(filaModelo);
        }

        reconstruirTabla();
        guardarEstado();
    }

    private void eliminarInventario() {

        if (inventarioActual == null) return;

        if (inventarios.size() == 1) {
            JOptionPane.showMessageDialog(this,
                    "Debe existir al menos un inventario.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar el inventario '" + inventarioActual + "'?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        inventarios.remove(inventarioActual);
        columnasPorInventario.remove(inventarioActual);
        comboInventarios.removeItem(inventarioActual);

        inventarioActual = comboInventarios.getItemAt(0);
        comboInventarios.setSelectedIndex(0);

        reconstruirTabla();
        guardarEstado();
    }

private void importarCSV() {

    if (inventarioActual == null) return;

    JFileChooser chooser = new JFileChooser();

    if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {

        try (BufferedReader br =
                     new BufferedReader(new FileReader(chooser.getSelectedFile()))) {

            String header = br.readLine();
            if (header == null) return;

            String[] columnas = header.split(",");

            columnasPorInventario.put(inventarioActual,
                    new ArrayList<>(Arrays.asList(columnas)));

            List<Producto> lista = new ArrayList<>();
            String linea;

            while ((linea = br.readLine()) != null) {

                String[] datos = linea.split(",");

                Producto p = new Producto();

                for (int i = 0; i < columnas.length; i++) {
                    String valor = i < datos.length ? datos[i] : "";
                    p.set(columnas[i], valor);
                }

                lista.add(p);
            }

            inventarios.put(inventarioActual, lista);

            reconstruirTabla();
            guardarEstado();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al importar CSV");
        }
    }
}

private void exportarCSV() {

    if (inventarioActual == null) return;

    JFileChooser chooser = new JFileChooser();

    if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {

        try (PrintWriter pw =
                     new PrintWriter(chooser.getSelectedFile())) {

            List<String> columnas =
                    columnasPorInventario.get(inventarioActual);

            if (columnas == null || columnas.isEmpty()) return;

            pw.println(String.join(",", columnas));

            for (Producto p :
                    inventarios.get(inventarioActual)) {

                List<String> valores = new ArrayList<>();

                for (String col : columnas) {
                    valores.add(p.get(col));
                }

                pw.println(String.join(",", valores));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al exportar CSV");
        }
    }
}

private void agregarProducto() {

    List<String> columnas =
            columnasPorInventario.get(inventarioActual);

    if (columnas == null || columnas.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Importa un CSV primero.");
        return;
    }

    JPanel panel = new JPanel(new GridLayout(columnas.size(), 2));
    Map<String, JTextField> campos = new HashMap<>();

    for (String col : columnas) {

        JTextField field = new JTextField();

        panel.add(new JLabel(col));
        panel.add(field);

        campos.put(col, field);
    }

    int opcion = JOptionPane.showConfirmDialog(
            this, panel, "Nuevo Producto",
            JOptionPane.OK_CANCEL_OPTION);

    if (opcion == JOptionPane.OK_OPTION) {

        Producto p = new Producto();

        for (String col : columnas) {
            p.set(col, campos.get(col).getText());
        }

        inventarios.get(inventarioActual).add(p);

        reconstruirTabla();
        guardarEstado();
    }
}


    private void cargarEstado() {

        EstadoApp estado = Persistencia.cargar();

        if (estado != null) {

            inventarios = estado.inventarios != null ?
                    estado.inventarios : new HashMap<>();

            columnasPorInventario = estado.columnasPorInventario != null ?
                    estado.columnasPorInventario : new HashMap<>();

            inventarioActual = estado.inventarioActivo;

            for (String nombre : inventarios.keySet()) {
                comboInventarios.addItem(nombre);
            }
        }

        if (inventarios.isEmpty()) {
            inventarios.put("Principal", new ArrayList<>());
            columnasPorInventario.put("Principal", new ArrayList<>());
            inventarioActual = "Principal";
            comboInventarios.addItem("Principal");
        }

        comboInventarios.setSelectedItem(inventarioActual);
    }

    private void guardarEstado() {
        Persistencia.guardar(
                new EstadoApp(inventarios,
                        columnasPorInventario,
                        inventarioActual)
        );
    }
}
