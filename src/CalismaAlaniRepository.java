import java.util.ArrayList;
import java.util.List;

public class CalismaAlaniRepository {
    private List<CalismaAlani> kayitlar;

    public CalismaAlaniRepository() {
        this.kayitlar = new ArrayList<>();
    }

    public boolean ekle(CalismaAlani alan) {
        if (alan == null) {
            return false;
        }
        for (int i = 0; i < kayitlar.size(); i++) {
            if (kayitlar.get(i).getAlanId() == alan.getAlanId()) {
                return false;
            }
        }
        kayitlar.add(alan);
        return true;
    }

    public CalismaAlani idIleBul(int alanId) {
        for (int i = 0; i < kayitlar.size(); i++) {
            if (kayitlar.get(i).getAlanId() == alanId) {
                return kayitlar.get(i);
            }
        }
        return null;
    }

    public boolean adGuncelle(int alanId, String yeniAd) {
        if (yeniAd == null || yeniAd.trim().isEmpty()) {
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
        for (int i = 0; i < kayitlar.size(); i++) {
            if (kayitlar.get(i).getAlanId() == alanId) {
                kayitlar.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<CalismaAlani> tumunuGetir() {
        List<CalismaAlani> kopyaListe = new ArrayList<>();
        for (int i = 0; i < kayitlar.size(); i++) {
            kopyaListe.add(kayitlar.get(i));
        }
        return kopyaListe;
    }
}
    
