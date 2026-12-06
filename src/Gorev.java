public class Gorev {

    // Görevin benzersiz numarası
    private int gorevId;

    // Görevin adı
    private String gorevAdi;

    // Görevin açıklaması
    private String aciklama;

    // Teslim tarihi
    private int gun;
    private int ay;
    private int yil;

    // Görev durumları:
    // 0 = Bekliyor
    // 1 = Devam ediyor
    // 2 = Tamamlandı
    private int durum;

    // Görevden sorumlu üye
    private Uye sorumluUye;


    // Constructor
    // Yeni görev oluşturulurken çalışır
    public Gorev(int gorevId, String gorevAdi,
                 String aciklama, int gun,
                 int ay, int yil) {

        this.gorevId = gorevId;
        this.gorevAdi = gorevAdi;
        this.aciklama = aciklama;

        this.gun = gun;
        this.ay = ay;
        this.yil = yil;

        // Her yeni görev başlangıçta bekliyor
        this.durum = 0;

        // Başlangıçta görev henüz kimseye atanmamış
        this.sorumluUye = null;
    }


    // Görev numarasını getirir
    public int getGorevId() {
        return gorevId;
    }


    // Görev adını getirir
    public String getGorevAdi() {
        return gorevAdi;
    }


    // Görev açıklamasını getirir
    public String getAciklama() {
        return aciklama;
    }


    // Teslim gününü getirir
    public int getGun() {
        return gun;
    }


    // Teslim ayını getirir
    public int getAy() {
        return ay;
    }


    // Teslim yılını getirir
    public int getYil() {
        return yil;
    }


    // Görev durumunu getirir
    public int getDurum() {
        return durum;
    }


    // Görevin sorumlu üyesini getirir
    public Uye getSorumluUye() {
        return sorumluUye;
    }


    // Göreve sorumlu üye atar
    public void setSorumluUye(Uye sorumluUye) {
        this.sorumluUye = sorumluUye;
    }


    // Görev bilgilerini günceller
    public void gorevBilgileriniGuncelle(
            String yeniAd,
            String yeniAciklama,
            int yeniGun,
            int yeniAy,
            int yeniYil) {

        this.gorevAdi = yeniAd;
        this.aciklama = yeniAciklama;

        this.gun = yeniGun;
        this.ay = yeniAy;
        this.yil = yeniYil;
    }


    // Görev durumunu değiştirir
    public void durumDegistir(int yeniDurum) {

        // Sadece 0, 1 ve 2 değerleri kabul edilir
        if (yeniDurum >= 0 && yeniDurum <= 2) {

            this.durum = yeniDurum;
        }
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

