public class CalismaAlaniRepository {

    private CalismaAlani[] alanlar;
    private int elemanSayisi;

    public CalismaAlaniRepository() {
        alanlar = new CalismaAlani[100];
        elemanSayisi = 0;
    }

    // Çalışma alanı ekleme
    public boolean ekle(CalismaAlani alan) {

        if (alan == null) {
            return false;
        }

        if (elemanSayisi >= alanlar.length) {
            return false;
        }

        // Aynı ID var mı kontrol eder
        for (int i = 0; i < elemanSayisi; i++) {

            if (alanlar[i].getAlanId() == alan.getAlanId()) {
                return false;
            }
        }

        alanlar[elemanSayisi] = alan;
        elemanSayisi = elemanSayisi + 1;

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

        if (yeniAd == null || yeniAd.length() == 0) {
            return false;
        }

        for (int i = 0; i < elemanSayisi; i++) {

            if (alanlar[i].getAlanId() == alanId) {

                alanlar[i].setAlanAdi(yeniAd);
                return true;
            }
        }

        return false;
    }

    // Çalışma alanı silme
    public boolean bosAlanSil(int alanId) {

        for (int i = 0; i < elemanSayisi; i++) {

            if (alanlar[i].getAlanId() == alanId) {

                // İçerisinde üye varsa silinemez
                if (alanlar[i].getUyeSayisi() > 0) {
                    return false;
                }

                // Sağdaki elemanları sola kaydırır
                for (int j = i; j < elemanSayisi - 1; j++) {
                    alanlar[j] = alanlar[j + 1];
                }

                alanlar[elemanSayisi - 1] = null;
                elemanSayisi = elemanSayisi - 1;

                return true;
            }
        }

        return false;
    }

    // Kayıtlı çalışma alanlarını döndürür
    public CalismaAlani[] tumunuGetir() {

        CalismaAlani[] liste = new CalismaAlani[elemanSayisi];

        for (int i = 0; i < elemanSayisi; i++) {
            liste[i] = alanlar[i];
        }

        return liste;
    }

    public int getElemanSayisi() {
        return elemanSayisi;
    }
}


