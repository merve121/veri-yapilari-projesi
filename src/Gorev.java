public class Gorev {

    private int gorevId;
    private String gorevAdi;
    private String aciklama;

    private int gun;
    private int ay;
    private int yil;

    // 0 = Bekliyor
    // 1 = Devam ediyor
    // 2 = Tamamlandı
    private int durum;

    // Bir görevde en fazla 3 sorumlu üye olabilir
    public static final int MAKS_SORUMLU = 3;

    private Uye[] sorumlular;
    private int sorumluSayisi;

    // Constructor
    public Gorev(int gorevId, String gorevAdi,
                 String aciklama, int gun,
                 int ay, int yil) {

        if (gorevId <= 0) {
            throw new IllegalArgumentException("Görev ID pozitif bir sayı olmalıdır.");
        }

        if (metinBosMu(gorevAdi)) {
            throw new IllegalArgumentException("Görev adı boş olamaz.");
        }

        if (metinBosMu(aciklama)) {
            throw new IllegalArgumentException("Görev açıklaması boş olamaz.");
        }

        if (!tarihGecerliMi(gun, ay, yil)) {
            throw new IllegalArgumentException("Teslim tarihi geçersiz.");
        }

        this.gorevId = gorevId;
        this.gorevAdi = gorevAdi;
        this.aciklama = aciklama;

        this.gun = gun;
        this.ay = ay;
        this.yil = yil;

        this.durum = 0;
        this.sorumlular = new Uye[MAKS_SORUMLU];
        this.sorumluSayisi = 0;
    }

    public int getGorevId() {
        return gorevId;
    }

    public String getGorevAdi() {
        return gorevAdi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public int getGun() {
        return gun;
    }

    public int getAy() {
        return ay;
    }

    public int getYil() {
        return yil;
    }

    public int getDurum() {
        return durum;
    }

    public int getSorumluSayisi() {
        return sorumluSayisi;
    }

    // Sorumlu üyeleri dizi olarak döndürür
    public Uye[] getSorumlular() {

        Uye[] sonuc = new Uye[sorumluSayisi];

        for (int i = 0; i < sorumluSayisi; i++) {
            sonuc[i] = sorumlular[i];
        }

        return sonuc;
    }

    // Üyenin sorumlular dizisindeki yeri, yoksa -1
    private int sorumluIndeksi(Uye uye) {

        for (int i = 0; i < sorumluSayisi; i++) {
            if (sorumlular[i] == uye) {
                return i;
            }
        }

        return -1;
    }

    // Üye bu görevin sorumlularından biri mi?
    public boolean sorumluMu(Uye uye) {
        return sorumluIndeksi(uye) != -1;
    }

    // Göreve sorumlu ekler. Yer yoksa veya üye zaten ekliyse false döner
    public boolean sorumluEkle(Uye uye) {

        if (uye == null || sorumluSayisi == MAKS_SORUMLU ||
            sorumluMu(uye)) {

            return false;
        }

        sorumlular[sorumluSayisi] = uye;
        sorumluSayisi++;

        return true;
    }

    // Üyeyi sorumlulardan çıkarır, sağdakileri sola kaydırır
    public boolean sorumluCikar(Uye uye) {

        int indeks = sorumluIndeksi(uye);

        if (indeks == -1) {
            return false;
        }

        for (int i = indeks; i < sorumluSayisi - 1; i++) {
            sorumlular[i] = sorumlular[i + 1];
        }

        sorumlular[sorumluSayisi - 1] = null;
        sorumluSayisi--;

        return true;
    }

    // Görev bilgilerini günceller, bilgiler geçersizse false döner
    public boolean gorevBilgileriniGuncelle(
            String yeniAd,
            String yeniAciklama,
            int yeniGun,
            int yeniAy,
            int yeniYil) {

        if (metinBosMu(yeniAd) ||
            metinBosMu(yeniAciklama) ||
            !tarihGecerliMi(yeniGun, yeniAy, yeniYil)) {

            return false;
        }

        this.gorevAdi = yeniAd;
        this.aciklama = yeniAciklama;

        this.gun = yeniGun;
        this.ay = yeniAy;
        this.yil = yeniYil;

        return true;
    }

    // Görev durumunu değiştirir
    public void durumDegistir(int yeniDurum) {

        if (yeniDurum >= 0 && yeniDurum <= 2) {
            this.durum = yeniDurum;
        }
    }

    // Boş metin kontrolü
    private static boolean metinBosMu(String metin) {

        if (metin == null) {
            return true;
        }

        for (int i = 0; i < metin.length(); i++) {

            char karakter = metin.charAt(i);

            if (karakter != ' ' &&
                karakter != '\t' &&
                karakter != '\n' &&
                karakter != '\r') {

                return false;
            }
        }

        return true;
    }

    // Tarih kontrolü
    private static boolean tarihGecerliMi(
            int gun, int ay, int yil) {

        if (yil < 1 || ay < 1 || ay > 12 || gun < 1) {
            return false;
        }

        int[] ayGunleri = {
            31, 28, 31, 30, 31, 30,
            31, 31, 30, 31, 30, 31
        };

        // Artık yıl kontrolü
        if (yil % 400 == 0 ||
            (yil % 4 == 0 && yil % 100 != 0)) {

            ayGunleri[1] = 29;
        }

        return gun <= ayGunleri[ay - 1];
    }

    // Görev bilgilerini ekrana yazdırır
    public void bilgileriYazdir() {

        System.out.println("Gorev ID: " + gorevId);
        System.out.println("Gorev Adi: " + gorevAdi);
        System.out.println("Aciklama: " + aciklama);

        System.out.println("Teslim Tarihi: "
                + gun + "/" + ay + "/" + yil);

        System.out.print("Gorev Durumu: ");

        if (durum == 0) {
            System.out.println("Bekliyor");
        }
        else if (durum == 1) {
            System.out.println("Devam Ediyor");
        }
        else if (durum == 2) {
            System.out.println("Tamamlandi");
        }
    }
}
