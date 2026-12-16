package ui;

import dao.ServisDAO;
import model.kullanici.Kullanici;
import model.servis.Arac;
import model.servis.IsEmri;
import model.servis.Randevu;
import pattern.builder.IsEmriBuilder;
import pattern.observer.DurumObserver;
import pattern.observer.IsEmriBildirimYoneticisi;
import pattern.state.IsEmriDurumYonetimi;
import pattern.strategy.UcretHesaplamaStrategy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PersonelFrame extends JFrame implements DurumObserver {
    private final Kullanici personel;
    private final ServisDAO dao = new ServisDAO();
    private DefaultTableModel randevuModel, isEmriModel, musteriAracModel;
    private JTextArea txtBildirimLog;

    public PersonelFrame(Kullanici personel) {
        this.personel = personel;
        IsEmriBildirimYoneticisi.aboneEkle(this);

        setTitle("Servis Personeli Paneli - " + personel.getTamAd());
        setIconImage(new ImageIcon(getClass().getResource("/img.png")).getImage());
        setSize(950, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        top.add(new JLabel("Personel: " + personel.getTamAd()), BorderLayout.WEST);
        JButton btnCikis = new JButton("Çıkış Yap");
        btnCikis.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        top.add(btnCikis, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Randevu Yönetimi", createRandevuPanel());
        tabs.addTab("İş Emirleri (State & Strategy)", createIsEmriPanel());
        tabs.addTab("Müşteri & Araç Arama", createAramaPanel());
        add(tabs, BorderLayout.CENTER);

        txtBildirimLog = new JTextArea(4, 50);
        txtBildirimLog.setEditable(false);
        add(new JScrollPane(txtBildirimLog), BorderLayout.SOUTH);

        verileriYenile();
    }

    private JPanel createRandevuPanel() {
        JPanel p = new JPanel(new BorderLayout());
        randevuModel = new DefaultTableModel(new String[]{"ID", "Müşteri", "Plaka", "Servis", "Tarih", "Açıklama", "Durum"}, 0);
        JTable table = new JTable(randevuModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btns = new JPanel();
        JButton btnOnayla = new JButton("Onayla & İş Emri Aç");
        JButton btnIptal = new JButton("Randevuyu İptal Et");
        btns.add(btnOnayla); btns.add(btnIptal);
        p.add(btns, BorderLayout.SOUTH);

        btnOnayla.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            int randevuId = (int) randevuModel.getValueAt(row, 0);
            String servis = (String) randevuModel.getValueAt(row, 3);
            String aciklama = (String) randevuModel.getValueAt(row, 5);

            dao.randevuDurumGuncelle(randevuId, "ONAYLANDI");
            // Используем паттерн Builder для создания заказ-наряда
            IsEmri yeniIsEmri = new IsEmriBuilder()
                    .setRandevuId(randevuId)
                    .setPersonelId(personel.getId())
                    .setYapilacakIslemler(servis + " - " + aciklama)
                    .setToplamUcret(1500.0)
                    .setDurum("Bekliyor")
                    .build();
            dao.isEmriOlustur(yeniIsEmri);
            JOptionPane.showMessageDialog(this, "Randevu onaylandı ve İş Emri oluşturuldu!");
            verileriYenile();
        });

        btnIptal.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            dao.randevuDurumGuncelle((int) randevuModel.getValueAt(row, 0), "IPTAL");
            verileriYenile();
        });
        return p;
    }

    private JPanel createIsEmriPanel() {
        JPanel p = new JPanel(new BorderLayout());
        isEmriModel = new DefaultTableModel(new String[]{"ID", "Plaka", "Yapılacak İşlemler", "Personel", "Tutar (TL)", "Durum (State)"}, 0);
        JTable table = new JTable(isEmriModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout());
        JButton btnIlerlet = new JButton("Sonraki Aşamaya Geçir (State)");
        JButton btnIptal = new JButton("İş Emrini İptal Et (State)");

        JTextField txtTabanUcret = new JTextField("1500", 6);
        JComboBox<String> cmbStrateji = new JComboBox<>(new String[]{"Standart Tarife", "Sadık Müşteri (%15 İndirim)", "Garanti (Ücretsiz)"});
        JButton btnUcretHesapla = new JButton("Ücreti Hesapla & Kaydet (Strategy)");

        controls.add(btnIlerlet);
        controls.add(btnIptal);
        controls.add(new JLabel(" | Taban Ücret:"));
        controls.add(txtTabanUcret);
        controls.add(cmbStrateji);
        controls.add(btnUcretHesapla);
        p.add(controls, BorderLayout.SOUTH);

        btnIlerlet.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            int id = (int) isEmriModel.getValueAt(row, 0);
            String plaka = (String) isEmriModel.getValueAt(row, 1);
            double ucret = (double) isEmriModel.getValueAt(row, 4);
            String mevcutDurum = (String) isEmriModel.getValueAt(row, 5);

            try {
                IsEmriDurumYonetimi stateManager = new IsEmriDurumYonetimi(mevcutDurum);
                stateManager.ilerlet(); // Вызовет ошибку, если статус уже конечный!
                dao.isEmriGuncelle(id, plaka, stateManager.getMevcutDurumAdi(), ucret);
                verileriYenile();
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "State Kuralı Uyarısı", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnIptal.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            int id = (int) isEmriModel.getValueAt(row, 0);
            String plaka = (String) isEmriModel.getValueAt(row, 1);
            double ucret = (double) isEmriModel.getValueAt(row, 4);
            String mevcutDurum = (String) isEmriModel.getValueAt(row, 5);

            try {
                IsEmriDurumYonetimi stateManager = new IsEmriDurumYonetimi(mevcutDurum);
                stateManager.iptalEt();
                dao.isEmriGuncelle(id, plaka, stateManager.getMevcutDurumAdi(), ucret);
                verileriYenile();
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "State Kuralı Uyarısı", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnUcretHesapla.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            int id = (int) isEmriModel.getValueAt(row, 0);
            String plaka = (String) isEmriModel.getValueAt(row, 1);
            String durum = (String) isEmriModel.getValueAt(row, 5);

            double taban = Double.parseDouble(txtTabanUcret.getText());
            UcretHesaplamaStrategy strategy = switch (cmbStrateji.getSelectedIndex()) {
                case 1 -> new UcretHesaplamaStrategy.IndirimliUcret();
                case 2 -> new UcretHesaplamaStrategy.GarantiUcret();
                default -> new UcretHesaplamaStrategy.StandartUcret();
            };
            double sonUcret = strategy.hesapla(taban);
            dao.isEmriGuncelle(id, plaka, durum, sonUcret);
            JOptionPane.showMessageDialog(this, strategy.getStratejiAdi() + " uygulandı. Yeni Tutar: " + sonUcret + " TL");
            verileriYenile();
        });

        return p;
    }

    private JPanel createAramaPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel();
        JTextField txtAra = new JTextField(15);
        JButton btnAra = new JButton("Plaka / Müşteri Ara");
        top.add(new JLabel("Arama:")); top.add(txtAra); top.add(btnAra);
        p.add(top, BorderLayout.NORTH);

        musteriAracModel = new DefaultTableModel(new String[]{"Tür", "Bilgi 1", "Bilgi 2", "Bilgi 3"}, 0);
        p.add(new JScrollPane(new JTable(musteriAracModel)), BorderLayout.CENTER);

        btnAra.addActionListener(e -> {
            musteriAracModel.setRowCount(0);
            String q = txtAra.getText();
            for (Kullanici k : dao.kullanicilariGetirByRol("MUSTERI", q)) {
                musteriAracModel.addRow(new Object[]{"Müşteri", k.getTamAd(), k.getTelefon(), k.getEmail()});
            }
            for (Arac a : dao.tumAraclariAra(q)) {
                musteriAracModel.addRow(new Object[]{"Araç", a.getPlaka(), a.getMarka() + " " + a.getModel(), a.getYil() + " / " + a.getKilometre() + " km"});
            }
        });
        return p;
    }

    private void verileriYenile() {
        randevuModel.setRowCount(0);
        for (Randevu r : dao.randevulariGetir(null)) {
            randevuModel.addRow(new Object[]{r.getId(), r.getMusteriAdSoyad(), r.getPlaka(), r.getServisAdi(), r.getTarih(), r.getAciklama(), r.getDurum()});
        }
        isEmriModel.setRowCount(0);
        for (IsEmri ie : dao.isEmirleriniGetir(null)) {
            isEmriModel.addRow(new Object[]{ie.getId(), ie.getPlaka(), ie.getAciklama(), ie.getPersonelAdSoyad(), ie.getToplamUcret(), ie.getDurum()});
        }
    }

    @Override
    public void guncelle(int isEmriId, String plaka, String yeniDurum) {
        txtBildirimLog.append("[OBSERVER] İş Emri #" + isEmriId + " (" + plaka + ") -> Yeni Durum: " + yeniDurum + "\n");
    }
}
