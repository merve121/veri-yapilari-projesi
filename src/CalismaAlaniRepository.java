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
        for (CalismaAlani mevcut : alanlar) {
            if (mevcut.getAlanId() == alan.getAlanId()) {
                return false;
            }
        }
        alanlar.add(alan);
        return true;
    }

    public CalismaAlani idIleBul(int alanId) {
        for (CalismaAlani alan : alanlar) {
            if (alan.getAlanId() == alanId) {
                return alan;
            }
        }
        return null;
    }

    public boolean guncelle(int alanId, String yeniAd) {
        if (yeniAd == null || yeniAd.length() == 0) {
            return false;
        }
        for (CalismaAlani alan : alanlar) {
            if (alan.getAlanId() == alanId) {
                alan.setAlanAdi(yeniAd);
                return true;
            }
        }
        return false;
    }

    public boolean bosAlanSil(int alanId) {
        for (int i = 0; i < alanlar.size(); i++) {
            CalismaAlani alan = alanlar.get(i);
            if (alan.getAlanId() == alanId) {
                if (alan.getUyeSayisi() > 0) {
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
