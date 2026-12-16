package ui;

import dao.ServisDAO;
import model.kullanici.Kullanici;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final ServisDAO dao = new ServisDAO();

    public LoginFrame() {
        setTitle("Araç Servis ve Bakım Yönetim Sistemi - Giriş");
        setIconImage(new ImageIcon(getClass().getResource("/img.png")).getImage());
        setSize(420, 320);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Giriş Yap", createLoginPanel());
        tabs.addTab("Müşteri Kayıt", createRegisterPanel());
        add(tabs);

    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JTextField txtEmail = new JTextField("musteri@mail.com");
        JPasswordField txtSifre = new JPasswordField("1234");
        JButton btnGiris = new JButton("Sisteme Giriş Yap");

        panel.add(new JLabel("E-posta:"));
        panel.add(txtEmail);
        panel.add(new JLabel("Şifre:"));
        panel.add(txtSifre);
        panel.add(new JLabel("Rol Test:"));
        panel.add(new JLabel("admin / personel / musteri @mail.com"));
        panel.add(new JLabel(""));
        panel.add(btnGiris);

        btnGiris.addActionListener(e -> {
            Kullanici k = dao.girisYap(txtEmail.getText().trim(), new String(txtSifre.getPassword()));
            if (k == null) {
                JOptionPane.showMessageDialog(this, "Hatalı e-posta veya şifre!", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Hoş geldiniz, " + k.getTamAd() + "\n" + k.getYetkiBilgisi());
            dispose();
            switch (k.getRol()) {
                case "MUSTERI" -> new MusteriFrame(k).setVisible(true);
                case "PERSONEL" -> new PersonelFrame(k).setVisible(true);
                case "YONETICI" -> new YoneticiFrame(k).setVisible(true);
            }
        });
        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JTextField txtAd = new JTextField();
        JTextField txtSoyad = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtTel = new JTextField();
        JPasswordField txtSifre = new JPasswordField();
        JButton btnKayit = new JButton("Kayıt Ol");

        panel.add(new JLabel("Ad:"));
        panel.add(txtAd);
        panel.add(new JLabel("Soyad:"));
        panel.add(txtSoyad);
        panel.add(new JLabel("E-posta:"));
        panel.add(txtEmail);
        panel.add(new JLabel("Telefon:"));
        panel.add(txtTel);
        panel.add(new JLabel("Şifre:"));
        panel.add(txtSifre);
        panel.add(new JLabel(""));
        panel.add(btnKayit);

        btnKayit.addActionListener(e -> {
            if (txtAd.getText().isEmpty() || txtEmail.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lütfen zorunlu alanları doldurun!");
                return;
            }
            boolean ok = dao.kullaniciKaydet(txtAd.getText(), txtSoyad.getText(), txtEmail.getText(),
                    txtTel.getText(), new String(txtSifre.getPassword()), "MUSTERI");
            if (ok) {
                JOptionPane.showMessageDialog(this, "Kayıt başarılı! Şimdi giriş yapabilirsiniz.");
            } else {
                JOptionPane.showMessageDialog(this, "Kayıt başarısız (E-posta kullanılıyor olabilir).", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });
        return panel;
    }
}
