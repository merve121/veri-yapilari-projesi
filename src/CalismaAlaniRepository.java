public class CalismaAlaniRepository {
    private CalismaAlani[] kayitlar;
    private int elemanSayisi;

    public CalismaAlaniRepository() {
        this.kayitlar = new CalismaAlani[100];
        this.elemanSayisi = 0;
    }

    public boolean ekle(CalismaAlani alan) {
        if (alan == null) {
            return false;
        }
        if (elemanSayisi >= kayitlar.length) {
            return false;
        }
        for (int i = 0; i < elemanSayisi; i++) {
            if (kayitlar[i].getAlanId() == alan.getAlanId()) {
                return false;
            }
        }
        kayitlar[elemanSayisi] = alan;
        elemanSayisi++;
        return true;
    }

    public CalismaAlani idIleBul(int alanId) {
        for (int i = 0; i < elemanSayisi; i++) {
            if (kayitlar[i].getAlanId() == alanId) {
                return kayitlar[i];
            }
        }
        return null;
    }

    public boolean adGuncelle(int alanId, String yeniAd) {
        if (yeniAd == null || yeniAd.equals("")) {
            return false;
        }
        CalismaAlani bulunan = idIleBul(alanId);
        if (bulunan != null) {
            bulunan.setAlanAdi(yeniAd);
            return true;
        }
        return false;
    }

    public boolean idIleSil(int alanId) {
        for (int i = 0; i < elemanSayisi; i++) {
            if (kayitlar[i].getAlanId() == alanId) {
                for (int j = i; j < elemanSayisi - 1; j++) {
                    kayitlar[j] = kayitlar[j + 1];
                }
                kayitlar[elemanSayisi - 1] = null;
                elemanSayisi--;
                return true;
            }
        }
        return false;
    }

    public CalismaAlani[] tumunuGetir() {
        CalismaAlani[] aktifKayitlar = new CalismaAlani[elemanSayisi];
        for (int i = 0; i < elemanSayisi; i++) {
            aktifKayitlar[i] = kayitlar[i];
        }
        return aktifKayitlar;
    }
}
   
