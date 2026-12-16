package ui;

import dao.ServisDAO;
import model.kullanici.Kullanici;
import model.servis.Arac;
import model.servis.IsEmri;
import model.servis.Randevu;
import pattern.observer.DurumObserver;
import pattern.observer.IsEmriBildirimYoneticisi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MusteriFrame extends JFrame implements DurumObserver {
    private final Kullanici musteri;
    private final ServisDAO dao = new ServisDAO();
    private DefaultTableModel aracModel, randevuModel, isEmriModel;
    private JComboBox<Arac> cmbArac;

    public MusteriFrame(Kullanici musteri) {
        this.musteri = musteri;
        IsEmriBildirimYoneticisi.aboneEkle(this); // Подписываемся на уведомления (Observer)

        setTitle("Müşteri Paneli - " + musteri.getTamAd());
        setIconImage(new ImageIcon(getClass().getResource("/img.png")).getImage());
        setSize(850, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        top.add(new JLabel("Hoş geldiniz: " + musteri.getTamAd() + " (" + musteri.getEmail() + ")"), BorderLayout.WEST);
        JButton btnCikis = new JButton("Çıkış Yap");
        btnCikis.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        top.add(btnCikis, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Araçlarım", createAracPanel());
        tabs.addTab("Servis Randevusu Al", createRandevuPanel());
        tabs.addTab("İş Emirleri & Bakım Geçmişi", createIsEmriPanel());
        tabs.addTab("Profil Bilgilerim", createProfilPanel());
        add(tabs, BorderLayout.CENTER);

        verileriYenile();
    }

    private JPanel createAracPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        aracModel = new DefaultTableModel(new String[]{"ID", "Plaka", "Marka", "Model", "Yıl", "Kilometre"}, 0);
        p.add(new JScrollPane(new JTable(aracModel)), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout());
        JTextField tPlaka = new JTextField(8), tMarka = new JTextField(8), tModel = new JTextField(8), tYil = new JTextField(5), tKm = new JTextField(7);
        JButton btnEkle = new JButton("Araç Ekle");
        form.add(new JLabel("Plaka:")); form.add(tPlaka);
        form.add(new JLabel("Marka:")); form.add(tMarka);
        form.add(new JLabel("Model:")); form.add(tModel);
        form.add(new JLabel("Yıl:")); form.add(tYil);
        form.add(new JLabel("KM:")); form.add(tKm);
        form.add(btnEkle);

        btnEkle.addActionListener(e -> {
            try {
                boolean ok = dao.aracEkle(musteri.getId(), tPlaka.getText(), tMarka.getText(), tModel.getText(),
                        Integer.parseInt(tYil.getText()), Integer.parseInt(tKm.getText()));
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Araç başarıyla eklendi!");
                    tPlaka.setText(""); tMarka.setText(""); tModel.setText("");
                    verileriYenile();
                } else {
                    JOptionPane.showMessageDialog(this, "Araç eklenemedi (Plaka kayıtlı olabilir)!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Yıl ve KM sayı olmalıdır!");
            }
        });
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createRandevuPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        JPanel topForm = new JPanel(new FlowLayout());
        cmbArac = new JComboBox<>();
        JComboBox<String> cmbServis = new JComboBox<>();
        List<String[]> servisler = dao.servisTurleriniGetir();
        for (String[] s : servisler) cmbServis.addItem(s[0] + " - " + s[1] + " (" + s[2] + " TL)");

        JTextField tTarih = new JTextField("2026-12-20 10:00", 12);
        JTextField tAciklama = new JTextField(15);
        JButton btnOlustur = new JButton("Randevu Oluştur");

        topForm.add(new JLabel("Araç:")); topForm.add(cmbArac);
        topForm.add(new JLabel("Servis:")); topForm.add(cmbServis);
        topForm.add(new JLabel("Tarih:")); topForm.add(tTarih);
        topForm.add(new JLabel("Not:")); topForm.add(tAciklama);
        topForm.add(btnOlustur);
        p.add(topForm, BorderLayout.NORTH);

        randevuModel = new DefaultTableModel(new String[]{"ID", "Plaka", "Servis Türü", "Tarih", "Açıklama", "Durum"}, 0);
        JTable table = new JTable(randevuModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnIptal = new JButton("Seçili Randevuyu İptal Et");
        p.add(btnIptal, BorderLayout.SOUTH);

        btnOlustur.addActionListener(e -> {
            Arac seciliArac = (Arac) cmbArac.getSelectedItem();
            if (seciliArac == null || cmbServis.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Önce araç eklemelisiniz!");
                return;
            }
            int servisId = Integer.parseInt(cmbServis.getSelectedItem().toString().split(" - ")[0]);
            String sonuc = dao.randevuOlustur(musteri.getId(), seciliArac.getId(), servisId, tTarih.getText(), tAciklama.getText());
            if ("OK".equals(sonuc)) {
                JOptionPane.showMessageDialog(this, "Randevu oluşturuldu!");
                verileriYenile();
            } else {
                JOptionPane.showMessageDialog(this, sonuc, "Uyarı", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnIptal.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            int id = (int) randevuModel.getValueAt(row, 0);
            String durum = (String) randevuModel.getValueAt(row, 5);
            if (!"BEKLIYOR".equals(durum)) {
                JOptionPane.showMessageDialog(this, "Sadece BEKLIYOR durumundaki randevular iptal edilebilir!");
                return;
            }
            dao.randevuDurumGuncelle(id, "IPTAL");
            verileriYenile();
        });
        return p;
    }

    private JPanel createIsEmriPanel() {
        JPanel p = new JPanel(new BorderLayout());
        isEmriModel = new DefaultTableModel(new String[]{"İş Emri No", "Plaka", "Yapılan İşlemler", "Personel", "Tutar (TL)", "Durum"}, 0);
        p.add(new JScrollPane(new JTable(isEmriModel)), BorderLayout.CENTER);
        JButton btnYenile = new JButton("Listeyi Yenile");
        btnYenile.addActionListener(e -> verileriYenile());
        p.add(btnYenile, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createProfilPanel() {
        JPanel p = new JPanel(new GridLayout(5, 2, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(40, 150, 150, 150));
        JTextField tAd = new JTextField(musteri.getAd());
        JTextField tSoyad = new JTextField(musteri.getSoyad());
        JTextField tEmail = new JTextField(musteri.getEmail());
        JTextField tTel = new JTextField(musteri.getTelefon());
        JButton btnGuncelle = new JButton("Bilgileri Güncelle");

        p.add(new JLabel("Ad:")); p.add(tAd);
        p.add(new JLabel("Soyad:")); p.add(tSoyad);
        p.add(new JLabel("E-posta:")); p.add(tEmail);
        p.add(new JLabel("Telefon:")); p.add(tTel);
        p.add(new JLabel("")); p.add(btnGuncelle);

        btnGuncelle.addActionListener(e -> {
            if (dao.profilGuncelle(musteri.getId(), tAd.getText(), tSoyad.getText(), tEmail.getText(), tTel.getText())) {
                JOptionPane.showMessageDialog(this, "Profil güncellendi!");
            }
        });
        return p;
    }

    private void verileriYenile() {
        aracModel.setRowCount(0);
        cmbArac.removeAllItems();
        for (Arac a : dao.musteriAraclariniGetir(musteri.getId())) {
            aracModel.addRow(new Object[]{a.getId(), a.getPlaka(), a.getMarka(), a.getModel(), a.getYil(), a.getKilometre()});
            cmbArac.addItem(a);
        }
        randevuModel.setRowCount(0);
        for (Randevu r : dao.randevulariGetir(musteri.getId())) {
            randevuModel.addRow(new Object[]{r.getId(), r.getPlaka(), r.getServisAdi(), r.getTarih(), r.getAciklama(), r.getDurum()});
        }
        isEmriModel.setRowCount(0);
        for (IsEmri ie : dao.isEmirleriniGetir(musteri.getId())) {
            isEmriModel.addRow(new Object[]{ie.getId(), ie.getPlaka(), ie.getAciklama(), ie.getPersonelAdSoyad(), ie.getToplamUcret(), ie.getDurum()});
        }
    }

    @Override
    public void guncelle(int isEmriId, String plaka, String yeniDurum) {
        verileriYenile();
    }
}
