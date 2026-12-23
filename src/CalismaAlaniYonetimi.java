
public class CalismaAlaniYonetimi {

    private CalismaAlaniRepository repository;

    public CalismaAlaniYonetimi() {
        repository = new CalismaAlaniRepository();
    }

    // Yeni çalışma alanı ekleme
    public boolean calismaAlaniEkle(int alanId, String alanAdi) {

        if (alanId <= 0 || metinBosMu(alanAdi)) {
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
    public boolean calismaAlaniGuncelle(
            int alanId, String yeniAd) {

        return repository.guncelle(alanId, yeniAd);
    }

    // ID ile çalışma alanı arama
    public CalismaAlani calismaAlaniAra(int alanId) {
        return repository.idIleBul(alanId);
    }

    // İsim ile çalışma alanı arama
    public CalismaAlani calismaAlaniAdinaGoreAra(
            String alanAdi) {

        return repository.adaGoreBul(alanAdi);
    }

    // Çalışma alanındaki üye sayısını artırma
    public boolean uyeSayisiArtir(int alanId) {

        CalismaAlani alan =
                repository.idIleBul(alanId);

        if (alan == null) {
            return false;
        }

        alan.uyeSayisiArtir();

        return true;
    }

    // Çalışma alanındaki üye sayısını azaltma
    public boolean uyeSayisiAzalt(int alanId) {

        CalismaAlani alan =
                repository.idIleBul(alanId);

        if (alan == null || alan.getUyeSayisi() == 0) {
            return false;
        }

        alan.uyeSayisiAzalt();

        return true;
    }

    // Çalışma alanlarını listeleme
    public void calismaAlanlariniListele() {

        CalismaAlani[] liste =
                repository.tumunuGetir();

        if (liste.length == 0) {
            System.out.println(
                    "Listelenecek calisma alani yok.");
            return;
        }

        for (int i = 0; i < liste.length; i++) {

            System.out.println(
                "ID: " + liste[i].getAlanId()
                + " | Ad: " + liste[i].getAlanAdi()
                + " | Uye Sayisi: "
                + liste[i].getUyeSayisi()
            );
        }
    }

    // Arayüz için çalışma alanlarını dizi olarak döndürme
    public CalismaAlani[] calismaAlanlariniGetir() {
        return repository.tumunuGetir();
    }

    // Metnin boş olup olmadığını manuel kontrol et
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
}

