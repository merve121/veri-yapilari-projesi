import java.util.List;

public class CalismaAlaniYonetimi {
    private CalismaAlaniRepository repository;

    public CalismaAlaniYonetimi() {
        this.repository = new CalismaAlaniRepository();
    }

    public boolean calismaAlaniEkle(int alanId, String alanAdi) {
        if (alanAdi == null || alanAdi.length() == 0) {
            return false;
        }
        CalismaAlani yeniAlan = new CalismaAlani(alanId, alanAdi);
        return repository.ekle(yeniAlan);
    }

    public boolean calismaAlaniSil(int alanId) {
        return repository.bosAlanSil(alanId);
    }

    public boolean calismaAlaniGuncelle(int alanId, String yeniAd) {
        return repository.guncelle(alanId, yeniAd);
    }

    public void calismaAlanlariniListele() {
        List<CalismaAlani> liste = repository.tumunuGetir();
        if (liste.isEmpty()) {
            System.out.println("Listelenecek calisma alani yok.");
            return;
        }
        for (CalismaAlani alan : liste) {
            System.out.println(
                "ID: " + alan.getAlanId() +
                " | Ad: " + alan.getAlanAdi() +
                " | Uye Sayisi: " + alan.getUyeSayisi()
            );
        }
    }

    public CalismaAlani calismaAlaniAra(int alanId) {
        return repository.idIleBul(alanId);
    }
}

