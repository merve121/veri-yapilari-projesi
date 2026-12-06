
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CampusHubArayuz extends JFrame {

    private UyeYonetimi uyeYonetimi;
    private CalismaAlaniYonetimi alanYonetimi;
    private GorevYonetimService gorevYonetimi;
    private GorevAtamaServisi atamaServisi;
    private GorevRepository gorevRepository;

    private DefaultTableModel uyeModel;
    private DefaultTableModel alanModel;
    private DefaultTableModel gorevModel;

    public CampusHubArayuz(
            UyeYonetimi uyeYonetimi,
            CalismaAlaniYonetimi alanYonetimi,
            GorevYonetimService gorevYonetimi,
            GorevAtamaServisi atamaServisi,
            GorevRepository gorevRepository) {

        this.uyeYonetimi = uyeYonetimi;
        this.alanYonetimi = alanYonetimi;
        this.gorevYonetimi = gorevYonetimi;
        this.atamaServisi = atamaServisi;
        this.gorevRepository = gorevRepository;

        setTitle("CampusHub - Yonetim Sistemi");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane sekmeler = new JTabbedPane();

        sekmeler.addTab("Uye Yonetimi", uyePaneli());
        sekmeler.addTab("Gorev Yonetimi", gorevPaneli());
        sekmeler.addTab("Calisma Alanlari", alanPaneli());

        add(sekmeler);

        verileriYenile();
    }

    // ANA YENİLEME
    private void verileriYenile() {
        uyeTablosunuYenile();
        alanTablosunuYenile();
        gorevTablosunuYenile();
    }

    // ÜYE YÖNETİMİ
    private JPanel uyePaneli() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextField id = new JTextField();
        JTextField ad = new JTextField();
        JTextField bolum = new JTextField();
        JTextField alan = new JTextField();

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));

        form.add(new JLabel("Uye No"));
        form.add(new JLabel("Ad Soyad"));
        form.add(new JLabel("Bolum"));
        form.add(new JLabel("Calisma Alani"));

        form.add(id);
        form.add(ad);
        form.add(bolum);
        form.add(alan);

        uyeModel = new DefaultTableModel(
                new String[]{"Uye No", "Ad Soyad",
                    "Bolum", "Calisma Alani",
                    "Aktif Gorev", "Uygunluk"}, 0);

        JTable tablo = new JTable(uyeModel);

        JButton ekle = new JButton("Uye Ekle");
        JButton sil = new JButton("Uye Sil");
        JButton yenile = new JButton("Listeyi Yenile");

        JPanel butonlar = new JPanel();

        butonlar.add(ekle);
        butonlar.add(sil);
        butonlar.add(yenile);

        ekle.addActionListener(e -> {
            try {
                Uye yeniUye = new Uye(
                        Integer.parseInt(id.getText()),
                        ad.getText(),
                        bolum.getText(),
                        alan.getText());

                if (uyeYonetimi.uyeEkle(yeniUye)) {
                    mesaj("Uye basariyla eklendi.");
                    verileriYenile();
                } else {
                    mesaj("Uye eklenemedi. Bilgileri ve calisma alanini kontrol edin.");
                }

            } catch (NumberFormatException ex) {
                mesaj("Uye numarasi sayi olmalidir.");
            } catch (IllegalArgumentException ex) {
                mesaj(ex.getMessage());
            }
        });

        sil.addActionListener(e -> {
            try {
                int uyeNo = Integer.parseInt(id.getText());

                if (uyeYonetimi.uyeSil(uyeNo)) {
                    mesaj("Uye silindi.");
                    verileriYenile();
                } else {
                    mesaj("Uye silinemedi. Uye bulunamamis veya aktif gorevi olabilir.");
                }

            } catch (NumberFormatException ex) {
                mesaj("Silmek icin uye numarasi girin.");
            }
        });

        yenile.addActionListener(e -> uyeTablosunuYenile());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablo), BorderLayout.CENTER);
        panel.add(butonlar, BorderLayout.SOUTH);

        return panel;
    }

    // GÖREV YÖNETİMİ
    private JPanel gorevPaneli() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextField id = new JTextField();
        JTextField ad = new JTextField();
        JTextField aciklama = new JTextField();
        JTextField gun = new JTextField();
        JTextField ay = new JTextField();
        JTextField yil = new JTextField();
        JTextField uyeNo = new JTextField();

        JPanel form = new JPanel(new GridLayout(2, 7, 5, 5));

        form.add(new JLabel("Gorev ID"));
        form.add(new JLabel("Gorev Adi"));
        form.add(new JLabel("Aciklama"));
        form.add(new JLabel("Gun"));
        form.add(new JLabel("Ay"));
        form.add(new JLabel("Yil"));
        form.add(new JLabel("Uye No"));

        form.add(id);
        form.add(ad);
        form.add(aciklama);
        form.add(gun);
        form.add(ay);
        form.add(yil);
        form.add(uyeNo);

        gorevModel = new DefaultTableModel(
                new String[]{"Gorev ID", "Gorev Adi",
                    "Aciklama", "Teslim Tarihi",
                    "Durum", "Sorumlu Uye"}, 0);

        JTable tablo = new JTable(gorevModel);

        JButton ekle = new JButton("Gorev Ekle");
        JButton sil = new JButton("Gorev Sil");
        JButton ata = new JButton("Uygun Uye Oner ve Ata");
        JButton manuelAta = new JButton("Girilen Uye No ile Ata");
        JButton tamamla = new JButton("Gorevi Tamamla");
        JButton yenile = new JButton("Listeyi Yenile");

        JPanel butonlar = new JPanel(new FlowLayout());

        butonlar.add(ekle);
        butonlar.add(sil);
        butonlar.add(ata);
        butonlar.add(manuelAta);
        butonlar.add(tamamla);
        butonlar.add(yenile);

        ekle.addActionListener(e -> {
            try {
                Gorev yeniGorev = new Gorev(
                        Integer.parseInt(id.getText()),
                        ad.getText(),
                        aciklama.getText(),
                        Integer.parseInt(gun.getText()),
                        Integer.parseInt(ay.getText()),
                        Integer.parseInt(yil.getText()));

                if (gorevYonetimi.gorevEkle(yeniGorev)) {
                    mesaj("Gorev eklendi.");
                    verileriYenile();
                } else {
                    mesaj("Gorev eklenemedi. ID daha once kullanilmis olabilir.");
                }

            } catch (NumberFormatException ex) {
                mesaj("ID ve tarih alanlari sayi olmalidir.");
            } catch (IllegalArgumentException ex) {
                mesaj(ex.getMessage());
            }
        });

        sil.addActionListener(e -> {
            try {
                int gorevId = Integer.parseInt(id.getText());

                if (gorevYonetimi.gorevSil(gorevId)) {
                    mesaj("Gorev silindi.");
                    verileriYenile();
                } else {
                    mesaj("Gorev silinemedi veya gorev bulunamadi.");
                }

            } catch (NumberFormatException ex) {
                mesaj("Gorev ID girin.");
            }
        });

        ata.addActionListener(e -> {
            try {
                int gorevId = Integer.parseInt(id.getText());

                Uye onerilen = atamaServisi.uygunUyeOner(gorevId);

                if (onerilen == null) {
                    mesaj("Bu gorev icin uygun uye bulunamadi.");
                    return;
                }

                int cevap = JOptionPane.showConfirmDialog(
                        this,
                        onerilen.getAdSoyad()
                                + " isimli uye goreve atansin mi?",
                        "Gorev Atama Onayi",
                        JOptionPane.YES_NO_OPTION);

                if (cevap == JOptionPane.YES_OPTION) {

                    boolean sonuc = atamaServisi.gorevAta(
                            gorevId,
                            onerilen.getUyeNo(),
                            true);

                    if (sonuc) {
                        mesaj("Gorev atandi.");
                        verileriYenile();
                    } else {
                        mesaj("Gorev atanamadi.");
                    }
                }

            } catch (NumberFormatException ex) {
                mesaj("Gorev ID girin.");
            }
        });

        manuelAta.addActionListener(e -> {
            try {
                int gorevId = Integer.parseInt(id.getText());
                int numara = Integer.parseInt(uyeNo.getText());

                if (atamaServisi.gorevAta(gorevId, numara, true)) {
                    mesaj("Gorev secilen uyeye atandi.");
                    verileriYenile();
                } else {
                    mesaj("Atama yapilamadi. Uye uygun olmayabilir.");
                }

            } catch (NumberFormatException ex) {
                mesaj("Gorev ID ve uye numarasi girin.");
            }
        });

        tamamla.addActionListener(e -> {
            try {
                int gorevId = Integer.parseInt(id.getText());

                if (gorevYonetimi.durumGuncelle(gorevId, 2)) {
                    mesaj("Gorev tamamlandi.");
                    verileriYenile();
                } else {
                    mesaj("Gorev durumu degistirilemedi.");
                }

            } catch (NumberFormatException ex) {
                mesaj("Gorev ID girin.");
            }
        });

        yenile.addActionListener(e -> gorevTablosunuYenile());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablo), BorderLayout.CENTER);
        panel.add(butonlar, BorderLayout.SOUTH);

        return panel;
    }

    // ÇALIŞMA ALANLARI
    private JPanel alanPaneli() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextField id = new JTextField();
        JTextField ad = new JTextField();

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));

        form.add(new JLabel("Alan ID"));
        form.add(new JLabel("Alan Adi"));
        form.add(id);
        form.add(ad);

        alanModel = new DefaultTableModel(
                new String[]{"Alan ID", "Alan Adi", "Uye Sayisi"}, 0);

        JTable tablo = new JTable(alanModel);

        JButton ekle = new JButton("Alan Ekle");
        JButton sil = new JButton("Alan Sil");
        JButton guncelle = new JButton("Alan Adini Guncelle");
        JButton yenile = new JButton("Listeyi Yenile");

        JPanel butonlar = new JPanel();

        butonlar.add(ekle);
        butonlar.add(sil);
        butonlar.add(guncelle);
        butonlar.add(yenile);

        ekle.addActionListener(e -> {
            try {
                int alanId = Integer.parseInt(id.getText());

                if (alanYonetimi.calismaAlaniEkle(
                        alanId, ad.getText())) {

                    mesaj("Calisma alani eklendi.");
                    verileriYenile();

                } else {
                    mesaj("Calisma alani eklenemedi.");
                }

            } catch (NumberFormatException ex) {
                mesaj("Alan ID sayi olmalidir.");
            }
        });

        sil.addActionListener(e -> {
            try {
                int alanId = Integer.parseInt(id.getText());

                if (alanYonetimi.calismaAlaniSil(alanId)) {
                    mesaj("Calisma alani silindi.");
                    verileriYenile();
                } else {
                    mesaj("Alan silinemedi. Uyeleri olabilir.");
                }

            } catch (NumberFormatException ex) {
                mesaj("Alan ID girin.");
            }
        });

        guncelle.addActionListener(e -> {
            try {
                int alanId = Integer.parseInt(id.getText());

                if (alanYonetimi.calismaAlaniGuncelle(
                        alanId, ad.getText())) {

                    mesaj("Calisma alani guncellendi.");
                    verileriYenile();

                } else {
                    mesaj("Alan guncellenemedi.");
                }

            } catch (NumberFormatException ex) {
                mesaj("Alan ID girin.");
            }
        });

        yenile.addActionListener(e -> alanTablosunuYenile());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablo), BorderLayout.CENTER);
        panel.add(butonlar, BorderLayout.SOUTH);

        return panel;
    }

    // ÜYE TABLOSUNU YENİLE
    private void uyeTablosunuYenile() {

        uyeModel.setRowCount(0);

        Uye[] uyeler = uyeYonetimi.uyeleriListele();

        for (int i = 0; i < uyeler.length; i++) {

            Uye uye = uyeler[i];

            uyeModel.addRow(new Object[]{
                    uye.getUyeNo(),
                    uye.getAdSoyad(),
                    uye.getBolum(),
                    uye.getCalismaAlani(),
                    uye.getAktifGorevSayisi(),
                    uye.isUygun() ? "Uygun" : "Uygun Degil"
            });
        }
    }

    // ÇALIŞMA ALANI TABLOSUNU YENİLE
    private void alanTablosunuYenile() {

        alanModel.setRowCount(0);

        CalismaAlani[] alanlar =
                alanYonetimi.calismaAlanlariniGetir();

        for (int i = 0; i < alanlar.length; i++) {

            alanModel.addRow(new Object[]{
                    alanlar[i].getAlanId(),
                    alanlar[i].getAlanAdi(),
                    alanlar[i].getUyeSayisi()
            });
        }
    }

    // GÖREV TABLOSUNU YENİLE
    private void gorevTablosunuYenile() {

        gorevModel.setRowCount(0);

        GorevRepository.GorevNode gecici =
                gorevRepository.getBas();

        while (gecici != null) {

            Gorev gorev = gecici.veri;

            String durum;

            if (gorev.getDurum() == 0) {
                durum = "Bekliyor";
            } else if (gorev.getDurum() == 1) {
                durum = "Devam Ediyor";
            } else {
                durum = "Tamamlandi";
            }

            String sorumlu = "Atanmamis";

            if (gorev.getSorumluUye() != null) {
                sorumlu = gorev.getSorumluUye().getAdSoyad();
            }

            gorevModel.addRow(new Object[]{
                    gorev.getGorevId(),
                    gorev.getGorevAdi(),
                    gorev.getAciklama(),
                    gorev.getGun() + "/"
                            + gorev.getAy() + "/"
                            + gorev.getYil(),
                    durum,
                    sorumlu
            });

            gecici = gecici.sonraki;
        }
    }

    private void mesaj(String metin) {
        JOptionPane.showMessageDialog(this, metin);
    }
}

