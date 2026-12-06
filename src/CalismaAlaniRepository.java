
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

        if (idIleBul(alan.getAlanId()) != null) {
            return false;
        }

        if (adaGoreBul(alan.getAlanAdi()) != null) {
            return false;
        }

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

    // İsim ile çalışma alanı arama
    public CalismaAlani adaGoreBul(String alanAdi) {

        if (metinBosMu(alanAdi)) {
            return null;
        }

        for (int i = 0; i < elemanSayisi; i++) {

            if (metinEsitMiIgnoreCase(
                    alanlar[i].getAlanAdi(), alanAdi)) {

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

        // Başka bir çalışma alanında aynı isim var mı?
        CalismaAlani ayniAd = adaGoreBul(yeniAd);

        if (ayniAd != null && ayniAd != bulunan) {
            return false;
        }

        // Üyesi olan çalışma alanının adı değiştirilemez.
        if (bulunan.getUyeSayisi() > 0 &&
            !metinEsitMiIgnoreCase(
                bulunan.getAlanAdi(), yeniAd)) {

            return false;
        }

        bulunan.setAlanAdi(yeniAd);

        return true;
    }

    // İçerisinde üye olmayan çalışma alanını silme
    public boolean bosAlanSil(int alanId) {

        for (int i = 0; i < elemanSayisi; i++) {

            if (alanlar[i].getAlanId() == alanId) {

                if (alanlar[i].getUyeSayisi() > 0) {
                    return false;
                }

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

        CalismaAlani[] liste =
                new CalismaAlani[elemanSayisi];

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

    // Metnin boş olup olmadığını kontrol et
    private boolean metinBosMu(String metin) {

        if (metin == null || metin.length() == 0) {
            return true;
        }

        for (int i = 0; i < metin.length(); i++) {

            char c = metin.charAt(i);

            if (c != ' ' && c != '\t' &&
                c != '\n' && c != '\r') {

                return false;
            }
        }

        return true;
    }

    // İki metni büyük-küçük harf duyarsız karşılaştır
    private boolean metinEsitMiIgnoreCase(
            String s1, String s2) {

        if (s1 == null || s2 == null) {
            return false;
        }

        if (s1.length() != s2.length()) {
            return false;
        }

        for (int i = 0; i < s1.length(); i++) {

            if (kucukHarfeCevir(s1.charAt(i)) !=
                kucukHarfeCevir(s2.charAt(i))) {

                return false;
            }
        }

        return true;
    }

    // Türkçe karakterleri küçük harfe çevir
    private char kucukHarfeCevir(char c) {

        if (c == 'İ') return 'i';
        if (c == 'I') return 'ı';
        if (c == 'Ç') return 'ç';
        if (c == 'Ğ') return 'ğ';
        if (c == 'Ö') return 'ö';
        if (c == 'Ş') return 'ş';
        if (c == 'Ü') return 'ü';

        if (c >= 'A' && c <= 'Z') {
            return (char) (c + 32);
        }

        return c;
    }
}


