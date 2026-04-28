package com.example;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

class Producto {
    String id, nombre, descripcion;
    double precio;
    int stock;

    public Producto(String id, String nombre, String descripcion, double precio, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
    }
}

class Pedido {
    static int contador = 1;
    int idPedido;
    List<Producto> items;
    double total;

    public Pedido(List<Producto> items, double total) {
        this.idPedido = contador++;
        this.items = new ArrayList<>(items);
        this.total = total;
    }
}

// VISTA Y CONTROLADOR
public class AppScrum extends JFrame {
    private List<Producto> catalogo = new ArrayList<>();
    private List<Producto> carrito = new ArrayList<>();
    private List<Pedido> pedidosRecibidos = new ArrayList<>();
    
    private DefaultTableModel modeloCatalogo;
    private DefaultTableModel modeloCarrito;
    private DefaultTableModel modeloAdminPedidos;
    
    private JLabel lblTotal;

    public AppScrum() {
        setTitle("Sistema de Ventas");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Inicializar los modelos primero
        modeloCatalogo = new DefaultTableModel(new Object[]{"ID", "Nombre", "Precio", "Stock"}, 0);
        modeloCarrito = new DefaultTableModel(new Object[]{"Producto", "Precio"}, 0);
        modeloAdminPedidos = new DefaultTableModel(new Object[]{"ID Pedido", "Items", "Total"}, 0);

        // Crear la interfaz
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Panel Admin (Empresa)", crearPanelAdmin());
        tabs.add("Tienda (Cliente)", crearPanelCliente());
        
        add(tabs);
        setLocationRelativeTo(null); 
        setVisible(true);
    }

    private JPanel crearPanelAdmin() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Registro de Productos"));
        
        JTextField txtNom = new JTextField();
        JTextField txtDesc = new JTextField();
        JTextField txtPrecio = new JTextField();
        JTextField txtStock = new JTextField();
        JButton btnGuardar = new JButton("Registrar Producto");

        form.add(new JLabel("Nombre:")); form.add(txtNom);
        form.add(new JLabel("Descripción:")); form.add(txtDesc);
        form.add(new JLabel("Precio:")); form.add(txtPrecio);
        form.add(new JLabel("Stock:")); form.add(txtStock);
        form.add(new JLabel("")); form.add(btnGuardar);

        JTable tablaAdminProd = new JTable(modeloCatalogo);
        JTable tablaAdminPedidos = new JTable(modeloAdminPedidos);

        btnGuardar.addActionListener(e -> {
            try {
                String id = "P" + (catalogo.size() + 1);
                double precio = Double.parseDouble(txtPrecio.getText());
                int stock = Integer.parseInt(txtStock.getText());
                
                Producto p = new Producto(id, txtNom.getText(), txtDesc.getText(), precio, stock);
                catalogo.add(p);
                
                modeloCatalogo.addRow(new Object[]{p.id, p.nombre, p.precio, p.stock});
                
                txtNom.setText(""); txtDesc.setText(""); txtPrecio.setText(""); txtStock.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: Verifique los campos numéricos.");
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, 
                new JScrollPane(tablaAdminProd), new JScrollPane(tablaAdminPedidos));
        split.setDividerLocation(200);

        panel.add(form, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelCliente() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JTable tablaTienda = new JTable(modeloCatalogo);
        JTable tablaCarrito = new JTable(modeloCarrito);
        
        JButton btnAgregar = new JButton("Agregar Seleccionado al Carrito");
        btnAgregar.setBackground(new Color(100, 200, 100));

        btnAgregar.addActionListener(e -> {
            int fila = tablaTienda.getSelectedRow();
            if(fila >= 0){
                Producto p = catalogo.get(fila);
                carrito.add(p);
                modeloCarrito.addRow(new Object[]{p.nombre, p.precio});
                actualizarTotal();
                actualizarStock();
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un producto de la lista.");
            }
        });

        JPanel centro = new JPanel(new GridLayout(1, 2, 10, 10));
        centro.add(crearSeccionTabla(tablaTienda, "Catálogo Disponible"));
        centro.add(crearSeccionTabla(tablaCarrito, "Tu Carrito"));

        lblTotal = new JLabel("Total: $0.0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        JButton btnConfirmar = new JButton("Confirmar Compra");
        btnConfirmar.setBackground(new Color(100, 200, 100));
        btnConfirmar.addActionListener(e -> {
            if(carrito.isEmpty()) return;
            double monto = carrito.stream().mapToDouble(p -> p.precio).sum();
            Pedido n = new Pedido(new ArrayList<>(carrito), monto);
            pedidosRecibidos.add(n);
            modeloAdminPedidos.addRow(new Object[]{n.idPedido, n.items.size(), n.total});
            
            carrito.clear();
            modeloCarrito.setRowCount(0);
            actualizarTotal();
            JOptionPane.showMessageDialog(this, "Pedido enviado con éxito.");
        });

        panel.add(btnAgregar, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.add(lblTotal);
        sur.add(btnConfirmar);
        panel.add(sur, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearSeccionTabla(JTable tabla, String titulo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(titulo));
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return p;
    }

    private void actualizarTotal() {
        double total = carrito.stream().mapToDouble(p -> p.precio).sum();
        lblTotal.setText("Total: $" + total);
    }

    private void actualizarStock() {
        for (Producto p : carrito) {
            p.stock--;
        }
        modeloCatalogo.setRowCount(0);
        for (Producto p : catalogo) {
            modeloCatalogo.addRow(new Object[]{p.id, p.nombre, p.precio, p.stock});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppScrum());
    }
}