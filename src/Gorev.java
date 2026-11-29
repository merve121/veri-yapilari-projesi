
import java.time.LocalDate;

public class Gorev {

    // Görevin benzersiz numarası
    private int gorevId;

    // Görevin adı
    private String gorevAdi;

    // Görevin açıklaması
    private String aciklama;

    // Görevin teslim tarihi
    private LocalDate teslimTarihi;

    // Görevin mevcut durumu
    private String durum;


    // Görev oluşturmak için constructor
    public Gorev(int gorevId, String gorevAdi,
                 String aciklama, LocalDate teslimTarihi) {

        this.gorevId = gorevId;
        this.gorevAdi = gorevAdi;
        this.aciklama = aciklama;
        this.teslimTarihi = teslimTarihi;

        // Yeni oluşturulan görev başlangıçta bekliyor
        this.durum = "BEKLIYOR";
    }


    // Görev numarasını döndürür
    public int getGorevId() {
        return gorevId;
    }


    // Görev adını döndürür
    public String getGorevAdi() {
        return gorevAdi;
    }


    // Görev açıklamasını döndürür
    public String getAciklama() {
        return aciklama;
    }


    // Teslim tarihini döndürür
    public LocalDate getTeslimTarihi() {
        return teslimTarihi;
    }


    // Görev durumunu döndürür
    public String getDurum() {
        return durum;
    }


    // Görev bilgilerini günceller
    public void gorevBilgileriniGuncelle(
            String yeniAd,
            String yeniAciklama,
            LocalDate yeniTarih) {

        gorevAdi = yeniAd;
        aciklama = yeniAciklama;
        teslimTarihi = yeniTarih;
    }


    // Görevin durumunu değiştirir
    public void durumDegistir(String yeniDurum) {

        if (yeniDurum.equals("BEKLIYOR")
                || yeniDurum.equals("DEVAM_EDIYOR")
                || yeniDurum.equals("TAMAMLANDI")) {

            durum = yeniDurum;
        }
    }


    // Görev bilgilerini ekrana yazdırır
    public void bilgileriYazdir() {

        System.out.println("Görev ID: " + gorevId);
        System.out.println("Görev Adı: " + gorevAdi);
        System.out.println("Açıklama: " + aciklama);
        System.out.println("Teslim Tarihi: " + teslimTarihi);
        System.out.println("Durum: " + durum);
    }
}
