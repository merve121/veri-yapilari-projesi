
public class CalismaAlaniYonetimi {


public class CalismaAlaniYonetimi {


    private CalismaAlaniRepository repository;

    public CalismaAlaniYonetimi() {
        repository = new CalismaAlaniRepository();
    }

    // Çalışma alanı ekleme
    public boolean calismaAlaniEkle(int alanId, String alanAdi) {

        if (alanId <= 0 || alanAdi == null || alanAdi.length() == 0) {
            return false;
        }

        CalismaAlani yeniAlan =
                new CalismaAlani(alanId, alanAdi);

        return repository.ekle(yeniAlan);
    }

    // Çalışma alanı silme
    public boolean calismaAlaniSil(int alanId) {
        return repository.bosAlanSil(alanId);
    }

    // Çalışma alanı güncelleme
    public boolean calismaAlaniGuncelle(int alanId, String yeniAd) {
        return repository.guncelle(alanId, yeniAd);
    }

    // Çalışma alanı arama
    public CalismaAlani calismaAlaniAra(int alanId) {
        return repository.idIleBul(alanId);
    }

    // Çalışma alanlarını listeleme
    public void calismaAlanlariniListele() {

        CalismaAlani[] liste = repository.tumunuGetir();

        if (liste.length == 0) {
            System.out.println("Listelenecek calisma alani yok.");
            return;
        }

        for (int i = 0; i < liste.length; i++) {

            System.out.println(
                "ID: " + liste[i].getAlanId()
                + " | Ad: " + liste[i].getAlanAdi()
                + " | Uye Sayisi: " + liste[i].getUyeSayisi()
            );
        }
    }
}
