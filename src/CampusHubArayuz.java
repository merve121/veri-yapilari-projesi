import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CampusHubArayuz extends JFrame {

    // ==================== RENK PALETİ (KOYU MODERN TEMA) ====================
    private static final Color BG_ANA = new Color(18, 21, 33);          // #121521
    private static final Color BG_SIDEBAR = new Color(24, 28, 46);      // #181C2E
    private static final Color BG_KART = new Color(29, 34, 54);         // #1D2236
    private static final Color BG_INPUT = new Color(39, 45, 70);        // #272D46
    private static final Color BG_TABLO_TEK = new Color(24, 28, 46);    // #181C2E
    private static final Color BG_TABLO_CIFT = new Color(30, 35, 56);   // #1E2338
    private static final Color BG_SECILI = new Color(49, 58, 94);       // #313A5E

    private static final Color KENAR_MOR = new Color(99, 102, 241);     // #6366F1
    private static final Color KENAR_SADE = new Color(55, 63, 94);      // #373F5E
    private static final Color ACCENT_CYAN = new Color(0, 210, 255);    // #00D2FF
    private static final Color ACCENT_AMBER = new Color(245, 166, 35);  // #F5A623
    private static final Color ACCENT_PINK = new Color(224, 64, 251);   // #E040FB
    private static final Color ACCENT_YESIL = new Color(16, 185, 129);  // #10B981
    private static final Color ACCENT_KIRMIZI = new Color(239, 68, 68); // #EF4444

    private static final Color YAZI_BEYAZ = new Color(241, 245, 249);
    private static final Color YAZI_GRI = new Color(156, 163, 175);

    private static final Color YESIL_1 = new Color(16, 185, 129);
    private static final Color YESIL_2 = new Color(5, 150, 105);
    private static final Color MOR_1 = new Color(99, 102, 241);
    private static final Color MOR_2 = new Color(139, 92, 246);
    private static final Color KIRMIZI_1 = new Color(239, 68, 68);
    private static final Color KIRMIZI_2 = new Color(220, 38, 38);
    private static final Color GRI_1 = new Color(58, 67, 102);
    private static final Color GRI_2 = new Color(45, 53, 84);

    // ==================== SABİT YAZILAR ====================
    private static final String HEPSI = "Tümü";
    private static final String UYGUN_YAZI = "UYGUN";
    private static final String UYGUN_DEGIL_YAZI = "UYGUN DEĞİL";

    // Dizideki sıra, Gorev sınıfındaki durum numarasıyla aynıdır (0, 1, 2)
    private static final String[] DURUMLAR = {"Bekliyor", "Devam Ediyor", "Tamamlandı"};

    // ==================== PROJE SERVİSLERİ ====================
    private UyeYonetimi uyeYonetimi;
    private CalismaAlaniYonetimi alanYonetimi;
    private GorevYonetimService gorevYonetimi;
    private GorevAtamaServisi atamaServisi;
    private VeriDeposu veriDeposu;

    // ==================== KART LAYOUT & ÜST İSTATİSTİKLER ====================
    private CardLayout sayfaLayout;
    private JPanel sayfaKonteyner;
    private SidebarButon[] menuButonlari = new SidebarButon[4];

    private JLabel lblToplamUyeDeger;
    private JLabel lblAktifGorevDeger;
    private JLabel lblUygunOranDeger;
    private JLabel lblSidebarUygunUye;
    private JLabel lblSidebarBitenGorev;

    // ==================== TABLOLAR ====================
    private DefaultTableModel uyeModel, alanModel, gorevModel, atamaGorevModel, atamaUyeModel;
    private JTable tblUyeler, tblAlanlar, tblGorevler, tblAtamaGorev, tblAtamaUye;

    // ==================== FORM BİLEŞENLERİ ====================
    private JTextField txtUyeNo, txtUyeAd, txtUyeBolum, txtUyeAra;
    private JComboBox<String> cmbUyeAlan, cmbUyeUygunluk, cmbAlanFiltre, cmbUygunlukFiltre;

    private JTextField txtAlanId, txtAlanAd;

    private JTextField txtGorevId, txtGorevAd, txtGorevAciklama, txtGun, txtAy, txtYil;
    private JComboBox<String> cmbGorevDurum, cmbDurumFiltre;

    public CampusHubArayuz(
            UyeYonetimi uyeYonetimi,
            CalismaAlaniYonetimi alanYonetimi,
            GorevYonetimService gorevYonetimi,
            GorevAtamaServisi atamaServisi,
            VeriDeposu veriDeposu) {

        this.uyeYonetimi = uyeYonetimi;
        this.alanYonetimi = alanYonetimi;
        this.gorevYonetimi = gorevYonetimi;
        this.atamaServisi = atamaServisi;
        this.veriDeposu = veriDeposu;

        arayuzuHazirla();
        verileriYenile();
    }

    private void arayuzuHazirla() {
        setTitle("CampusHub - Öğrenci Topluluğu Üye ve Görev Yönetim Sistemi");
        setSize(1160, 720);
        setMinimumSize(new Dimension(1020, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_ANA);
        setLayout(new BorderLayout());

        // Sol Menü (Sidebar)
        add(olusturSidebar(), BorderLayout.WEST);

        // Sağ Ana Alan
        JPanel sagAna = new JPanel(new BorderLayout(0, 14));
        sagAna.setBackground(BG_ANA);
        sagAna.setBorder(new EmptyBorder(18, 22, 18, 22));

        sagAna.add(olusturUstBaslikVeKartlar(), BorderLayout.NORTH);

        sayfaLayout = new CardLayout();
        sayfaKonteyner = new JPanel(sayfaLayout);
        sayfaKonteyner.setBackground(BG_ANA);

        sayfaKonteyner.add(olusturUyeSayfasi(), "UYE");
        sayfaKonteyner.add(olusturAlanSayfasi(), "ALAN");
        sayfaKonteyner.add(olusturGorevSayfasi(), "GOREV");
        sayfaKonteyner.add(olusturAtamaSayfasi(), "ATAMA");

        sagAna.add(sayfaKonteyner, BorderLayout.CENTER);
        add(sagAna, BorderLayout.CENTER);
    }

    // ==================== SOL SIDEBAR ====================
    private JPanel olusturSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, KENAR_SADE));

        // Logo Alanı
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 20));
        logoPanel.setBackground(BG_SIDEBAR);

        JPanel logoIkon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT_CYAN, getWidth(), getHeight(), KENAR_MOR);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 20));
                g2.drawString("C", 11, 25);
                g2.dispose();
            }
        };
        logoIkon.setPreferredSize(new Dimension(36, 36));
        logoIkon.setOpaque(false);

        JLabel lblMarka = new JLabel("CampusHub");
        lblMarka.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblMarka.setForeground(YAZI_BEYAZ);

        logoPanel.add(logoIkon);
        logoPanel.add(lblMarka);

        // Menü Butonları
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(BG_SIDEBAR);
        menuPanel.setBorder(new EmptyBorder(10, 14, 10, 14));

        String[] basliklar = {"Üye Yönetimi", "Çalışma Alanları", "Görev Yönetimi", "Görev Atama"};
        String[] kartlar = {"UYE", "ALAN", "GOREV", "ATAMA"};

        for (int i = 0; i < basliklar.length; i++) {
            final int indeks = i;
            final String kartAdi = kartlar[i];
            SidebarButon btn = new SidebarButon(basliklar[i], i == 0);
            btn.addActionListener(e -> {
                for (int j = 0; j < menuButonlari.length; j++) {
                    menuButonlari[j].setAktif(j == indeks);
                }
                sayfaLayout.show(sayfaKonteyner, kartAdi);
            });
            menuButonlari[i] = btn;
            menuPanel.add(btn);
            menuPanel.add(Box.createVerticalStrut(8));
        }

        // Alt Özet Kutusu
        YuvarlakPanel altOzet = new YuvarlakPanel(14, BG_KART, KENAR_SADE);
        altOzet.setLayout(new GridLayout(2, 2, 4, 6));
        altOzet.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel l1 = new JLabel("Uygun Üye:");
        l1.setForeground(YAZI_GRI);
        l1.setFont(new Font("SansSerif", Font.PLAIN, 12));

        lblSidebarUygunUye = new JLabel("0", SwingConstants.RIGHT);
        lblSidebarUygunUye.setForeground(ACCENT_CYAN);
        lblSidebarUygunUye.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel l2 = new JLabel("Biten Görevler:");
        l2.setForeground(YAZI_GRI);
        l2.setFont(new Font("SansSerif", Font.PLAIN, 12));

        lblSidebarBitenGorev = new JLabel("0", SwingConstants.RIGHT);
        lblSidebarBitenGorev.setForeground(ACCENT_YESIL);
        lblSidebarBitenGorev.setFont(new Font("SansSerif", Font.BOLD, 13));

        altOzet.add(l1);
        altOzet.add(lblSidebarUygunUye);
        altOzet.add(l2);
        altOzet.add(lblSidebarBitenGorev);

        JPanel altKapsayici = new JPanel(new BorderLayout());
        altKapsayici.setBackground(BG_SIDEBAR);
        altKapsayici.setBorder(new EmptyBorder(14, 14, 18, 14));
        altKapsayici.add(altOzet, BorderLayout.CENTER);

        sidebar.add(logoPanel, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(altKapsayici, BorderLayout.SOUTH);
        return sidebar;
    }

    // ==================== ÜST BAŞLIK + 3 KPI KARTI ====================
    private JPanel olusturUstBaslikVeKartlar() {
        JPanel ust = new JPanel(new BorderLayout(0, 14));
        ust.setBackground(BG_ANA);

        JLabel baslik = new JLabel("CampusHub - Öğrenci Topluluğu Üye ve Görev Yönetim Sistemi");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 17));
        baslik.setForeground(YAZI_BEYAZ);
        ust.add(baslik, BorderLayout.NORTH);

        JPanel kartlarGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        kartlarGrid.setBackground(BG_ANA);

        lblToplamUyeDeger = new JLabel("0");
        lblAktifGorevDeger = new JLabel("0");
        lblUygunOranDeger = new JLabel("%0");

        kartlarGrid.add(olusturKpiKarti("Toplam Kayıtlı Üye", lblToplamUyeDeger, ACCENT_CYAN));
        kartlarGrid.add(olusturKpiKarti("Aktif Görevler", lblAktifGorevDeger, ACCENT_AMBER));
        kartlarGrid.add(olusturKpiKarti("Görev Alabilecek Üye Oranı", lblUygunOranDeger, ACCENT_PINK));

        ust.add(kartlarGrid, BorderLayout.CENTER);
        return ust;
    }

    private JPanel olusturKpiKarti(String etiket, JLabel degerLabel, Color vurguRengi) {
        KpiKartPanel kart = new KpiKartPanel(vurguRengi);
        kart.setLayout(new BorderLayout(12, 4));
        kart.setBorder(new EmptyBorder(14, 18, 16, 18));

        // Sol Renkli Rozet
        JPanel rozet = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(vurguRengi.getRed(), vurguRengi.getGreen(), vurguRengi.getBlue(), 45));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(vurguRengi);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
                g2.dispose();
            }
        };
        rozet.setPreferredSize(new Dimension(42, 42));
        rozet.setOpaque(false);

        JPanel metinPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        metinPanel.setOpaque(false);

        JLabel lblBaslik = new JLabel(etiket);
        lblBaslik.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblBaslik.setForeground(YAZI_GRI);

        degerLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        degerLabel.setForeground(YAZI_BEYAZ);

        metinPanel.add(lblBaslik);
        metinPanel.add(degerLabel);

        JPanel solHiza = new JPanel(new GridBagLayout());
        solHiza.setOpaque(false);
        solHiza.add(rozet);

        kart.add(solHiza, BorderLayout.WEST);
        kart.add(metinPanel, BorderLayout.CENTER);
        return kart;
    }

    // ==================== 1. ÜYE YÖNETİMİ SAYFASI ====================
    private JPanel olusturUyeSayfasi() {

        txtUyeNo = stilTextField();
        txtUyeAd = stilTextField();
        txtUyeBolum = stilTextField();
        cmbUyeAlan = stilComboBox(new String[]{});
        cmbUyeUygunluk = stilComboBox(new String[]{UYGUN_YAZI, UYGUN_DEGIL_YAZI});

        txtUyeAra = stilTextField();
        cmbAlanFiltre = stilComboBox(new String[]{HEPSI});
        cmbUygunlukFiltre = stilComboBox(new String[]{HEPSI, UYGUN_YAZI, UYGUN_DEGIL_YAZI});

        JPanel form = new JPanel(new GridLayout(1, 5, 12, 0));
        form.setOpaque(false);
        form.add(etiketliAlan("Üye No", txtUyeNo));
        form.add(etiketliAlan("Ad Soyad", txtUyeAd));
        form.add(etiketliAlan("Bölüm", txtUyeBolum));
        form.add(etiketliAlan("Çalışma Alanı", cmbUyeAlan));
        form.add(etiketliAlan("Uygunluk Durumu", cmbUyeUygunluk));

        JPanel butonlar = butonSatiri();
        butonEkle(butonlar, "+ Üye Ekle", YESIL_1, YESIL_2, () -> uyeEkleIslem());
        butonEkle(butonlar, "Üyeyi Güncelle", MOR_1, MOR_2, () -> uyeGuncelleIslem());
        butonEkle(butonlar, "Üyeyi Sil", KIRMIZI_1, KIRMIZI_2, () -> uyeSilIslem());
        butonEkle(butonlar, "Ada Göre Sırala", GRI_1, GRI_2, () -> {
            uyeYonetimi.uyeleriAdinaGoreSirala();
            veriDeposu.kaydet();
            uyeTablosunuYenile();
        });
        butonEkle(butonlar, "Aktif Göreve Göre Sırala", GRI_1, GRI_2, () -> {
            uyeYonetimi.uyeleriAktifGorevSayisinaGoreSirala();
            veriDeposu.kaydet();
            uyeTablosunuYenile();
        });

        JPanel sorgu = new JPanel(new GridLayout(1, 3, 12, 0));
        sorgu.setOpaque(false);
        sorgu.add(etiketliAlan("Üye No veya İsim", txtUyeAra));
        sorgu.add(etiketliAlan("Çalışma Alanı", cmbAlanFiltre));
        sorgu.add(etiketliAlan("Uygunluk", cmbUygunlukFiltre));

        JPanel sorguButonlari = butonSatiri();
        butonEkle(sorguButonlari, "Sorgula", MOR_1, MOR_2, () -> uyeTablosunuYenile());
        butonEkle(sorguButonlari, "Tümünü Listele", GRI_1, GRI_2, () -> {
            txtUyeAra.setText("");
            cmbAlanFiltre.setSelectedIndex(0);
            cmbUygunlukFiltre.setSelectedIndex(0);
            uyeTablosunuYenile();
        });

        uyeModel = tabloModeli(new String[]{
                "Üye No", "Ad Soyad", "Bölüm", "Çalışma Alanı", "Uygunluk", "Aktif Görev"});
        tblUyeler = stilTablo(uyeModel);
        tblUyeler.getColumnModel().getColumn(4).setCellRenderer(new UygunlukRozetRenderer());
        tblUyeler.getColumnModel().getColumn(5).setCellRenderer(new SayiRozetRenderer());

        // Tabloda seçilen üyenin bilgileri forma gelir
        tblUyeler.getSelectionModel().addListSelectionListener(e -> {
            Uye u = uyeYonetimi.uyeNoIleAra(seciliNo(tblUyeler));
            if (u != null) {
                txtUyeNo.setText("" + u.getUyeNo());
                txtUyeAd.setText(u.getAdSoyad());
                txtUyeBolum.setText(u.getBolum());
                comboSec(cmbUyeAlan, u.getCalismaAlani());
                cmbUyeUygunluk.setSelectedIndex(u.isUygun() ? 0 : 1);
            }
        });

        return sayfaOlustur(
                formKarti("Üye Bilgileri", form, butonlar),
                formKarti("Sorgulama", sorgu, sorguButonlari),
                tabloSarmalayici(tblUyeler));
    }

    // ==================== 2. ÇALIŞMA ALANLARI SAYFASI ====================
    private JPanel olusturAlanSayfasi() {

        txtAlanId = stilTextField();
        txtAlanAd = stilTextField();

        JPanel form = new JPanel(new GridLayout(1, 2, 18, 0));
        form.setOpaque(false);
        form.add(etiketliAlan("Alan ID (Sayı)", txtAlanId));
        form.add(etiketliAlan("Alan Adı", txtAlanAd));

        JPanel butonlar = butonSatiri();
        butonEkle(butonlar, "+ Alan Ekle", YESIL_1, YESIL_2, () -> alanEkleIslem());
        butonEkle(butonlar, "Alan Adını Güncelle", MOR_1, MOR_2, () -> alanGuncelleIslem());
        butonEkle(butonlar, "Alanı Sil", KIRMIZI_1, KIRMIZI_2, () -> alanSilIslem());

        alanModel = tabloModeli(new String[]{"Alan ID", "Alan Adı", "Üye Sayısı"});
        tblAlanlar = stilTablo(alanModel);
        tblAlanlar.getColumnModel().getColumn(2).setCellRenderer(new SayiRozetRenderer());

        tblAlanlar.getSelectionModel().addListSelectionListener(e -> {
            CalismaAlani a = alanYonetimi.calismaAlaniAra(seciliNo(tblAlanlar));
            if (a != null) {
                txtAlanId.setText("" + a.getAlanId());
                txtAlanAd.setText(a.getAlanAdi());
            }
        });

        return sayfaOlustur(
                formKarti("Çalışma Alanı Bilgileri", form, butonlar),
                null,
                tabloSarmalayici(tblAlanlar));
    }

    // ==================== 3. GÖREV YÖNETİMİ SAYFASI ====================
    private JPanel olusturGorevSayfasi() {

        txtGorevId = stilTextField();
        txtGorevAd = stilTextField();
        txtGorevAciklama = stilTextField();
        txtGun = stilTextField();
        txtAy = stilTextField();
        txtYil = stilTextField();
        cmbGorevDurum = stilComboBox(DURUMLAR);
        cmbDurumFiltre = stilComboBox(new String[]{HEPSI, DURUMLAR[0], DURUMLAR[1], DURUMLAR[2]});

        JPanel form = new JPanel(new GridLayout(2, 4, 14, 8));
        form.setOpaque(false);
        form.add(etiketliAlan("Görev ID", txtGorevId));
        form.add(etiketliAlan("Görev Adı", txtGorevAd));
        form.add(etiketliAlan("Açıklama", txtGorevAciklama));
        form.add(etiketliAlan("Durum", cmbGorevDurum));
        form.add(etiketliAlan("Teslim Gün", txtGun));
        form.add(etiketliAlan("Teslim Ay", txtAy));
        form.add(etiketliAlan("Teslim Yıl", txtYil));
        form.add(etiketliAlan("Listelenecek Durum", cmbDurumFiltre));

        JPanel butonlar = butonSatiri();
        butonEkle(butonlar, "+ Görev Ekle", YESIL_1, YESIL_2, () -> gorevEkleIslem());
        butonEkle(butonlar, "Görevi Güncelle", MOR_1, MOR_2, () -> gorevGuncelleIslem());
        butonEkle(butonlar, "Görevi Tamamla", MOR_1, MOR_2, () -> gorevTamamlaIslem());
        butonEkle(butonlar, "Görevi Sil", KIRMIZI_1, KIRMIZI_2, () -> gorevSilIslem());
        butonEkle(butonlar, "Teslim Tarihine Göre Sırala", GRI_1, GRI_2, () -> {
            gorevYonetimi.teslimTarihineGoreSirala();
            veriDeposu.kaydet();
            gorevTablolariniYenile();
        });
        cmbDurumFiltre.addActionListener(e -> gorevTablolariniYenile());

        gorevModel = tabloModeli(new String[]{
                "Görev ID", "Görev Adı", "Açıklama", "Teslim Tarihi", "Durum", "Sorumlu Üyeler"});
        tblGorevler = stilTablo(gorevModel);
        tblGorevler.getColumnModel().getColumn(4).setCellRenderer(new UygunlukRozetRenderer());

        tblGorevler.getSelectionModel().addListSelectionListener(e -> {
            Gorev g = gorevYonetimi.gorevAra(seciliNo(tblGorevler));
            if (g != null) {
                txtGorevId.setText("" + g.getGorevId());
                txtGorevAd.setText(g.getGorevAdi());
                txtGorevAciklama.setText(g.getAciklama());
                txtGun.setText("" + g.getGun());
                txtAy.setText("" + g.getAy());
                txtYil.setText("" + g.getYil());
                cmbGorevDurum.setSelectedIndex(g.getDurum());
            }
        });

        return sayfaOlustur(
                formKarti("Görev Bilgileri", form, butonlar),
                null,
                tabloSarmalayici(tblGorevler));
    }

    // ==================== 4. GÖREV ATAMA SAYFASI ====================
    private JPanel olusturAtamaSayfasi() {

        JLabel aciklama = new JLabel(
                "1) Soldan görevi seçin.   2) Üye önerisi alın veya sağdan üye seçin.   3) Atamayı onaylayın.   (Bir göreve en fazla "
                        + Gorev.MAKS_SORUMLU + " üye atanabilir.)");
        aciklama.setForeground(YAZI_GRI);
        aciklama.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel butonlar = butonSatiri();
        butonEkle(butonlar, "Uygun Üyeleri Öner", YESIL_1, YESIL_2, () -> uyeOnerIslem());
        butonEkle(butonlar, "+ Seçili Üyeyi Ata", MOR_1, MOR_2, () -> ataIslem());
        butonEkle(butonlar, "Sorumluyu Değiştir", MOR_1, MOR_2, () -> sorumluDegistirIslem());
        butonEkle(butonlar, "Sorumluyu Çıkar", KIRMIZI_1, KIRMIZI_2, () -> atamaKaldirIslem());
        butonEkle(butonlar, "Tüm Üyeler", GRI_1, GRI_2, () -> atamaUyeTablosunuDoldur(uyeYonetimi.uyeleriListele()));

        atamaGorevModel = tabloModeli(new String[]{"ID", "Görev", "Teslim", "Durum", "Sorumlular"});
        tblAtamaGorev = stilTablo(atamaGorevModel);
        tblAtamaGorev.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblAtamaGorev.getColumnModel().getColumn(2).setPreferredWidth(95);
        tblAtamaGorev.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblAtamaGorev.getColumnModel().getColumn(4).setPreferredWidth(130);
        tblAtamaGorev.getColumnModel().getColumn(3).setCellRenderer(new UygunlukRozetRenderer());

        atamaUyeModel = tabloModeli(new String[]{"No", "Ad Soyad", "Alan", "Uygunluk", "Aktif Görev"});
        tblAtamaUye = stilTablo(atamaUyeModel);
        tblAtamaUye.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblAtamaUye.getColumnModel().getColumn(3).setPreferredWidth(105);
        tblAtamaUye.getColumnModel().getColumn(3).setCellRenderer(new UygunlukRozetRenderer());
        tblAtamaUye.getColumnModel().getColumn(4).setCellRenderer(new SayiRozetRenderer());

        JPanel tablolar = new JPanel(new GridLayout(1, 2, 14, 0));
        tablolar.setBackground(BG_ANA);
        tablolar.add(tabloSarmalayici(tblAtamaGorev));
        tablolar.add(tabloSarmalayici(tblAtamaUye));

        return sayfaOlustur(
                formKarti("Görev Atama", aciklama, butonlar),
                null,
                tablolar);
    }

    // ==================== ÜYE İŞLEMLERİ ====================
    private void uyeEkleIslem() {

        int no = sayiOku(txtUyeNo);
        String ad = VeriDeposu.kirp(txtUyeAd.getText());

        if (no <= 0) {
            mesaj("Üye numarası pozitif bir sayı olmalıdır.");
            return;
        }
        if (VeriDeposu.bosMu(ad)) {
            mesaj("Ad Soyad boş bırakılamaz.");
            return;
        }
        if (cmbUyeAlan.getSelectedIndex() < 0) {
            mesaj("Önce Çalışma Alanları sayfasından en az bir alan ekleyin.");
            return;
        }
        if (uyeYonetimi.uyeNoIleAra(no) != null) {
            mesaj("Bu numarada bir üye zaten kayıtlı.");
            return;
        }

        Uye yeniUye = new Uye(no, ad, bolumOku(), seciliYazi(cmbUyeAlan));
        if (cmbUyeUygunluk.getSelectedIndex() == 1) {
            yeniUye.setUygunlukDurumu(UygunlukDurumu.UYGUN_DEGIL);
        }

        if (uyeYonetimi.uyeEkle(yeniUye)) {
            kaydetVeYenile("Üye eklendi.");
        } else {
            mesaj("Üye eklenemedi.");
        }
    }

    private void uyeGuncelleIslem() {

        int no = sayiOku(txtUyeNo);
        String ad = VeriDeposu.kirp(txtUyeAd.getText());

        if (uyeYonetimi.uyeNoIleAra(no) == null) {
            mesaj("Bu numarada üye yok. Tablodan bir üye seçin (üye numarası değiştirilemez).");
            return;
        }
        if (VeriDeposu.bosMu(ad)) {
            mesaj("Ad Soyad boş bırakılamaz.");
            return;
        }

        if (uyeYonetimi.uyeBilgileriniGuncelle(no, ad, bolumOku(), seciliYazi(cmbUyeAlan))) {
            uyeYonetimi.uygunlukDurumuDegistir(no, cmbUyeUygunluk.getSelectedIndex() == 0);
            kaydetVeYenile("Üye bilgileri güncellendi.");
        } else {
            mesaj("Üye güncellenemedi.");
        }
    }

    private void uyeSilIslem() {

        Uye u = uyeYonetimi.uyeNoIleAra(sayiOku(txtUyeNo));

        if (u == null) {
            mesaj("Silmek için tablodan üye seçin veya Üye No girin.");
            return;
        }
        if (u.getAktifGorevSayisi() > 0) {
            mesaj(u.getAdSoyad() + " silinemez: " + u.getAktifGorevSayisi() + " aktif görevi var.");
            return;
        }
        if (onayla(u.getAdSoyad() + " silinsin mi?") && atamaServisi.uyeSil(u.getUyeNo())) {
            kaydetVeYenile("Üye silindi.");
        }
    }

    // Bölüm boş bırakılırsa "Belirtilmedi" yazılır
    private String bolumOku() {
        String bolum = VeriDeposu.kirp(txtUyeBolum.getText());
        return VeriDeposu.bosMu(bolum) ? "Belirtilmedi" : bolum;
    }

    // Üç sorgu ölçütü birlikte uygulanır
    private boolean uyeSorguyaUyuyorMu(Uye u) {

        String aranan = VeriDeposu.kirp(txtUyeAra.getText());

        if (aranan.length() > 0) {
            int arananNo = VeriDeposu.sayiyaCevir(aranan);

            if (arananNo >= 0) {
                // Sayı girildiyse üye numarası tam eşleşmeli
                if (u.getUyeNo() != arananNo) {
                    return false;
                }
            } else if (!VeriDeposu.iceriyorMu(u.getAdSoyad(), aranan)) {
                return false;
            }
        }

        if (cmbAlanFiltre.getSelectedIndex() > 0) {
            CalismaAlani alan = alanYonetimi.calismaAlaniAdinaGoreAra(u.getCalismaAlani());
            if (alan != alanYonetimi.calismaAlaniAdinaGoreAra(seciliYazi(cmbAlanFiltre))) {
                return false;
            }
        }

        if (cmbUygunlukFiltre.getSelectedIndex() == 1) {
            return u.isUygun();
        }
        if (cmbUygunlukFiltre.getSelectedIndex() == 2) {
            return !u.isUygun();
        }
        return true;
    }

    // ==================== ÇALIŞMA ALANI İŞLEMLERİ ====================
    private void alanEkleIslem() {

        int id = sayiOku(txtAlanId);

        if (id <= 0) {
            mesaj("Alan ID pozitif bir sayı olmalıdır.");
            return;
        }
        if (alanYonetimi.calismaAlaniEkle(id, VeriDeposu.kirp(txtAlanAd.getText()))) {
            kaydetVeYenile("Çalışma alanı eklendi.");
        } else {
            mesaj("Alan eklenemedi. Ad boş olabilir veya aynı ID/ad zaten kayıtlı.");
        }
    }

    private void alanGuncelleIslem() {

        if (alanYonetimi.calismaAlaniGuncelle(sayiOku(txtAlanId), VeriDeposu.kirp(txtAlanAd.getText()))) {
            kaydetVeYenile("Çalışma alanı güncellendi.");
        } else {
            mesaj("Alan güncellenemedi. Üyesi olan alanın adı değiştirilemez; ad boş veya kullanımda da olabilir.");
        }
    }

    private void alanSilIslem() {

        CalismaAlani a = alanYonetimi.calismaAlaniAra(sayiOku(txtAlanId));

        if (a == null) {
            mesaj("Silmek için tablodan alan seçin veya Alan ID girin.");
            return;
        }
        if (a.getUyeSayisi() > 0) {
            mesaj(a.getAlanAdi() + " silinemez: " + a.getUyeSayisi() + " üyesi var.");
            return;
        }
        if (onayla(a.getAlanAdi() + " alanı silinsin mi?") && alanYonetimi.calismaAlaniSil(a.getAlanId())) {
            kaydetVeYenile("Çalışma alanı silindi.");
        }
    }

    // ==================== GÖREV İŞLEMLERİ ====================
    private void gorevEkleIslem() {

        int id = sayiOku(txtGorevId);

        if (gorevYonetimi.gorevAra(id) != null) {
            mesaj("Bu ID ile bir görev zaten kayıtlı.");
            return;
        }

        try {
            Gorev yeni = new Gorev(id,
                    VeriDeposu.kirp(txtGorevAd.getText()),
                    VeriDeposu.kirp(txtGorevAciklama.getText()),
                    sayiOku(txtGun), sayiOku(txtAy), sayiOku(txtYil));

            yeni.durumDegistir(cmbGorevDurum.getSelectedIndex());

            if (gorevYonetimi.gorevEkle(yeni)) {
                kaydetVeYenile("Görev eklendi. Görev Atama sayfasından sorumlu seçebilirsiniz.");
            }
        } catch (IllegalArgumentException ex) {
            // Gorev sınıfı hangi bilginin hatalı olduğunu bildirir
            mesaj(ex.getMessage());
        }
    }

    private void gorevGuncelleIslem() {

        int id = sayiOku(txtGorevId);
        Gorev g = gorevYonetimi.gorevAra(id);

        if (g == null) {
            mesaj("Bu ID ile görev yok. Tablodan bir görev seçin (görev ID değiştirilemez).");
            return;
        }

        boolean bilgiTamam = gorevYonetimi.gorevBilgileriniGuncelle(id,
                VeriDeposu.kirp(txtGorevAd.getText()),
                VeriDeposu.kirp(txtGorevAciklama.getText()),
                sayiOku(txtGun), sayiOku(txtAy), sayiOku(txtYil));

        if (!bilgiTamam) {
            mesaj("Görev güncellenemedi. Ad ve açıklama dolu, tarih geçerli olmalıdır.");
            return;
        }

        if (gorevYonetimi.durumGuncelle(id, cmbGorevDurum.getSelectedIndex())) {
            kaydetVeYenile("Görev güncellendi.");
        } else {
            kaydetVeYenile("Bilgiler güncellendi ama görev yeniden açılamadı: sorumlularından biri artık görev"
                    + " alamıyor. Önce Görev Atama sayfasından o üyeyi çıkarın.");
        }
    }

    private void gorevTamamlaIslem() {

        int id = sayiOku(txtGorevId);
        Gorev g = gorevYonetimi.gorevAra(id);

        if (g == null) {
            mesaj("Tablodan bir görev seçin veya Görev ID girin.");
        } else if (g.getDurum() == 2) {
            mesaj("Bu görev zaten tamamlanmış.");
        } else if (gorevYonetimi.durumGuncelle(id, 2)) {
            kaydetVeYenile("Görev tamamlandı.");
        }
    }

    private void gorevSilIslem() {

        Gorev g = gorevYonetimi.gorevAra(sayiOku(txtGorevId));

        if (g == null) {
            mesaj("Tablodan bir görev seçin veya Görev ID girin.");
            return;
        }
        if (g.getSorumluSayisi() > 0 && g.getDurum() != 2) {
            mesaj("Bu görevin sorumluları var: " + sorumluYaz(g) + ". Önce sorumluları çıkarın.");
            return;
        }
        if (onayla(g.getGorevAdi() + " görevi silinsin mi?") && gorevYonetimi.gorevSil(g.getGorevId())) {
            kaydetVeYenile("Görev silindi.");
        }
    }

    // ==================== ATAMA İŞLEMLERİ ====================
    private Gorev atamaGoreviniAl() {
        Gorev g = gorevYonetimi.gorevAra(seciliNo(tblAtamaGorev));
        if (g == null) {
            mesaj("Önce soldaki tablodan bir görev seçin.");
        }
        return g;
    }

    // Aktif görev sayısı en az olan uygun üyeleri listeler, seçimi kullanıcı yapar
    private void uyeOnerIslem() {

        Gorev g = atamaGoreviniAl();
        if (g == null) {
            return;
        }
        if (g.getDurum() == 2) {
            mesaj("Tamamlanmış göreve üye atanamaz.");
            return;
        }

        if (g.getSorumluSayisi() == Gorev.MAKS_SORUMLU) {
            mesaj("Bu görevde zaten " + Gorev.MAKS_SORUMLU + " sorumlu var. Birini değiştirebilir veya çıkarabilirsiniz.");
            return;
        }

        Uye[] onerilenler = atamaServisi.uygunUyeleriOner(g.getGorevId());

        if (onerilenler.length == 0) {
            mesaj("Bu görev için uygun üye yok. (Bir üye en fazla "
                    + atamaServisi.getLimit() + " aktif görev alabilir.)");
            return;
        }

        atamaUyeTablosunuDoldur(onerilenler);
        tblAtamaUye.setRowSelectionInterval(0, 0);
    }

    // Seçili üye bu göreve atanabilir mi? Atanamazsa nedenini söyler, null döner
    private Uye atanacakUyeyiAl(Gorev g) {

        Uye u = uyeYonetimi.uyeNoIleAra(seciliNo(tblAtamaUye));

        if (g.getDurum() == 2) {
            mesaj("Tamamlanmış göreve üye atanamaz.");
        } else if (u == null) {
            mesaj("Sağdaki tablodan bir üye seçin.");
        } else if (g.sorumluMu(u)) {
            mesaj(u.getAdSoyad() + " zaten bu görevin sorumlusu.");
        } else if (!u.isUygun()) {
            mesaj(u.getAdSoyad() + " şu anda uygun değil.");
        } else if (u.getAktifGorevSayisi() >= atamaServisi.getLimit()) {
            mesaj(u.getAdSoyad() + " en fazla görev sayısına (" + atamaServisi.getLimit() + ") ulaşmış.");
        } else {
            return u;
        }
        return null;
    }

    // Göreve yeni sorumlu ekler (en fazla 3)
    private void ataIslem() {

        Gorev g = atamaGoreviniAl();
        if (g == null) {
            return;
        }
        if (g.getSorumluSayisi() == Gorev.MAKS_SORUMLU) {
            mesaj("Bu görevde zaten " + Gorev.MAKS_SORUMLU + " sorumlu var. Birini değiştirebilir veya çıkarabilirsiniz.");
            return;
        }

        Uye yeni = atanacakUyeyiAl(g);
        if (yeni == null) {
            return;
        }

        String soru = g.getGorevAdi() + " görevi " + yeni.getAdSoyad() + " üyesine atansın mı?";
        if (g.getSorumluSayisi() > 0) {
            soru = soru + "\nŞimdiki sorumlular: " + sorumluYaz(g);
        }

        if (atamaServisi.gorevAta(g.getGorevId(), yeni.getUyeNo(), onayla(soru))) {
            kaydetVeYenile("Görev " + yeni.getAdSoyad() + " üyesine atandı. Sorumlu sayısı: "
                    + g.getSorumluSayisi() + "/" + Gorev.MAKS_SORUMLU);
        }
    }

    // Sorumlulardan birinin yerine sağda seçili üyeyi geçirir
    private void sorumluDegistirIslem() {

        Gorev g = atamaGoreviniAl();
        if (g == null) {
            return;
        }
        if (g.getSorumluSayisi() == 0) {
            mesaj("Bu görevin sorumlusu yok. Önce üye atayın.");
            return;
        }

        Uye yeni = atanacakUyeyiAl(g);
        if (yeni == null) {
            return;
        }

        Uye eski = sorumluSec(g, yeni.getAdSoyad() + " kimin yerine geçsin?");

        if (eski != null && atamaServisi.gorevYenidenAta(
                g.getGorevId(), eski.getUyeNo(), yeni.getUyeNo())) {
            kaydetVeYenile(eski.getAdSoyad() + " yerine " + yeni.getAdSoyad() + " atandı.");
        }
    }

    private void atamaKaldirIslem() {

        Gorev g = atamaGoreviniAl();
        if (g == null) {
            return;
        }
        if (g.getSorumluSayisi() == 0) {
            mesaj("Bu görevin sorumlusu yok.");
            return;
        }

        Uye u = sorumluSec(g, "Görevden kim çıkarılsın?");

        if (u != null && atamaServisi.gorevAtamasiniSil(g.getGorevId(), u.getUyeNo())) {
            kaydetVeYenile(u.getAdSoyad() + " görevden çıkarıldı.");
        }
    }

    // Görevin sorumlularını listeleyip birini seçtirir, vazgeçilirse null döner
    private Uye sorumluSec(Gorev g, String soru) {

        Uye[] sorumlular = g.getSorumlular();
        JComboBox<String> kutu = new JComboBox<>();

        for (int i = 0; i < sorumlular.length; i++) {
            kutu.addItem(sorumlular[i].getUyeNo() + " - " + sorumlular[i].getAdSoyad());
        }

        int cevap = JOptionPane.showConfirmDialog(this, new Object[]{soru, kutu},
                "Sorumlu Seçimi", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

        return (cevap == JOptionPane.OK_OPTION) ? sorumlular[kutu.getSelectedIndex()] : null;
    }

    // ==================== KAYDETME VE TABLOLAR ====================

    // Veri yapısı değiştikten sonra tüm veriler dosyaya yeniden yazılır
    private void kaydetVeYenile(String basariMesaji) {

        boolean kaydedildi = veriDeposu.kaydet();
        verileriYenile();

        if (kaydedildi) {
            mesaj(basariMesaji);
        } else {
            mesaj("İşlem yapıldı ama dosyaya KAYDEDİLEMEDİ. Klasörün yazma iznini kontrol edin.");
        }
    }

    private void verileriYenile() {
        alanTablosunuYenile();
        uyeTablosunuYenile();
        gorevTablolariniYenile();
        atamaUyeTablosunuDoldur(uyeYonetimi.uyeleriListele());
        kpiKartlariniGuncelle();
    }

    private void uyeTablosunuYenile() {

        uyeModel.setRowCount(0);
        Uye[] uyeler = uyeYonetimi.uyeleriListele();

        for (int i = 0; i < uyeler.length; i++) {
            Uye u = uyeler[i];

            if (uyeSorguyaUyuyorMu(u)) {
                uyeModel.addRow(new Object[]{
                        u.getUyeNo(), u.getAdSoyad(), u.getBolum(), u.getCalismaAlani(),
                        u.isUygun() ? UYGUN_YAZI : UYGUN_DEGIL_YAZI, u.getAktifGorevSayisi()
                });
            }
        }
    }

    // Alan tablosu ile birlikte alan seçim kutularını da doldurur
    private void alanTablosunuYenile() {

        String formSecimi = seciliYazi(cmbUyeAlan);
        String filtreSecimi = seciliYazi(cmbAlanFiltre);

        alanModel.setRowCount(0);
        cmbUyeAlan.removeAllItems();
        cmbAlanFiltre.removeAllItems();
        cmbAlanFiltre.addItem(HEPSI);

        CalismaAlani[] alanlar = alanYonetimi.calismaAlanlariniGetir();

        for (int i = 0; i < alanlar.length; i++) {
            alanModel.addRow(new Object[]{
                    alanlar[i].getAlanId(), alanlar[i].getAlanAdi(), alanlar[i].getUyeSayisi()
            });
            cmbUyeAlan.addItem(alanlar[i].getAlanAdi());
            cmbAlanFiltre.addItem(alanlar[i].getAlanAdi());
        }

        comboSec(cmbUyeAlan, formSecimi);
        comboSec(cmbAlanFiltre, filtreSecimi);
    }

    private void gorevTablolariniYenile() {

        // Atama sayfasında seçili görev yenilemeden sonra da seçili kalır
        int seciliGorev = seciliNo(tblAtamaGorev);
        int filtre = cmbDurumFiltre.getSelectedIndex();

        gorevModel.setRowCount(0);
        atamaGorevModel.setRowCount(0);

        Gorev[] gorevler = (filtre > 0)
                ? gorevYonetimi.durumaGoreGetir(filtre - 1)
                : gorevYonetimi.gorevleriGetir();

        for (int i = 0; i < gorevler.length; i++) {
            Gorev g = gorevler[i];
            gorevModel.addRow(new Object[]{
                    g.getGorevId(), g.getGorevAdi(), g.getAciklama(),
                    tarihYaz(g), DURUMLAR[g.getDurum()], sorumluYaz(g)
            });
        }

        gorevler = gorevYonetimi.gorevleriGetir();

        for (int i = 0; i < gorevler.length; i++) {
            Gorev g = gorevler[i];
            atamaGorevModel.addRow(new Object[]{
                    g.getGorevId(), g.getGorevAdi(), tarihYaz(g), DURUMLAR[g.getDurum()], sorumluYaz(g)
            });
            if (g.getGorevId() == seciliGorev) {
                tblAtamaGorev.setRowSelectionInterval(i, i);
            }
        }
    }

    private void atamaUyeTablosunuDoldur(Uye[] uyeler) {

        atamaUyeModel.setRowCount(0);

        for (int i = 0; i < uyeler.length; i++) {
            Uye u = uyeler[i];
            atamaUyeModel.addRow(new Object[]{
                    u.getUyeNo(), u.getAdSoyad(), u.getCalismaAlani(),
                    u.isUygun() ? UYGUN_YAZI : UYGUN_DEGIL_YAZI, u.getAktifGorevSayisi()
            });
        }
    }

    // Sayılar tablodan değil veri yapılarından hesaplanır (sorgu sonucu etkilemez)
    private void kpiKartlariniGuncelle() {

        int toplamUye = uyeYonetimi.uyeleriListele().length;
        int uygunUye = uyeYonetimi.uygunUyeleriGetir().length;
        int toplamGorev = gorevYonetimi.gorevleriGetir().length;
        int bitenGorev = gorevYonetimi.durumaGoreGetir(2).length;

        // Durumu UYGUN olan ve görev sınırını doldurmamış üyeler
        int gorevAlabilen = atamaServisi.uygunUyeleriGetir().length;
        int oran = (toplamUye == 0) ? 0 : (gorevAlabilen * 100) / toplamUye;

        lblToplamUyeDeger.setText("" + toplamUye);
        lblAktifGorevDeger.setText("" + (toplamGorev - bitenGorev));
        lblUygunOranDeger.setText("%" + oran);
        lblSidebarUygunUye.setText("" + uygunUye);
        lblSidebarBitenGorev.setText("" + bitenGorev);
    }

    // ==================== KÜÇÜK YARDIMCILAR ====================
    private String tarihYaz(Gorev g) {
        return ikiHane(g.getGun()) + "/" + ikiHane(g.getAy()) + "/" + g.getYil();
    }

    private String ikiHane(int sayi) {
        return (sayi < 10) ? "0" + sayi : "" + sayi;
    }

    private String sorumluYaz(Gorev g) {

        Uye[] sorumlular = g.getSorumlular();

        if (sorumlular.length == 0) {
            return "Atanmamış";
        }

        String sonuc = sorumlular[0].getAdSoyad();

        for (int i = 1; i < sorumlular.length; i++) {
            sonuc = sonuc + ", " + sorumlular[i].getAdSoyad();
        }

        return sonuc;
    }

    // Kutudaki sayıyı okur, sayı değilse -1 döner
    private int sayiOku(JTextField kutu) {
        return VeriDeposu.sayiyaCevir(VeriDeposu.kirp(kutu.getText()));
    }

    // Seçili satırın ilk sütunundaki numara, seçim yoksa -1
    private int seciliNo(JTable tablo) {
        int satir = tablo.getSelectedRow();
        if (satir < 0 || satir >= tablo.getRowCount()) {
            return -1;
        }
        return (Integer) tablo.getValueAt(satir, 0);
    }

    private String seciliYazi(JComboBox<String> kutu) {
        return (String) kutu.getSelectedItem();
    }

    private void comboSec(JComboBox<String> kutu, String yazi) {
        for (int i = 0; i < kutu.getItemCount(); i++) {
            // Üyedeki alan adı "web", listedeki "Web" olabilir
            if (yazi != null && yazi.length() == kutu.getItemAt(i).length()
                    && VeriDeposu.iceriyorMu(kutu.getItemAt(i), yazi)) {
                kutu.setSelectedIndex(i);
                return;
            }
        }
    }

    private void mesaj(String metin) {
        JOptionPane.showMessageDialog(this, metin);
    }

    private boolean onayla(String soru) {
        return JOptionPane.showConfirmDialog(this, soru, "Onay",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // ==================== SAYFA PARÇALARI ====================
    private JPanel sayfaOlustur(JPanel form, JPanel sorgu, JComponent tablo) {

        JPanel ust = new JPanel(new BorderLayout(0, 10));
        ust.setBackground(BG_ANA);
        ust.add(form, BorderLayout.NORTH);
        if (sorgu != null) {
            ust.add(sorgu, BorderLayout.SOUTH);
        }

        JPanel sayfa = new JPanel(new BorderLayout(0, 12));
        sayfa.setBackground(BG_ANA);
        sayfa.add(ust, BorderLayout.NORTH);
        sayfa.add(tablo, BorderLayout.CENTER);
        return sayfa;
    }

    private JPanel formKarti(String baslik, JComponent form, JPanel butonlar) {

        YuvarlakPanel kart = new YuvarlakPanel(16, BG_KART, KENAR_MOR);
        kart.setLayout(new BorderLayout(0, 8));
        kart.setBorder(new EmptyBorder(10, 16, 12, 16));

        JLabel lbl = new JLabel(baslik);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        lbl.setForeground(YAZI_BEYAZ);

        kart.add(lbl, BorderLayout.NORTH);
        kart.add(form, BorderLayout.CENTER);
        kart.add(butonlar, BorderLayout.SOUTH);
        return kart;
    }

    private JPanel butonSatiri() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        return p;
    }

    private void butonEkle(JPanel satir, String yazi, Color renk1, Color renk2, Runnable islem) {
        GradjanButon b = new GradjanButon(yazi, renk1, renk2);
        b.addActionListener(e -> islem.run());
        satir.add(b);
    }

    private DefaultTableModel tabloModeli(String[] basliklar) {
        return new DefaultTableModel(basliklar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // ==================== ÖZEL STİL BİLEŞENLERİ ====================
    private JPanel etiketliAlan(String etiket, JComponent bilesen) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(etiket);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(YAZI_GRI);
        p.add(lbl, BorderLayout.NORTH);
        p.add(bilesen, BorderLayout.CENTER);
        return p;
    }

    private JTextField stilTextField() {
        JTextField tf = new JTextField();
        tf.setBackground(BG_INPUT);
        tf.setForeground(YAZI_BEYAZ);
        tf.setCaretColor(ACCENT_CYAN);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBorder(new CompoundBorder(new LineBorder(KENAR_SADE, 1), new EmptyBorder(6, 10, 6, 10)));
        return tf;
    }

    private JComboBox<String> stilComboBox(String[] ogeler) {
        JComboBox<String> cmb = new JComboBox<>(ogeler);
        // Koyu temada ok işareti görünsün diye beyaz çizilir
        cmb.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                return new BasicArrowButton(SwingConstants.SOUTH, BG_INPUT, BG_INPUT, YAZI_BEYAZ, BG_INPUT);
            }
        });
        cmb.setBorder(new LineBorder(KENAR_SADE, 1));
        cmb.setBackground(BG_INPUT);
        cmb.setForeground(YAZI_BEYAZ);
        cmb.setFont(new Font("SansSerif", Font.BOLD, 12));
        return cmb;
    }

    private JTable stilTablo(DefaultTableModel model) {
        JTable tablo = new JTable(model);
        tablo.setBackground(BG_TABLO_TEK);
        tablo.setForeground(YAZI_BEYAZ);
        tablo.setRowHeight(34);
        tablo.setShowGrid(false);
        tablo.setIntercellSpacing(new Dimension(0, 0));
        tablo.setSelectionBackground(BG_SECILI);
        tablo.setSelectionForeground(YAZI_BEYAZ);
        tablo.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JTableHeader header = tablo.getTableHeader();
        header.setBackground(new Color(32, 38, 62));
        header.setForeground(YAZI_BEYAZ);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, KENAR_SADE));

        tablo.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_TABLO_TEK : BG_TABLO_CIFT);
                }
                c.setForeground(YAZI_BEYAZ);
                // Sütuna sığmayan yazı fareyle üstüne gelince görünür
                c.setToolTipText("" + value);
                return c;
            }
        });
        return tablo;
    }

    private JScrollPane tabloSarmalayici(JTable tablo) {
        JScrollPane sp = new JScrollPane(tablo);
        sp.getViewport().setBackground(BG_TABLO_TEK);
        sp.setBorder(new LineBorder(KENAR_SADE, 1));
        return sp;
    }

    // ==================== ÖZEL ÇİZİM SINIFLARI ====================
    private static class YuvarlakPanel extends JPanel {
        private final int yaricap;
        private final Color dolgu;
        private final Color kenar;

        public YuvarlakPanel(int yaricap, Color dolgu, Color kenar) {
            this.yaricap = yaricap;
            this.dolgu = dolgu;
            this.kenar = kenar;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(dolgu);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, yaricap, yaricap));
            if (kenar != null) {
                g2.setColor(kenar);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, yaricap, yaricap));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class KpiKartPanel extends YuvarlakPanel {
        private final Color altSeritRengi;

        public KpiKartPanel(Color altSeritRengi) {
            super(14, BG_KART, KENAR_SADE);
            this.altSeritRengi = altSeritRengi;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(altSeritRengi);
            g2.fillRoundRect(14, getHeight() - 5, getWidth() - 28, 4, 4, 4);
            g2.dispose();
        }
    }

    private static class GradjanButon extends JButton {
        private final Color renk1;
        private final Color renk2;

        public GradjanButon(String metin, Color renk1, Color renk2) {
            super(metin);
            this.renk1 = renk1;
            this.renk2 = renk2;
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c1 = getModel().isRollover() ? renk1.brighter() : renk1;
            Color c2 = getModel().isRollover() ? renk2.brighter() : renk2;
            g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class SidebarButon extends JButton {
        private boolean aktif;

        public SidebarButon(String metin, boolean aktif) {
            super(metin);
            this.aktif = aktif;
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setHorizontalAlignment(SwingConstants.LEFT);
            setForeground(YAZI_BEYAZ);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 16, 10, 16));
        }

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (aktif) {
                g2.setColor(new Color(40, 48, 82));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setPaint(new GradientPaint(0, 0, ACCENT_CYAN, getWidth(), getHeight(), KENAR_MOR));
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(32, 38, 64));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Tablo içi yeşil/kırmızı durum rozeti
    private static class UygunlukRozetRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel hucre = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
            hucre.setBackground(isSelected ? BG_SECILI : (row % 2 == 0 ? BG_TABLO_TEK : BG_TABLO_CIFT));

            String metin = "" + value;
            boolean olumlu = VeriDeposu.esitMi(metin, UYGUN_YAZI)
                    || VeriDeposu.esitMi(metin, DURUMLAR[2]);
            Color rozetRenk = olumlu ? ACCENT_YESIL : (VeriDeposu.esitMi(metin, UYGUN_DEGIL_YAZI) ? ACCENT_KIRMIZI : ACCENT_AMBER);

            JLabel rozet = new JLabel(metin) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(rozetRenk);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            rozet.setForeground(Color.WHITE);
            rozet.setFont(new Font("SansSerif", Font.BOLD, 11));
            rozet.setBorder(new EmptyBorder(3, 10, 3, 10));
            hucre.add(rozet);
            return hucre;
        }
    }

    // Tablo içi yuvarlak sayı rozeti
    private static class SayiRozetRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel hucre = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 6));
            hucre.setBackground(isSelected ? BG_SECILI : (row % 2 == 0 ? BG_TABLO_TEK : BG_TABLO_CIFT));

            String metin = "" + value;
            JLabel rozet = new JLabel(metin, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(67, 79, 130));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            rozet.setForeground(YAZI_BEYAZ);
            rozet.setFont(new Font("SansSerif", Font.BOLD, 11));
            rozet.setPreferredSize(new Dimension(26, 22));
            hucre.add(rozet);
            return hucre;
        }
    }
}
