import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class VentanaPrincipal extends JFrame {
    private final Plataforma p;
    private final DefaultTableModel mCat = modelo("ID", "Tipo", "Título", "Materia", "Estado", "Modalidad", "Propietario", "Detalle", "Disponible");
    private final DefaultTableModel mPres = modelo("Recurso", "Inicio", "Límite", "Tipo", "Estado");
    private final JTable tCat = new JTable(mCat), tPres = new JTable(mPres);
    private final JTextField txtBuscar = new JTextField(14), txtMateria = new JTextField(10);
    private final JCheckBox chkDisp = new JCheckBox("Solo disponibles");
    private List<Recurso> vistos = new ArrayList<>();
    private List<Prestamo> misPres = new ArrayList<>();

    public VentanaPrincipal(Plataforma p) {
        super("Red Educativa - " + p.getActual().getNombre());
        this.p = p;
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Catálogo", panelCatalogo());
        tabs.addTab("Publicar recurso", panelPublicar());
        tabs.addTab("Mis préstamos", panelPrestamos());
        add(tabs);
        setSize(900, 480); setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { p.guardar(); System.exit(0); }
        });
        refrescar();
    }

    private static DefaultTableModel modelo(String... cols) {
        return new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
    }

    private JPanel panelCatalogo() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton buscar = new JButton("Buscar"), pedir = new JButton("Solicitar seleccionado");
        top.add(new JLabel("Texto:")); top.add(txtBuscar);
        top.add(new JLabel("Materia:")); top.add(txtMateria);
        top.add(chkDisp); top.add(buscar);
        buscar.addActionListener(e -> refrescar());
        pedir.addActionListener(e -> {
            int i = tCat.getSelectedRow();
            if (i < 0) { JOptionPane.showMessageDialog(this, "Selecciona un recurso."); return; }
            JOptionPane.showMessageDialog(this, p.solicitar(vistos.get(i)));
            refrescar();
        });
        JPanel pan = new JPanel(new BorderLayout());
        pan.add(top, BorderLayout.NORTH);
        pan.add(new JScrollPane(tCat), BorderLayout.CENTER);
        pan.add(pedir, BorderLayout.SOUTH);
        return pan;
    }

    private JPanel panelPublicar() {
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Libro", "Calculadora", "Apunte"});
        JComboBox<String> estado = new JComboBox<>(new String[]{"Nuevo", "Bueno", "Regular", "Desgastado"});
        JComboBox<String> modal = new JComboBox<>(new String[]{"PRESTAMO", "DONACION", "INTERCAMBIO"});
        JTextField titulo = new JTextField(), materia = new JTextField(), extra = new JTextField();
        JLabel lblExtra = new JLabel("Autor:");
        tipo.addActionListener(e -> lblExtra.setText(new String[]{"Autor:", "Modelo:", "Tema:"}[tipo.getSelectedIndex()]));
        JPanel f = new JPanel(new GridLayout(0, 2, 6, 10));
        f.setBorder(BorderFactory.createEmptyBorder(20, 120, 20, 120));
        f.add(new JLabel("Tipo de recurso:")); f.add(tipo);
        f.add(new JLabel("Título:")); f.add(titulo);
        f.add(new JLabel("Materia:")); f.add(materia);
        f.add(new JLabel("Estado físico:")); f.add(estado);
        f.add(new JLabel("Modalidad:")); f.add(modal);
        f.add(lblExtra); f.add(extra);
        JButton pub = new JButton("Publicar");
        pub.addActionListener(e -> {
            String t = titulo.getText().trim(), m = materia.getText().trim(), x = extra.getText().trim();
            if (t.isEmpty() || m.isEmpty() || x.isEmpty() || (t + m + x).contains(";")) {
                JOptionPane.showMessageDialog(this, "Completa todos los campos (sin usar ';')."); return;
            }
            int id = p.siguienteIdRecurso();
            String dueno = p.getActual().getCorreo(), es = (String) estado.getSelectedItem(), mo = (String) modal.getSelectedItem();
            Recurso r;
            switch (tipo.getSelectedIndex()) {
                case 0: r = new Libro(id, t, m, es, mo, dueno, x); break;
                case 1: r = new Calculadora(id, t, m, es, mo, dueno, x); break;
                default: r = new Apunte(id, t, m, es, mo, dueno, x);
            }
            p.agregar(r);
            titulo.setText(""); materia.setText(""); extra.setText("");
            JOptionPane.showMessageDialog(this, "Recurso publicado.");
            refrescar();
        });
        f.add(new JLabel()); f.add(pub);
        JPanel pan = new JPanel(new BorderLayout());
        pan.add(f, BorderLayout.NORTH);
        return pan;
    }

    private JPanel panelPrestamos() {
        JButton dev = new JButton("Devolver seleccionado");
        dev.addActionListener(e -> {
            int i = tPres.getSelectedRow();
            if (i < 0 || misPres.get(i).isCerrado()) { JOptionPane.showMessageDialog(this, "Selecciona un préstamo activo."); return; }
            p.devolver(misPres.get(i));
            refrescar();
        });
        JPanel pan = new JPanel(new BorderLayout());
        pan.add(new JScrollPane(tPres), BorderLayout.CENTER);
        pan.add(dev, BorderLayout.SOUTH);
        return pan;
    }

    private void refrescar() {
        mCat.setRowCount(0);
        vistos = p.buscar(txtBuscar.getText().trim(), txtMateria.getText().trim(), chkDisp.isSelected());
        for (Recurso r : vistos)
            mCat.addRow(new Object[]{r.getId(), r.getTipo(), r.getTitulo(), r.getMateria(), r.getEstado(),
                    r.getModalidad(), r.getPropietario(), r.getDetalle(), r.isDisponible() ? "Sí" : "No"});
        mPres.setRowCount(0);
        misPres = p.misPrestamos();
        for (Prestamo x : misPres) {
            Recurso r = p.recursoPorId(x.getRecursoId());
            mPres.addRow(new Object[]{r == null ? "?" : r.getTitulo(), x.getInicio(), x.getLimite(), x.getTipo(),
                    x.isCerrado() ? "Cerrado" : "Activo"});
        }
    }
}
