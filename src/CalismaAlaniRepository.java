public class CalismaAlaniRepository {

    private CalismaAlani[] alanlar;
    private int elemanSayisi;

    public CalismaAlaniRepository() {
        alanlar = new CalismaAlani[10];
        elemanSayisi = 0;
    }

    // Yeni çalışma alanı ekleme
    public boolean ekle(CalismaAlani alan) {

        if (alan == null) {
            return false;
        }

        // Aynı ID daha önce eklenmiş mi?
        if (idIleBul(alan.getAlanId()) != null) {
            return false;
        }

        // Dizi doluysa kapasiteyi artır
        if (elemanSayisi == alanlar.length) {
            kapasiteArtir();
        }

        alanlar[elemanSayisi] = alan;
        elemanSayisi++;

        return true;
    }

    // ID ile çalışma alanı arama
    public CalismaAlani idIleBul(int alanId) {

        for (int i = 0; i < elemanSayisi; i++) {

            if (alanlar[i].getAlanId() == alanId) {
                return alanlar[i];
            }
        }

        return null;
    }

    // Çalışma alanı güncelleme
    public boolean guncelle(int alanId, String yeniAd) {

        if (metinBosMu(yeniAd)) {
            return false;
        }

        CalismaAlani bulunan = idIleBul(alanId);

        if (bulunan == null) {
            return false;
        }

        bulunan.setAlanAdi(yeniAd);

        return true;
    }

    // İçerisinde üye olmayan çalışma alanını silme
    public boolean bosAlanSil(int alanId) {

        for (int i = 0; i < elemanSayisi; i++) {

            if (alanlar[i].getAlanId() == alanId) {

                // İçerisinde üye varsa silinemez
                if (alanlar[i].getUyeSayisi() > 0) {
                    return false;
                }

                // Sağdaki elemanları sola kaydır
                for (int j = i; j < elemanSayisi - 1; j++) {
                    alanlar[j] = alanlar[j + 1];
                }

                alanlar[elemanSayisi - 1] = null;
                elemanSayisi--;

                return true;
            }
        }

        return false;
    }

    // Bütün çalışma alanlarını getir
    public CalismaAlani[] tumunuGetir() {

        CalismaAlani[] liste = new CalismaAlani[elemanSayisi];

        for (int i = 0; i < elemanSayisi; i++) {
            liste[i] = alanlar[i];
        }

        return liste;
    }

    // Çalışma alanı sayısını getir
    public int getElemanSayisi() {
        return elemanSayisi;
    }

    // Dizinin kapasitesini manuel artır
    private void kapasiteArtir() {

        CalismaAlani[] yeniDizi =
                new CalismaAlani[alanlar.length * 2];

        for (int i = 0; i < elemanSayisi; i++) {
            yeniDizi[i] = alanlar[i];
        }

        alanlar = yeniDizi;
    }

    // Metnin boş olup olmadığını manuel kontrol et
    private boolean metinBosMu(String metin) {

        if (metin == null || metin.length() == 0) {
            return true;
        }

        for (int i = 0; i < metin.length(); i++) {

            if (metin.charAt(i) != ' ') {
                return false;
            }
        }

        return true;
    }
}
