package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import logica.ReporteVentas;
import logica.SugerenciaReposicion;
import logica.Validador;
import modelo.Producto;
import modelo.Venta;
import persistencia.GestorCSV;

public class VentanaPrincipal extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName());

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    private final GestorCSV gestorCSV = new GestorCSV();
    private final List<Producto> productos = new ArrayList<>();
    private final List<Venta> ventas = new ArrayList<>();

    private JTextField txtCodigo;
    private JTextField txtNombre;
    private JTextField txtPrecio;
    private JTextField txtStockActual;
    private JTextField txtStockMinimo;
    private JTextField txtBuscar;
    private JTable tablaProductos;
    private DefaultTableModel modeloProductos;
    private JButton btnGuardarNuevo;
    private JButton btnGuardarCambios;

    private JComboBox<Producto> comboProductos;
    private JTextField txtCantidadVenta;
    private JTextField txtFechaVenta;
    private JLabel lblTotalCalculado;
    private JTable tablaVentas;
    private DefaultTableModel modeloVentas;

    private JTextField txtFechaInicioReporte;
    private JTextField txtFechaFinReporte;
    private JButton btnGenerarReporte;
    private JLabel lblTotalReporte;
    private JTable tablaTopCinco;
    private DefaultTableModel modeloTopCinco;

    private JTextField txtDiasPedido;
    private JLabel lblMensajeSugerencia;
    private DefaultTableModel modeloSugerencias;

    public VentanaPrincipal() {
        initComponents();
        configurarInterfazCafeStock();
        cargarDatosDesdeCSV();
    }

    private void configurarInterfazCafeStock() {
        setTitle("CafeStock - Equipo 2 (Escenario A)");
        setSize(920, 620);
        setLocationRelativeTo(null);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Productos (HU-A1 / HU-A2)", crearPanelProductos());
        pestanas.addTab("Ventas (HU-A3)", crearPanelVentas());
        pestanas.addTab("Reporte de Ventas (HU-A4)", crearPanelReporteVentas());
        pestanas.addTab("Sugerencia de Reposicion (HU-A5)", crearPanelSugerencia());

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(pestanas, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void cargarDatosDesdeCSV() {
        productos.clear();
        productos.addAll(gestorCSV.cargarProductos());

        ventas.clear();
        ventas.addAll(gestorCSV.cargarVentas());

        filtrarTablaProductos();
        refrescarComboProductos();
        refrescarTablaVentas();
    }

    private JPanel crearPanelProductos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Registro y Edicion de Productos"));

        txtCodigo = new JTextField();
        txtNombre = new JTextField();
        txtPrecio = new JTextField();
        txtStockActual = new JTextField();
        txtStockMinimo = new JTextField();

        form.add(new JLabel("Codigo (unico):"));
        form.add(txtCodigo);
        form.add(new JLabel("Nombre:"));
        form.add(txtNombre);
        form.add(new JLabel("Precio de venta (USD):"));
        form.add(txtPrecio);
        form.add(new JLabel("Stock actual:"));
        form.add(txtStockActual);
        form.add(new JLabel("Stock minimo:"));
        form.add(txtStockMinimo);

        btnGuardarNuevo = new JButton("Registrar Producto");
        btnGuardarCambios = new JButton("Guardar Cambios");
        JButton btnLimpiar = new JButton("Limpiar / Nuevo");
        btnGuardarCambios.setEnabled(false);

        btnGuardarNuevo.addActionListener(e -> registrarProductoUI());
        btnGuardarCambios.addActionListener(e -> guardarCambiosProductoUI());
        btnLimpiar.addActionListener(e -> limpiarCamposProducto());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnGuardarCambios);
        panelBotones.add(btnGuardarNuevo);

        JPanel superior = new JPanel(new BorderLayout(5, 5));
        superior.add(form, BorderLayout.CENTER);
        superior.add(panelBotones, BorderLayout.SOUTH);

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Buscar (codigo o nombre):"));
        txtBuscar = new JTextField(24);
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarTablaProductos(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarTablaProductos(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarTablaProductos(); }
        });
        panelBusqueda.add(txtBuscar);

        modeloProductos = new DefaultTableModel(
                new Object[]{"Codigo", "Nombre", "Precio (USD)", "Stock Actual", "Stock Minimo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProductos = new JTable(modeloProductos);
        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarProductoParaEditar();
            }
        });

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(panelBusqueda, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelVentas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formVenta = new JPanel(new GridLayout(4, 2, 8, 8));
        formVenta.setBorder(BorderFactory.createTitledBorder("Registro de Ventas"));

        comboProductos = new JComboBox<>();
        txtCantidadVenta = new JTextField();
        txtFechaVenta = new JTextField(LocalDate.now().format(DATE_FMT));
        lblTotalCalculado = new JLabel("$0.00");
        lblTotalCalculado.setFont(lblTotalCalculado.getFont().deriveFont(Font.BOLD, 15f));

        comboProductos.addActionListener(e -> calcularTotalVenta());
        txtCantidadVenta.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { calcularTotalVenta(); }
            @Override
            public void removeUpdate(DocumentEvent e) { calcularTotalVenta(); }
            @Override
            public void changedUpdate(DocumentEvent e) { calcularTotalVenta(); }
        });

        formVenta.add(new JLabel("Producto:"));
        formVenta.add(comboProductos);
        formVenta.add(new JLabel("Cantidad:"));
        formVenta.add(txtCantidadVenta);
        formVenta.add(new JLabel("Fecha (AAAA-MM-DD):"));
        formVenta.add(txtFechaVenta);
        formVenta.add(new JLabel("Total calculado (USD):"));
        formVenta.add(lblTotalCalculado);

        JButton btnRegistrarVenta = new JButton("Registrar Venta");
        btnRegistrarVenta.addActionListener(e -> registrarVentaUI());

        JPanel panelBtnVenta = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBtnVenta.add(btnRegistrarVenta);

        JPanel superiorVenta = new JPanel(new BorderLayout(5, 5));
        superiorVenta.add(formVenta, BorderLayout.CENTER);
        superiorVenta.add(panelBtnVenta, BorderLayout.SOUTH);

        modeloVentas = new DefaultTableModel(
                new Object[]{"Numero", "Fecha", "Codigo", "Producto", "Cantidad", "Total (USD)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaVentas = new JTable(modeloVentas);

        panel.add(superiorVenta, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelReporteVentas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formReporte = new JPanel(new GridLayout(3, 2, 8, 8));
        formReporte.setBorder(BorderFactory.createTitledBorder("Reporte de Ventas por Rango de Fechas"));

        String hoy = LocalDate.now().format(DATE_FMT);
        txtFechaInicioReporte = new JTextField(hoy);
        txtFechaFinReporte = new JTextField(hoy);
        lblTotalReporte = new JLabel("$0.00");
        lblTotalReporte.setFont(lblTotalReporte.getFont().deriveFont(Font.BOLD, 15f));

        formReporte.add(new JLabel("Fecha inicial (AAAA-MM-DD):"));
        formReporte.add(txtFechaInicioReporte);
        formReporte.add(new JLabel("Fecha final (AAAA-MM-DD):"));
        formReporte.add(txtFechaFinReporte);
        formReporte.add(new JLabel("Total vendido en el periodo (USD):"));
        formReporte.add(lblTotalReporte);

        btnGenerarReporte = new JButton("Generar Reporte");
        btnGenerarReporte.addActionListener(e -> generarReporteUI());

        JPanel panelBtnReporte = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBtnReporte.add(btnGenerarReporte);

        JPanel superiorReporte = new JPanel(new BorderLayout(5, 5));
        superiorReporte.add(formReporte, BorderLayout.CENTER);
        superiorReporte.add(panelBtnReporte, BorderLayout.SOUTH);

        modeloTopCinco = new DefaultTableModel(
                new Object[]{"Posicion", "Codigo", "Producto"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaTopCinco = new JTable(modeloTopCinco);

        JPanel panelTabla = new JPanel(new BorderLayout(5, 5));
        panelTabla.setBorder(BorderFactory.createTitledBorder("Top 5 Productos Mas Vendidos"));
        panelTabla.add(new JScrollPane(tablaTopCinco), BorderLayout.CENTER);

        panel.add(superiorReporte, BorderLayout.NORTH);
        panel.add(panelTabla, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelSugerencia() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtDiasPedido = new JTextField(8);
        JButton btnCalcular = new JButton("Calcular");
        btnCalcular.addActionListener(e -> validarDiasPedidoUI());

        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formulario.add(new JLabel("Dias hasta el proximo pedido (1 a 30):"));
        formulario.add(txtDiasPedido);
        formulario.add(btnCalcular);

        lblMensajeSugerencia = new JLabel(" ");

        JPanel superior = new JPanel(new BorderLayout(5, 5));
        superior.setBorder(BorderFactory.createTitledBorder("Sugerencia de Reposicion"));
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(lblMensajeSugerencia, BorderLayout.SOUTH);

        modeloSugerencias = new DefaultTableModel(new Object[]{"Producto", "Unidades sugeridas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        panel.add(superior, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(modeloSugerencias)), BorderLayout.CENTER);
        return panel;
    }

    private void validarDiasPedidoUI() {
        modeloSugerencias.setRowCount(0);
        String dias = txtDiasPedido.getText().trim();

        if (dias.isEmpty()) {
            mostrarMensajeSugerencia("Ingrese los dias hasta el proximo pedido.");
            return;
        }

        int diasPedido;
        try {
            SugerenciaReposicion.validarDias(dias);
            diasPedido = Integer.parseInt(dias);
        } catch (NumberFormatException ex) {
            mostrarMensajeSugerencia("Ingrese un numero entero entre 1 y 30.");
            return;
        } catch (IllegalArgumentException ex) {
            mostrarMensajeSugerencia(ex.getMessage());
            return;
        }

        LocalDate fin = LocalDate.now();
        LocalDate inicio = fin.minusDays(6);

        for (Producto p : productos) {
            List<Venta> ventasProducto = filtrarVentasPorProducto(p.getCodigo());
            int sugerencia = SugerenciaReposicion.calcularSugerenciaPorRango(
                    ventasProducto,
                    inicio,
                    fin,
                    diasPedido,
                    p.getStockActual()
            );
            modeloSugerencias.addRow(new Object[]{p.getNombre(), sugerencia});
        }

        lblMensajeSugerencia.setForeground(java.awt.Color.GRAY);
        lblMensajeSugerencia.setText("Ventana: " + inicio.format(DATE_FMT) + " a " + fin.format(DATE_FMT));
    }

    private List<Venta> filtrarVentasPorProducto(String codigoProducto) {
        List<Venta> filtradas = new ArrayList<>();
        for (Venta v : ventas) {
            if (v.getCodigoProducto().equals(codigoProducto)) {
                filtradas.add(v);
            }
        }
        return filtradas;
    }

    private void mostrarMensajeSugerencia(String mensaje) {
        lblMensajeSugerencia.setForeground(java.awt.Color.RED);
        lblMensajeSugerencia.setText(mensaje);
    }

    private void generarReporteUI() {
        lblTotalReporte.setText("$0.00");
        modeloTopCinco.setRowCount(0);

        String inicioStr = txtFechaInicioReporte.getText().trim();
        String finStr = txtFechaFinReporte.getText().trim();
        if (inicioStr.isEmpty() || finStr.isEmpty()) {
            mostrarAviso("Ingrese la fecha inicial y la fecha final.");
            return;
        }

        LocalDate inicio;
        LocalDate fin;
        try {
            inicio = LocalDate.parse(inicioStr, DATE_FMT);
            fin = LocalDate.parse(finStr, DATE_FMT);
        } catch (DateTimeParseException ex) {
            mostrarAviso("Las fechas deben ser validas y tener el formato AAAA-MM-DD (ej. 2026-12-22).");
            return;
        }
        if (inicio.isAfter(fin)) {
            mostrarAviso("La fecha inicial no puede ser posterior a la fecha final.");
            return;
        }

        String mensaje = ReporteVentas.obtenerMensajeReporte(ventas, inicio, fin);
        if (!mensaje.isEmpty()) {
            JOptionPane.showMessageDialog(this, mensaje, "Reporte de ventas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        double total = ReporteVentas.calcularTotalPorRango(ventas, inicio, fin);
        lblTotalReporte.setText(String.format(Locale.US, "$%.2f", total));

        int posicion = 1;
        for (String codigo : ReporteVentas.obtenerTopCincoProductos(ventas, inicio, fin)) {
            modeloTopCinco.addRow(new Object[]{posicion++, codigo, buscarNombreProducto(codigo)});
        }
    }

    private String buscarNombreProducto(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equals(codigo)) {
                return p.getNombre();
            }
        }
        return "";
    }

    private void registrarProductoUI() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String precioStr = txtPrecio.getText().trim();
        String stockStr = txtStockActual.getText().trim();
        String stockMinStr = txtStockMinimo.getText().trim();

        String error = Validador.validarProducto(
                codigo, nombre, precioStr, stockStr, stockMinStr, productos, false
        );
        if (error != null) {
            mostrarAviso(error);
            return;
        }

        double precio = Double.parseDouble(precioStr.replace(',', '.'));
        int stockActual = Integer.parseInt(stockStr);
        int stockMinimo = Integer.parseInt(stockMinStr);

        Producto nuevo = new Producto(codigo, nombre, precio, stockActual, stockMinimo);
        productos.add(nuevo);
        gestorCSV.guardarProductos(productos);

        filtrarTablaProductos();
        refrescarComboProductos();
        limpiarCamposProducto();
        JOptionPane.showMessageDialog(this, "Producto guardado correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void seleccionarProductoParaEditar() {
        int fila = tablaProductos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        String codigo = modeloProductos.getValueAt(fila, 0).toString();
        for (Producto p : productos) {
            if (p.getCodigo().equals(codigo)) {
                txtCodigo.setText(p.getCodigo());
                txtCodigo.setEditable(false);
                txtNombre.setText(p.getNombre());
                txtPrecio.setText(String.valueOf(p.getPrecioVenta()));
                txtStockActual.setText(String.valueOf(p.getStockActual()));
                txtStockMinimo.setText(String.valueOf(p.getStockMinimo()));
                btnGuardarNuevo.setEnabled(false);
                btnGuardarCambios.setEnabled(true);
                break;
            }
        }
    }

    private void guardarCambiosProductoUI() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String precioStr = txtPrecio.getText().trim();
        String stockStr = txtStockActual.getText().trim();
        String stockMinStr = txtStockMinimo.getText().trim();

        String error = Validador.validarProducto(
                codigo, nombre, precioStr, stockStr, stockMinStr, productos, true
        );
        if (error != null) {
            mostrarAviso(error);
            return;
        }

        double precio = Double.parseDouble(precioStr.replace(',', '.'));
        int stockActual = Integer.parseInt(stockStr);
        int stockMinimo = Integer.parseInt(stockMinStr);

        for (Producto p : productos) {
            if (p.getCodigo().equals(codigo)) {
                p.setNombre(nombre);
                p.setPrecioVenta(precio);
                p.setStockActual(stockActual);
                p.setStockMinimo(stockMinimo);
                break;
            }
        }

        gestorCSV.guardarProductos(productos);
        filtrarTablaProductos();
        refrescarComboProductos();
        limpiarCamposProducto();
        JOptionPane.showMessageDialog(this, "Cambios guardados correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void limpiarCamposProducto() {
        txtCodigo.setText("");
        txtCodigo.setEditable(true);
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStockActual.setText("");
        txtStockMinimo.setText("");
        tablaProductos.clearSelection();
        btnGuardarNuevo.setEnabled(true);
        btnGuardarCambios.setEnabled(false);
    }

    private void filtrarTablaProductos() {
        if (modeloProductos == null) {
            return;
        }
        String filtro = txtBuscar != null ? txtBuscar.getText().trim().toLowerCase() : "";
        modeloProductos.setRowCount(0);
        for (Producto p : productos) {
            if (filtro.isEmpty()
                    || p.getCodigo().toLowerCase().contains(filtro)
                    || p.getNombre().toLowerCase().contains(filtro)) {
                modeloProductos.addRow(new Object[]{
                        p.getCodigo(),
                        p.getNombre(),
                        String.format(Locale.US, "%.2f", p.getPrecioVenta()),
                        p.getStockActual(),
                        p.getStockMinimo()
                });
            }
        }
    }

    private void refrescarComboProductos() {
        if (comboProductos == null) {
            return;
        }
        Producto anterior = (Producto) comboProductos.getSelectedItem();
        String codigoAnterior = anterior != null ? anterior.getCodigo() : null;

        comboProductos.removeAllItems();
        for (Producto p : productos) {
            comboProductos.addItem(p);
            if (codigoAnterior != null && codigoAnterior.equals(p.getCodigo())) {
                comboProductos.setSelectedItem(p);
            }
        }
        calcularTotalVenta();
    }

    private void calcularTotalVenta() {
        if (comboProductos == null || txtCantidadVenta == null || lblTotalCalculado == null) {
            return;
        }
        Producto prod = (Producto) comboProductos.getSelectedItem();
        String cantTexto = txtCantidadVenta.getText().trim();
        if (prod == null || cantTexto.isEmpty()) {
            lblTotalCalculado.setText("$0.00");
            return;
        }
        try {
            int cant = Integer.parseInt(cantTexto);
            if (cant <= 0) {
                lblTotalCalculado.setText("$0.00");
                return;
            }
            lblTotalCalculado.setText(String.format(Locale.US, "$%.2f", prod.getPrecioVenta() * cant));
        } catch (NumberFormatException ex) {
            lblTotalCalculado.setText("Invalido");
        }
    }

    private void registrarVentaUI() {
        Producto prod = (Producto) comboProductos.getSelectedItem();
        String cantStr = txtCantidadVenta.getText().trim();
        String fecha = txtFechaVenta.getText().trim();

        String error = Validador.validarVenta(prod, cantStr, fecha);
        if (error != null) {
            mostrarAviso(error);
            return;
        }

        int cant = Integer.parseInt(cantStr);
        double total = Math.round(prod.getPrecioVenta() * cant * 100.0) / 100.0;

        int maxNumero = 0;
        for (Venta v : ventas) {
            if (v.getNumero() > maxNumero) {
                maxNumero = v.getNumero();
            }
        }
        int nuevoNumero = maxNumero + 1;

        prod.setStockActual(prod.getStockActual() - cant);
        Venta nuevaVenta = new Venta(
                nuevoNumero,
                fecha,
                prod.getCodigo(),
                prod.getNombre(),
                cant,
                total
        );
        ventas.add(nuevaVenta);

        gestorCSV.guardarProductos(productos);
        gestorCSV.guardarVentas(ventas);

        txtCantidadVenta.setText("");
        filtrarTablaProductos();
        refrescarComboProductos();
        refrescarTablaVentas();
        JOptionPane.showMessageDialog(this, "Venta registrada y stock actualizado.", "Exito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refrescarTablaVentas() {
        if (modeloVentas == null) {
            return;
        }
        modeloVentas.setRowCount(0);
        for (Venta v : ventas) {
            modeloVentas.addRow(new Object[]{
                    v.getNumero(),
                    v.getFecha(),
                    v.getCodigoProducto(),
                    v.getNombreProducto(),
                    v.getCantidad(),
                    String.format(Locale.US, "%.2f", v.getTotal())
            });
        }
    }

    private void mostrarAviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 300, Short.MAX_VALUE)
        );
        pack();
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }


        java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}