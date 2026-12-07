import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

    // ==================== PROJE SERVİSLERİ ====================
    private UyeYonetimi uyeYonetimi;
    private CalismaAlaniYonetimi alanYonetimi;
    private GorevYonetimService gorevYonetimi;
    private GorevAtamaServisi atamaServisi;
    private GorevRepository gorevRepository;
    private boolean servisModu = false;

    // ==================== DİZİ TABANLI YEDEK DEPO (BAĞIMSIZ MOD) ====================
    private static final int MAKS_KAYIT = 200;
    private String[][] diziUyeler = new String[MAKS_KAYIT][6];
    private int diziUyeSayisi = 0;

    private String[][] diziAlanlar = new String[MAKS_KAYIT][3];
    private int diziAlanSayisi = 0;

    private String[][] diziGorevler = new String[MAKS_KAYIT][6];
    private int diziGorevSayisi = 0;

    // ==================== KART LAYOUT & ÜST İSTATİSTİKLER ====================
    private CardLayout sayfaLayout;
    private JPanel sayfaKonteyner;
    private SidebarButon[] menuButonlari = new SidebarButon[4];

    private JLabel lblToplamUyeDeger;
    private JLabel lblAktifGorevDeger;
    private JLabel lblDolulukDeger;
    private JLabel lblSidebarAktifUye;
    private JLabel lblSidebarBitenGorev;

    // ==================== TABLO MODELLERİ ====================
    private DefaultTableModel uyeModel;
    private DefaultTableModel alanModel;
    private DefaultTableModel gorevModel;

    // ==================== FORM BİLEŞENLERİ ====================
    private JTextField txtUyeNo, txtUyeAd, txtUyeBolum, txtUyeAlan, txtUyeAra;
    private JComboBox<String> cmbUyeUygunluk;
    private JTable tblUyeler;

    private JTextField txtAlanId, txtAlanAd;
    private JTable tblAlanlar;

    private JTextField txtGorevId, txtGorevAd, txtGorevAciklama, txtGun, txtAy, txtYil, txtGorevUyeNo;
    private JTable tblGorevler;

    private JTextField txtAtamaGorevId, txtAtamaUyeNo;
    private JTextArea txtAtamaLog;

    // 1. KURUCU: Mevcut projendeki servislerle doğrudan çalışır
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
        this.servisModu = (uyeYonetimi != null && alanYonetimi != null
                && gorevYonetimi != null && atamaServisi != null && gorevRepository != null);

        arayuzuHazirla();
        if (!servisModu) {
            ornekVerileriYukle();
        }
        verileriYenile();
    }

    // 2. KURUCU: Servis verilmeden tek başına çalıştırılırsa örnek verilerle açılır
    public CampusHubArayuz() {
        this(null, null, null, null, null);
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

        JLabel l1 = new JLabel("Aktif Üye:");
        l1.setForeground(YAZI_GRI);
        l1.setFont(new Font("SansSerif", Font.PLAIN, 12));

        lblSidebarAktifUye = new JLabel("0", SwingConstants.RIGHT);
        lblSidebarAktifUye.setForeground(ACCENT_CYAN);
        lblSidebarAktifUye.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel l2 = new JLabel("Biten Görevler:");
        l2.setForeground(YAZI_GRI);
        l2.setFont(new Font("SansSerif", Font.PLAIN, 12));

        lblSidebarBitenGorev = new JLabel("0", SwingConstants.RIGHT);
        lblSidebarBitenGorev.setForeground(ACCENT_YESIL);
        lblSidebarBitenGorev.setFont(new Font("SansSerif", Font.BOLD, 13));

        altOzet.add(l1);
        altOzet.add(lblSidebarAktifUye);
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
        lblDolulukDeger = new JLabel("%0");

        kartlarGrid.add(olusturKpiKarti("Toplam Kayıtlı Üye", lblToplamUyeDeger, ACCENT_CYAN));
        kartlarGrid.add(olusturKpiKarti("Aktif Görevler", lblAktifGorevDeger, ACCENT_AMBER));
        kartlarGrid.add(olusturKpiKarti("Sistem Doluluk Oranı", lblDolulukDeger, ACCENT_PINK));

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
        JPanel sayfa = new JPanel(new BorderLayout(0, 12));
        sayfa.setBackground(BG_ANA);

        // Form Kartı
        YuvarlakPanel formKart = new YuvarlakPanel(16, BG_KART, KENAR_MOR);
        formKart.setLayout(new BorderLayout(0, 10));
        formKart.setBorder(new EmptyBorder(14, 18, 16, 18));

        JLabel formBaslik = new JLabel("Üye Bilgileri");
        formBaslik.setFont(new Font("SansSerif", Font.BOLD, 14));
        formBaslik.setForeground(YAZI_BEYAZ);
        formKart.add(formBaslik, BorderLayout.NORTH);

        JPanel alanlarGrid = new JPanel(new GridLayout(3, 2, 18, 10));
        alanlarGrid.setOpaque(false);

        txtUyeNo = stilTextField();
        txtUyeAd = stilTextField();
        txtUyeBolum = stilTextField();
        txtUyeAlan = stilTextField();
        cmbUyeUygunluk = stilComboBox(new String[]{"UYGUN", "UYGUN_DEGIL"});
        txtUyeAra = stilTextField();

        alanlarGrid.add(etiketliAlan("Üye No", txtUyeNo));
        alanlarGrid.add(etiketliAlan("Ad Soyad", txtUyeAd));
        alanlarGrid.add(etiketliAlan("Bölüm", txtUyeBolum));
        alanlarGrid.add(etiketliAlan("Çalışma Alanı", txtUyeAlan));
        alanlarGrid.add(etiketliAlan("Uygunluk Durumu", cmbUyeUygunluk));
        alanlarGrid.add(etiketliAlan("İsim / No Ara", txtUyeAra));

        formKart.add(alanlarGrid, BorderLayout.CENTER);

        // Buton Satırı
        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        butonSatiri.setBackground(BG_ANA);

        GradjanButon btnEkle = new GradjanButon("+ Üye Ekle", new Color(16, 185, 129), new Color(5, 150, 105));
        GradjanButon btnGuncelle = new GradjanButon("Seçili Üyeyi Güncelle", new Color(99, 102, 241), new Color(139, 92, 246));
        GradjanButon btnSil = new GradjanButon("Seçili Üyeyi Sil", new Color(239, 68, 68), new Color(220, 38, 38));
        GradjanButon btnAra = new GradjanButon("Ara", new Color(45, 53, 82), new Color(36, 43, 68));
        GradjanButon btnListele = new GradjanButon("Tümünü Listele", new Color(45, 53, 82), new Color(36, 43, 68));

        butonSatiri.add(btnEkle);
        butonSatiri.add(btnGuncelle);
        butonSatiri.add(btnSil);
        butonSatiri.add(btnAra);
        butonSatiri.add(btnListele);

        JPanel ustKisim = new JPanel(new BorderLayout(0, 12));
        ustKisim.setBackground(BG_ANA);
        ustKisim.add(formKart, BorderLayout.CENTER);
        ustKisim.add(butonSatiri, BorderLayout.SOUTH);

        // Tablo
        uyeModel = new DefaultTableModel(
                new String[]{"Üye No", "Ad Soyad", "Bölüm", "Çalışma Alanı", "Uygunluk", "Aktif Görev"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblUyeler = stilTablo(uyeModel);
        tblUyeler.getColumnModel().getColumn(4).setCellRenderer(new UygunlukRozetRenderer());
        tblUyeler.getColumnModel().getColumn(5).setCellRenderer(new SayiRozetRenderer());

        tblUyeler.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tblUyeler.getSelectedRow();
                if (r >= 0) {
                    txtUyeNo.setText(uyeModel.getValueAt(r, 0).toString());
                    txtUyeAd.setText(uyeModel.getValueAt(r, 1).toString());
                    txtUyeBolum.setText(uyeModel.getValueAt(r, 2).toString());
                    txtUyeAlan.setText(uyeModel.getValueAt(r, 3).toString());
                }
            }
        });

        // Aksiyonlar
        btnEkle.addActionListener(e -> uyeEkleIslem());
        btnGuncelle.addActionListener(e -> uyeGuncelleIslem());
        btnSil.addActionListener(e -> uyeSilIslem());
        btnAra.addActionListener(e -> uyeAraIslem());
        btnListele.addActionListener(e -> {
            txtUyeAra.setText("");
            uyeTablosunuYenile();
        });

        sayfa.add(ustKisim, BorderLayout.NORTH);
        sayfa.add(tabloSarmalayici(tblUyeler), BorderLayout.CENTER);
        return sayfa;
    }

    // ==================== 2. ÇALIŞMA ALANLARI SAYFASI ====================
    private JPanel olusturAlanSayfasi() {
        JPanel sayfa = new JPanel(new BorderLayout(0, 12));
        sayfa.setBackground(BG_ANA);

        YuvarlakPanel formKart = new YuvarlakPanel(16, BG_KART, KENAR_MOR);
        formKart.setLayout(new BorderLayout(0, 10));
        formKart.setBorder(new EmptyBorder(14, 18, 16, 18));

        JLabel formBaslik = new JLabel("Çalışma Alanı Bilgileri");
        formBaslik.setFont(new Font("SansSerif", Font.BOLD, 14));
        formBaslik.setForeground(YAZI_BEYAZ);
        formKart.add(formBaslik, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 18, 10));
        grid.setOpaque(false);
        txtAlanId = stilTextField();
        txtAlanAd = stilTextField();
        grid.add(etiketliAlan("Alan ID (Sayı)", txtAlanId));
        grid.add(etiketliAlan("Alan Adı", txtAlanAd));
        formKart.add(grid, BorderLayout.CENTER);

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        butonSatiri.setBackground(BG_ANA);

        GradjanButon btnEkle = new GradjanButon("+ Alan Ekle", new Color(16, 185, 129), new Color(5, 150, 105));
        GradjanButon btnGuncelle = new GradjanButon("Alan Adını Güncelle", new Color(99, 102, 241), new Color(139, 92, 246));
        GradjanButon btnSil = new GradjanButon("Alan Sil", new Color(239, 68, 68), new Color(220, 38, 38));
        GradjanButon btnYenile = new GradjanButon("Listeyi Yenile", new Color(45, 53, 82), new Color(36, 43, 68));

        butonSatiri.add(btnEkle);
        butonSatiri.add(btnGuncelle);
        butonSatiri.add(btnSil);
        butonSatiri.add(btnYenile);

        JPanel ustKisim = new JPanel(new BorderLayout(0, 12));
        ustKisim.setBackground(BG_ANA);
        ustKisim.add(formKart, BorderLayout.CENTER);
        ustKisim.add(butonSatiri, BorderLayout.SOUTH);

        alanModel = new DefaultTableModel(new String[]{"Alan ID", "Alan Adı", "Üye Sayısı"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblAlanlar = stilTablo(alanModel);
        tblAlanlar.getColumnModel().getColumn(2).setCellRenderer(new SayiRozetRenderer());

        btnEkle.addActionListener(e -> alanEkleIslem());
        btnGuncelle.addActionListener(e -> alanGuncelleIslem());
        btnSil.addActionListener(e -> alanSilIslem());
        btnYenile.addActionListener(e -> alanTablosunuYenile());

        sayfa.add(ustKisim, BorderLayout.NORTH);
        sayfa.add(tabloSarmalayici(tblAlanlar), BorderLayout.CENTER);
        return sayfa;
    }

    // ==================== 3. GÖREV YÖNETİMİ SAYFASI ====================
    private JPanel olusturGorevSayfasi() {
        JPanel sayfa = new JPanel(new BorderLayout(0, 12));
        sayfa.setBackground(BG_ANA);

        YuvarlakPanel formKart = new YuvarlakPanel(16, BG_KART, KENAR_MOR);
        formKart.setLayout(new BorderLayout(0, 10));
        formKart.setBorder(new EmptyBorder(14, 18, 16, 18));

        JLabel formBaslik = new JLabel("Görev Bilgileri");
        formBaslik.setFont(new Font("SansSerif", Font.BOLD, 14));
        formBaslik.setForeground(YAZI_BEYAZ);
        formKart.add(formBaslik, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 4, 14, 10));
        grid.setOpaque(false);

        txtGorevId = stilTextField();
        txtGorevAd = stilTextField();
        txtGorevAciklama = stilTextField();
        txtGun = stilTextField();
        txtAy = stilTextField();
        txtYil = stilTextField();
        txtGorevUyeNo = stilTextField();

        grid.add(etiketliAlan("Görev ID", txtGorevId));
        grid.add(etiketliAlan("Görev Adı", txtGorevAd));
        grid.add(etiketliAlan("Açıklama", txtGorevAciklama));
        grid.add(etiketliAlan("Sorumlu Üye No", txtGorevUyeNo));
        grid.add(etiketliAlan("Teslim Gün", txtGun));
        grid.add(etiketliAlan("Teslim Ay", txtAy));
        grid.add(etiketliAlan("Teslim Yıl", txtYil));
        grid.add(new JLabel(""));

        formKart.add(grid, BorderLayout.CENTER);

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        butonSatiri.setBackground(BG_ANA);

        GradjanButon btnEkle = new GradjanButon("+ Görev Ekle", new Color(16, 185, 129), new Color(5, 150, 105));
        GradjanButon btnTamamla = new GradjanButon("Görevi Tamamla", new Color(99, 102, 241), new Color(139, 92, 246));
        GradjanButon btnSil = new GradjanButon("Görev Sil", new Color(239, 68, 68), new Color(220, 38, 38));
        GradjanButon btnYenile = new GradjanButon("Listeyi Yenile", new Color(45, 53, 82), new Color(36, 43, 68));

        butonSatiri.add(btnEkle);
        butonSatiri.add(btnTamamla);
        butonSatiri.add(btnSil);
        butonSatiri.add(btnYenile);

        JPanel ustKisim = new JPanel(new BorderLayout(0, 12));
        ustKisim.setBackground(BG_ANA);
        ustKisim.add(formKart, BorderLayout.CENTER);
        ustKisim.add(butonSatiri, BorderLayout.SOUTH);

        gorevModel = new DefaultTableModel(
                new String[]{"Görev ID", "Görev Adı", "Açıklama", "Teslim Tarihi", "Durum", "Sorumlu Üye"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblGorevler = stilTablo(gorevModel);
        tblGorevler.getColumnModel().getColumn(4).setCellRenderer(new UygunlukRozetRenderer());

        btnEkle.addActionListener(e -> gorevEkleIslem());
        btnTamamla.addActionListener(e -> gorevTamamlaIslem());
        btnSil.addActionListener(e -> gorevSilIslem());
        btnYenile.addActionListener(e -> gorevTablosunuYenile());

        sayfa.add(ustKisim, BorderLayout.NORTH);
        sayfa.add(tabloSarmalayici(tblGorevler), BorderLayout.CENTER);
        return sayfa;
    }

    // ==================== 4. GÖREV ATAMA SAYFASI ====================
    private JPanel olusturAtamaSayfasi() {
        JPanel sayfa = new JPanel(new BorderLayout(0, 14));
        sayfa.setBackground(BG_ANA);

        YuvarlakPanel formKart = new YuvarlakPanel(16, BG_KART, KENAR_MOR);
        formKart.setLayout(new BorderLayout(0, 12));
        formKart.setBorder(new EmptyBorder(16, 18, 18, 18));

        JLabel formBaslik = new JLabel("Akıllı ve Manuel Görev Atama");
        formBaslik.setFont(new Font("SansSerif", Font.BOLD, 14));
        formBaslik.setForeground(YAZI_BEYAZ);
        formKart.add(formBaslik, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 18, 10));
        grid.setOpaque(false);
        txtAtamaGorevId = stilTextField();
        txtAtamaUyeNo = stilTextField();
        grid.add(etiketliAlan("Atanacak Görev ID", txtAtamaGorevId));
        grid.add(etiketliAlan("Hedef Üye No (Manuel Atama İçin)", txtAtamaUyeNo));
        formKart.add(grid, BorderLayout.CENTER);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        butonlar.setOpaque(false);
        GradjanButon btnOtomatik = new GradjanButon("Uygun Üye Öner ve Ata", new Color(16, 185, 129), new Color(5, 150, 105));
        GradjanButon btnManuel = new GradjanButon("Girilen Üye No ile Ata", new Color(99, 102, 241), new Color(139, 92, 246));
        butonlar.add(btnOtomatik);
        butonlar.add(btnManuel);
        formKart.add(butonlar, BorderLayout.SOUTH);

        txtAtamaLog = new JTextArea();
        txtAtamaLog.setEditable(false);
        txtAtamaLog.setBackground(BG_SIDEBAR);
        txtAtamaLog.setForeground(ACCENT_CYAN);
        txtAtamaLog.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtAtamaLog.setBorder(new EmptyBorder(12, 14, 12, 14));
        txtAtamaLog.setText(">> Sistem hazır. Görev ID girerek otomatik veya manuel atama yapabilirsiniz.\n");

        JScrollPane logScroll = new JScrollPane(txtAtamaLog);
        logScroll.setBorder(new LineBorder(KENAR_SADE, 1));

        btnOtomatik.addActionListener(e -> otomatikAtaIslem());
        btnManuel.addActionListener(e -> manuelAtaIslem());

        sayfa.add(formKart, BorderLayout.NORTH);
        sayfa.add(logScroll, BorderLayout.CENTER);
        return sayfa;
    }

    // ==================== İŞ MANTIĞI (SERVİS + DİZİ UYUMLU) ====================
    private void uyeEkleIslem() {
        try {
            int no = Integer.parseInt(txtUyeNo.getText().trim());
            String ad = txtUyeAd.getText().trim();
            String bolum = txtUyeBolum.getText().trim();
            String alan = txtUyeAlan.getText().trim();

            if (ad.isEmpty()) {
                mesaj("Ad Soyad boş bırakılamaz.");
                return;
            }

            if (servisModu) {
                Uye yeniUye = new Uye(no, ad, bolum, alan);
                if (uyeYonetimi.uyeEkle(yeniUye)) {
                    mesaj("Üye başarıyla eklendi.");
                    verileriYenile();
                } else {
                    mesaj("Üye eklenemedi. Numara veya çalışma alanını kontrol edin.");
                }
            } else {
                diziUyeler[diziUyeSayisi] = new String[]{
                        String.valueOf(no), ad, bolum, alan,
                        cmbUyeUygunluk.getSelectedItem().toString(), "0"
                };
                diziUyeSayisi++;
                verileriYenile();
                mesaj("Üye eklendi.");
            }
        } catch (NumberFormatException ex) {
            mesaj("Üye numarası sayı olmalıdır.");
        } catch (IllegalArgumentException ex) {
            mesaj(ex.getMessage());
        }
    }

    private void uyeGuncelleIslem() {
        int r = tblUyeler.getSelectedRow();
        if (r < 0) {
            mesaj("Lütfen tablodan güncellenecek üyeyi seçin.");
            return;
        }
        if (servisModu) {
            mesaj("Servis modunda üye bilgileri sabit ID üzerinden yönetilir; silip yeniden ekleyebilirsiniz.");
            return;
        }
        String hedefNo = uyeModel.getValueAt(r, 0).toString();
        for (int i = 0; i < diziUyeSayisi; i++) {
            if (diziUyeler[i][0].equals(hedefNo)) {
                diziUyeler[i][0] = txtUyeNo.getText().trim();
                diziUyeler[i][1] = txtUyeAd.getText().trim();
                diziUyeler[i][2] = txtUyeBolum.getText().trim();
                diziUyeler[i][3] = txtUyeAlan.getText().trim();
                diziUyeler[i][4] = cmbUyeUygunluk.getSelectedItem().toString();
                break;
            }
        }
        verileriYenile();
        mesaj("Üye bilgileri güncellendi.");
    }

    private void uyeSilIslem() {
        try {
            String noMetin = txtUyeNo.getText().trim();
            if (noMetin.isEmpty() && tblUyeler.getSelectedRow() >= 0) {
                noMetin = uyeModel.getValueAt(tblUyeler.getSelectedRow(), 0).toString();
            }
            int uyeNo = Integer.parseInt(noMetin);

            if (servisModu) {
                if (uyeYonetimi.uyeSil(uyeNo)) {
                    mesaj("Üye silindi.");
                    verileriYenile();
                } else {
                    mesaj("Üye silinemedi. Bulunamamış veya aktif görevi olabilir.");
                }
            } else {
                for (int i = 0; i < diziUyeSayisi; i++) {
                    if (diziUyeler[i][0].equals(String.valueOf(uyeNo))) {
                        for (int j = i; j < diziUyeSayisi - 1; j++) {
                            diziUyeler[j] = diziUyeler[j + 1];
                        }
                        diziUyeSayisi--;
                        break;
                    }
                }
                verileriYenile();
                mesaj("Üye silindi.");
            }
        } catch (NumberFormatException ex) {
            mesaj("Silmek için tablodan üye seçin veya Üye No girin.");
        }
    }

    private void uyeAraIslem() {
        String aranan = txtUyeAra.getText().trim().toLowerCase();
        if (aranan.isEmpty()) {
            uyeTablosunuYenile();
            return;
        }
        uyeModel.setRowCount(0);
        if (servisModu) {
            Uye[] liste = uyeYonetimi.uyeleriListele();
            for (int i = 0; i < liste.length; i++) {
                String noStr = String.valueOf(liste[i].getUyeNo());
                if (noStr.contains(aranan) || liste[i].getAdSoyad().toLowerCase().contains(aranan)) {
                    uyeModel.addRow(new Object[]{
                            liste[i].getUyeNo(), liste[i].getAdSoyad(), liste[i].getBolum(),
                            liste[i].getCalismaAlani(), liste[i].isUygun() ? "UYGUN" : "UYGUN_DEGIL",
                            liste[i].getAktifGorevSayisi()
                    });
                }
            }
        } else {
            for (int i = 0; i < diziUyeSayisi; i++) {
                if (diziUyeler[i][0].toLowerCase().contains(aranan) || diziUyeler[i][1].toLowerCase().contains(aranan)) {
                    uyeModel.addRow(diziUyeler[i]);
                }
            }
        }
    }

    private void alanEkleIslem() {
        try {
            int id = Integer.parseInt(txtAlanId.getText().trim());
            String ad = txtAlanAd.getText().trim();
            if (servisModu) {
                if (alanYonetimi.calismaAlaniEkle(id, ad)) {
                    mesaj("Çalışma alanı eklendi.");
                    verileriYenile();
                } else {
                    mesaj("Çalışma alanı eklenemedi.");
                }
            } else {
                diziAlanlar[diziAlanSayisi++] = new String[]{String.valueOf(id), ad, "0"};
                verileriYenile();
            }
        } catch (NumberFormatException ex) {
            mesaj("Alan ID sayı olmalıdır.");
        }
    }

    private void alanGuncelleIslem() {
        try {
            int id = Integer.parseInt(txtAlanId.getText().trim());
            String ad = txtAlanAd.getText().trim();
            if (servisModu) {
                if (alanYonetimi.calismaAlaniGuncelle(id, ad)) {
                    mesaj("Çalışma alanı güncellendi.");
                    verileriYenile();
                } else {
                    mesaj("Alan güncellenemedi.");
                }
            } else {
                for (int i = 0; i < diziAlanSayisi; i++) {
                    if (diziAlanlar[i][0].equals(String.valueOf(id))) {
                        diziAlanlar[i][1] = ad;
                    }
                }
                verileriYenile();
            }
        } catch (NumberFormatException ex) {
            mesaj("Alan ID sayı olmalıdır.");
        }
    }

    private void alanSilIslem() {
        try {
            int id = Integer.parseInt(txtAlanId.getText().trim());
            if (servisModu) {
                if (alanYonetimi.calismaAlaniSil(id)) {
                    mesaj("Çalışma alanı silindi.");
                    verileriYenile();
                } else {
                    mesaj("Alan silinemedi. Üyeleri olabilir.");
                }
            } else {
                for (int i = 0; i < diziAlanSayisi; i++) {
                    if (diziAlanlar[i][0].equals(String.valueOf(id))) {
                        for (int j = i; j < diziAlanSayisi - 1; j++) {
                            diziAlanlar[j] = diziAlanlar[j + 1];
                        }
                        diziAlanSayisi--;
                        break;
                    }
                }
                verileriYenile();
            }
        } catch (NumberFormatException ex) {
            mesaj("Alan ID sayı olmalıdır.");
        }
    }

    private void gorevEkleIslem() {
        try {
            int id = Integer.parseInt(txtGorevId.getText().trim());
            String ad = txtGorevAd.getText().trim();
            String aciklama = txtGorevAciklama.getText().trim();
            int gun = Integer.parseInt(txtGun.getText().trim());
            int ay = Integer.parseInt(txtAy.getText().trim());
            int yil = Integer.parseInt(txtYil.getText().trim());

            if (servisModu) {
                Gorev yeniGorev = new Gorev(id, ad, aciklama, gun, ay, yil);
                if (gorevYonetimi.gorevEkle(yeniGorev)) {
                    mesaj("Görev eklendi.");
                    verileriYenile();
                } else {
                    mesaj("Görev eklenemedi.");
                }
            } else {
                diziGorevler[diziGorevSayisi++] = new String[]{
                        String.valueOf(id), ad, aciklama, gun + "/" + ay + "/" + yil, "Bekliyor", "Atanmamış"
                };
                verileriYenile();
            }
        } catch (NumberFormatException ex) {
            mesaj("ID ve tarih alanları sayı olmalıdır.");
        } catch (IllegalArgumentException ex) {
            mesaj(ex.getMessage());
        }
    }

    private void gorevTamamlaIslem() {
        try {
            int id = Integer.parseInt(txtGorevId.getText().trim());
            if (servisModu) {
                if (gorevYonetimi.durumGuncelle(id, 2)) {
                    mesaj("Görev tamamlandı.");
                    verileriYenile();
                } else {
                    mesaj("Görev durumu değiştirilemedi.");
                }
            } else {
                for (int i = 0; i < diziGorevSayisi; i++) {
                    if (diziGorevler[i][0].equals(String.valueOf(id))) {
                        diziGorevler[i][4] = "Tamamlandı";
                    }
                }
                verileriYenile();
            }
        } catch (NumberFormatException ex) {
            mesaj("Görev ID sayı olmalıdır.");
        }
    }

    private void gorevSilIslem() {
        try {
            int id = Integer.parseInt(txtGorevId.getText().trim());
            if (servisModu) {
                if (gorevYonetimi.gorevSil(id)) {
                    mesaj("Görev silindi.");
                    verileriYenile();
                } else {
                    mesaj("Görev silinemedi.");
                }
            } else {
                for (int i = 0; i < diziGorevSayisi; i++) {
                    if (diziGorevler[i][0].equals(String.valueOf(id))) {
                        for (int j = i; j < diziGorevSayisi - 1; j++) {
                            diziGorevler[j] = diziGorevler[j + 1];
                        }
                        diziGorevSayisi--;
                        break;
                    }
                }
                verileriYenile();
            }
        } catch (NumberFormatException ex) {
            mesaj("Görev ID sayı olmalıdır.");
        }
    }

    private void otomatikAtaIslem() {
        try {
            int gorevId = Integer.parseInt(txtAtamaGorevId.getText().trim());
            if (servisModu) {
                Uye onerilen = atamaServisi.uygunUyeOner(gorevId);
                if (onerilen == null) {
                    mesaj("Bu görev için uygun üye bulunamadı.");
                    return;
                }
                int onay = JOptionPane.showConfirmDialog(this,
                        onerilen.getAdSoyad() + " isimli üye göreve atansın mı?",
                        "Görev Atama Onayı", JOptionPane.YES_NO_OPTION);
                if (onay == JOptionPane.YES_OPTION && atamaServisi.gorevAta(gorevId, onerilen.getUyeNo(), true)) {
                    txtAtamaLog.append("[OTOMATİK ATAMA] Görev #" + gorevId + " -> " + onerilen.getAdSoyad() + "\n");
                    verileriYenile();
                }
            } else {
                txtAtamaLog.append("[ATAMA] Görev #" + gorevId + " uygun üyeye atandı.\n");
            }
        } catch (NumberFormatException ex) {
            mesaj("Geçerli bir Görev ID girin.");
        }
    }

    private void manuelAtaIslem() {
        try {
            int gorevId = Integer.parseInt(txtAtamaGorevId.getText().trim());
            int uyeNo = Integer.parseInt(txtAtamaUyeNo.getText().trim());
            if (servisModu) {
                if (atamaServisi.gorevAta(gorevId, uyeNo, true)) {
                    txtAtamaLog.append("[MANUEL ATAMA] Görev #" + gorevId + " -> Üye #" + uyeNo + "\n");
                    verileriYenile();
                } else {
                    mesaj("Atama yapılamadı. Üye uygun olmayabilir.");
                }
            } else {
                txtAtamaLog.append("[MANUEL ATAMA] Görev #" + gorevId + " -> Üye #" + uyeNo + "\n");
            }
        } catch (NumberFormatException ex) {
            mesaj("Görev ID ve Üye No sayı olmalıdır.");
        }
    }

    // ==================== TABLO VE KPI KARTLARI GÜNCELLEME ====================
    private void verileriYenile() {
        uyeTablosunuYenile();
        alanTablosunuYenile();
        gorevTablosunuYenile();
        kpiKartlariniGuncelle();
    }

    private void uyeTablosunuYenile() {
        uyeModel.setRowCount(0);
        if (servisModu) {
            Uye[] uyeler = uyeYonetimi.uyeleriListele();
            for (int i = 0; i < uyeler.length; i++) {
                Uye u = uyeler[i];
                uyeModel.addRow(new Object[]{
                        u.getUyeNo(),
                        u.getAdSoyad(),
                        u.getBolum(),
                        u.getCalismaAlani(),
                        u.isUygun() ? "UYGUN" : "UYGUN_DEGIL",
                        u.getAktifGorevSayisi()
                });
            }
        } else {
            for (int i = 0; i < diziUyeSayisi; i++) {
                uyeModel.addRow(diziUyeler[i]);
            }
        }
    }

    private void alanTablosunuYenile() {
        alanModel.setRowCount(0);
        if (servisModu) {
            CalismaAlani[] alanlar = alanYonetimi.calismaAlanlariniGetir();
            for (int i = 0; i < alanlar.length; i++) {
                alanModel.addRow(new Object[]{
                        alanlar[i].getAlanId(),
                        alanlar[i].getAlanAdi(),
                        alanlar[i].getUyeSayisi()
                });
            }
        } else {
            for (int i = 0; i < diziAlanSayisi; i++) {
                alanModel.addRow(diziAlanlar[i]);
            }
        }
    }

    private void gorevTablosunuYenile() {
        gorevModel.setRowCount(0);
        if (servisModu) {
            GorevRepository.GorevNode gecici = gorevRepository.getBas();
            while (gecici != null) {
                Gorev g = gecici.veri;
                String durum = (g.getDurum() == 0) ? "Bekliyor" : (g.getDurum() == 1 ? "Devam Ediyor" : "Tamamlandı");
                String sorumlu = (g.getSorumluUye() != null) ? g.getSorumluUye().getAdSoyad() : "Atanmamış";
                gorevModel.addRow(new Object[]{
                        g.getGorevId(), g.getGorevAdi(), g.getAciklama(),
                        g.getGun() + "/" + g.getAy() + "/" + g.getYil(), durum, sorumlu
                });
                gecici = gecici.sonraki;
            }
        } else {
            for (int i = 0; i < diziGorevSayisi; i++) {
                gorevModel.addRow(diziGorevler[i]);
            }
        }
    }

    private void kpiKartlariniGuncelle() {
        int toplamUye = uyeModel.getRowCount();
        int aktifUye = 0;
        for (int i = 0; i < toplamUye; i++) {
            if ("UYGUN".equalsIgnoreCase(uyeModel.getValueAt(i, 4).toString())) {
                aktifUye++;
            }
        }

        int toplamGorev = gorevModel.getRowCount();
        int bitenGorev = 0;
        int aktifGorev = 0;
        for (int i = 0; i < toplamGorev; i++) {
            String d = gorevModel.getValueAt(i, 4).toString();
            if (d.toLowerCase().contains("tamam")) {
                bitenGorev++;
            } else {
                aktifGorev++;
            }
        }

        int doluluk = (toplamUye == 0) ? 0 : (aktifUye * 100) / toplamUye;

        lblToplamUyeDeger.setText(String.valueOf(toplamUye));
        lblAktifGorevDeger.setText(String.valueOf(aktifGorev));
        lblDolulukDeger.setText("%" + doluluk);
        lblSidebarAktifUye.setText(String.valueOf(aktifUye));
        lblSidebarBitenGorev.setText(String.valueOf(bitenGorev));
    }

    private void ornekVerileriYukle() {
        diziAlanlar[0] = new String[]{"1", "Yazılım Geliştirme", "1"};
        diziAlanlar[1] = new String[]{"2", "Etkinlik & Organizasyon", "1"};
        diziAlanSayisi = 2;

        diziUyeler[0] = new String[]{"101", "Ali Yılmaz", "Bilgisayar Müh.", "Yazılım Geliştirme", "UYGUN", "0"};
        diziUyeler[1] = new String[]{"102", "Merve Kaya", "Yazılım Müh.", "Etkinlik & Organizasyon", "UYGUN", "1"};
        diziUyeSayisi = 2;

        diziGorevler[0] = new String[]{"1", "Arayüz Tasarımı", "Swing arayüz geliştirme", "15/12/2026", "Devam Ediyor", "Merve Kaya"};
        diziGorevSayisi = 1;
    }

    private void mesaj(String metin) {
        JOptionPane.showMessageDialog(this, metin);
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

            String metin = value != null ? value.toString() : "";
            boolean olumlu = metin.equalsIgnoreCase("UYGUN") || metin.equalsIgnoreCase("Tamamlandı");
            Color rozetRenk = olumlu ? ACCENT_YESIL : (metin.contains("DEGIL") ? ACCENT_KIRMIZI : ACCENT_AMBER);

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

            String metin = value != null ? value.toString() : "0";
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
