import java.util.ArrayList;
import java.util.List;

public class CalismaAlaniRepository {
    private ArrayList<CalismaAlani> alanlar;

    public CalismaAlaniRepository() {
        this.alanlar = new ArrayList<>();
    }

    public boolean ekle(CalismaAlani alan) {
        if (alan == null) {
            return false;
        }
        for (int i = 0; i < alanlar.size(); i++) {
            if (alanlar.get(i).getAlanId() == alan.getAlanId()) {
                return false;
            }
        }
        alanlar.add(alan);
        return true;
    }

    public CalismaAlani idIleBul(int alanId) {
        for (int i = 0; i < alanlar.size(); i++) {
            if (alanlar.get(i).getAlanId() == alanId) {
                return alanlar.get(i);
            }
        }
        return null;
    }

    public boolean guncelle(int alanId, String yeniAd) {
        if (yeniAd == null || yeniAd.length() == 0) {
            return false;
        }
        for (int i = 0; i < alanlar.size(); i++) {
            if (alanlar.get(i).getAlanId() == alanId) {
                alanlar.get(i).setAlanAdi(yeniAd);
                return true;
            }
        }
        return false;
    }

    public boolean bosAlanSil(int alanId) {
        for (int i = 0; i < alanlar.size(); i++) {
            if (alanlar.get(i).getAlanId() == alanId) {
                if (alanlar.get(i).getUyeSayisi() > 0) {
                    return false;
                }
                alanlar.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<CalismaAlani> tumunuGetir() {
        return new ArrayList<>(alanlar);
    }
}
  
