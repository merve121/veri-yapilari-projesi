public class Gorev {

    private int gorevId;
    private String gorevAdi;
    private String aciklama;
    private String teslimTarihi;
    private String durum;

    // Constructor
    public Gorev(int gorevId, String gorevAdi,
                 String aciklama, String teslimTarihi) {

        this.gorevId = gorevId;
        this.gorevAdi = gorevAdi;
        this.aciklama = aciklama;
        this.teslimTarihi = teslimTarihi;
        this.durum = "Bekliyor";
    }

    // Görev ID
    public int getGorevId() {
        return gorevId;
    }

    // Görev adı
    public String getGorevAdi() {
        return gorevAdi;
    }

    public void setGorevAdi(String gorevAdi) {
        if (gorevAdi != null && !gorevAdi.trim().isEmpty()) {
            this.gorevAdi = gorevAdi;
        }
    }

    // Açıklama
    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    // Teslim tarihi
    public String getTeslimTarihi() {
        return teslimTarihi;
    }

    public void setTeslimTarihi(String teslimTarihi) {
        this.teslimTarihi = teslimTarihi;
    }

    // Görev durumu
    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        if (durum.equals("Bekliyor") ||
            durum.equals("Devam Ediyor") ||
            durum.equals("Tamamlandı")) {

            this.durum = durum;
        }
    }

    // Görev bilgilerini ekrana yazdırma
    public void gorevBilgileriniGoster() {
        System.out.println("Görev ID: " + gorevId);
        System.out.println("Görev Adı: " + gorevAdi);
        System.out.println("Açıklama: " + aciklama);
        System.out.println("Teslim Tarihi: " + teslimTarihi);
        System.out.println("Durum: " + durum);
    }
}
