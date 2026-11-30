import javax.swing.*;
import java.awt.*;

public class VentanaLogin extends JFrame {
    public VentanaLogin(Plataforma p) {
        super("Red Comunitaria de Material Educativo - Acceso");
        JTextField correo = new JTextField(18), nombre = new JTextField();
        JPasswordField pass = new JPasswordField();
        JPanel f = new JPanel(new GridLayout(0, 2, 6, 8));
        f.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        f.add(new JLabel("Correo:")); f.add(correo);
        f.add(new JLabel("Contraseña:")); f.add(pass);
        f.add(new JLabel("Nombre (solo al registrarse):")); f.add(nombre);
        JButton in = new JButton("Iniciar sesión"), reg = new JButton("Registrarse");
        in.addActionListener(e -> {
            Usuario u = p.login(correo.getText().trim(), new String(pass.getPassword()));
            if (u == null) JOptionPane.showMessageDialog(this, "Correo o contraseña incorrectos.");
            else { new VentanaPrincipal(p).setVisible(true); dispose(); }
        });
        reg.addActionListener(e -> JOptionPane.showMessageDialog(this,
                p.registrar(correo.getText().trim(), nombre.getText().trim(), new String(pass.getPassword()))));
        f.add(in); f.add(reg);
        add(f);
        getRootPane().setDefaultButton(in);
        pack(); setLocationRelativeTo(null); setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}
