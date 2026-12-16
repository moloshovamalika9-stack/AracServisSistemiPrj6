package ui;

import dao.ServisDAO;
import model.kullanici.Kullanici;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class YoneticiFrame extends JFrame {
    private final ServisDAO dao = new ServisDAO();
    private DefaultTableModel personelModel, servisModel;

    public YoneticiFrame(Kullanici yonetici) {
        setTitle("Yönetici Paneli - " + yonetici.getTamAd());
        setIconImage(new ImageIcon(getClass().getResource("/img.png")).getImage());
        setSize(800, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        top.add(new JLabel("Yönetici: " + yonetici.getTamAd()), BorderLayout.WEST);
        JButton btnCikis = new JButton("Çıkış Yap");
        btnCikis.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        top.add(btnCikis, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Personel Yönetimi", createPersonelPanel());
        tabs.addTab("Servis Türleri", createServisPanel());
        tabs.addTab("Genel Özet", createOzetPanel());
        add(tabs, BorderLayout.CENTER);

        verileriYenile();
    }

    private JPanel createPersonelPanel() {
        JPanel p = new JPanel(new BorderLayout());
        personelModel = new DefaultTableModel(new String[]{"ID", "Ad", "Soyad", "E-posta", "Telefon"}, 0);
        p.add(new JScrollPane(new JTable(personelModel)), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout());
        JTextField tAd = new JTextField(7), tSoyad = new JTextField(7), tEmail = new JTextField(10), tTel = new JTextField(8), tSifre = new JTextField(6);
        JButton btnEkle = new JButton("Personel Ekle");
        form.add(new JLabel("Ad:")); form.add(tAd);
        form.add(new JLabel("Soyad:")); form.add(tSoyad);
        form.add(new JLabel("E-posta:")); form.add(tEmail);
        form.add(new JLabel("Tel:")); form.add(tTel);
        form.add(new JLabel("Şifre:")); form.add(tSifre);
        form.add(btnEkle);

        btnEkle.addActionListener(e -> {
            if (dao.kullaniciKaydet(tAd.getText(), tSoyad.getText(), tEmail.getText(), tTel.getText(), tSifre.getText(), "PERSONEL")) {
                JOptionPane.showMessageDialog(this, "Personel kaydedildi!");
                verileriYenile();
            }
        });
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createServisPanel() {
        JPanel p = new JPanel(new BorderLayout());
        servisModel = new DefaultTableModel(new String[]{"ID", "Servis Türü Adı", "Tahmini Ücret (TL)"}, 0);
        p.add(new JScrollPane(new JTable(servisModel)), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout());
        JTextField tAd = new JTextField(15), tUcret = new JTextField(8);
        JButton btnEkle = new JButton("Servis Türü Ekle");
        form.add(new JLabel("Servis Adı:")); form.add(tAd);
        form.add(new JLabel("Ücret (TL):")); form.add(tUcret);
        form.add(btnEkle);

        btnEkle.addActionListener(e -> {
            try {
                if (dao.servisTuruEkle(tAd.getText(), Double.parseDouble(tUcret.getText()))) {
                    JOptionPane.showMessageDialog(this, "Servis türü eklendi!");
                    verileriYenile();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Geçerli bir ücret girin!");
            }
        });
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createOzetPanel() {
        JPanel p = new JPanel(new GridLayout(3, 1, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        int randevuSayisi = dao.randevulariGetir(null).size();
        int isEmriSayisi = dao.isEmirleriniGetir(null).size();
        long tamamlanan = dao.isEmirleriniGetir(null).stream().filter(i -> "Tamamlandı".equals(i.getDurum()) || "Teslim Edildi".equals(i.getDurum())).count();

        p.add(new JLabel("Toplam Randevu Sayısı: " + randevuSayisi, SwingConstants.CENTER));
        p.add(new JLabel("Toplam İş Emri Sayısı: " + isEmriSayisi, SwingConstants.CENTER));
        p.add(new JLabel("Tamamlanan / Teslim Edilen İş Emirleri: " + tamamlanan, SwingConstants.CENTER));
        return p;
    }

    private void verileriYenile() {
        personelModel.setRowCount(0);
        for (Kullanici k : dao.kullanicilariGetirByRol("PERSONEL", "")) {
            personelModel.addRow(new Object[]{k.getId(), k.getAd(), k.getSoyad(), k.getEmail(), k.getTelefon()});
        }
        servisModel.setRowCount(0);
        for (String[] s : dao.servisTurleriniGetir()) {
            servisModel.addRow(s);
        }
    }
}
