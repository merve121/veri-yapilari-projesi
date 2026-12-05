public class Uye {
    private int uyeNo;
    private String adSoyad;
    private String bolum;
    private String calismaAlani;
    private UygunlukDurumu uygunlukDurumu;
    private int aktifGorevSayisi;

    public Uye(int uyeNo, String adSoyad) {
        this.uyeNo = uyeNo;
        this.adSoyad = adSoyad;
        this.bolum = "Belirtilmedi";
        this.calismaAlani = "Belirtilmedi";
        this.uygunlukDurumu = UygunlukDurumu.UYGUN;
        this.aktifGorevSayisi = 0;
    }

    public Uye(int uyeNo, String adSoyad, String bolum, String calismaAlani) {
        this.uyeNo = uyeNo;
        this.adSoyad = adSoyad;
        this.bolum = bolum;
        this.calismaAlani = calismaAlani;
        this.uygunlukDurumu = UygunlukDurumu.UYGUN;
        this.aktifGorevSayisi = 0;
    }

    public int getUyeNo() {
        return uyeNo;
    }

    public void setUyeNo(int uyeNo) {
        this.uyeNo = uyeNo;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }

    public String getBolum() {
        return bolum;
    }

    public void setBolum(String bolum) {
        this.bolum = bolum;
    }

    public String getCalismaAlani() {
        return calismaAlani;
    }

    public void setCalismaAlani(String calismaAlani) {
        this.calismaAlani = calismaAlani;
    }

    public UygunlukDurumu getUygunlukDurumu() {
        return uygunlukDurumu;
    }

    public void setUygunlukDurumu(UygunlukDurumu uygunlukDurumu) {
        this.uygunlukDurumu = uygunlukDurumu;
    }

    public boolean isUygun() {
        return this.uygunlukDurumu == UygunlukDurumu.UYGUN;
    }

    public int getAktifGorevSayisi() {
        return aktifGorevSayisi;
    }

    public void setAktifGorevSayisi(int aktifGorevSayisi) {
        if (aktifGorevSayisi >= 0) {
            this.aktifGorevSayisi = aktifGorevSayisi;
        }
    }

    // Görev atama modülü (Deniz) için görev sayacı metotları
    public void gorevArttir() {
        this.aktifGorevSayisi++;
    }

    public void gorevAzalt() {
        if (this.aktifGorevSayisi > 0) {
            this.aktifGorevSayisi--;
        }
    }

    public void aktifGorevArtir() {
        gorevArttir();
    }

    public void aktifGorevAzalt() {
        gorevAzalt();
    }

    @Override
    public String toString() {
        String durumMetni = (uygunlukDurumu == UygunlukDurumu.UYGUN) ? "Uygun" : "Uygun Değil";
        return "Üye No: " + uyeNo
                + " | Ad Soyad: " + adSoyad
                + " | Bölüm: " + bolum
                + " | Çalışma Alanı: " + calismaAlani
                + " | Aktif Görev: " + aktifGorevSayisi
                + " | Durum: " + durumMetni;
    }
}
