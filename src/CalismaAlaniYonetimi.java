public class CalismaAlaniYonetimi {
    private CalismaAlaniRepository repository;

    public CalismaAlaniYonetimi() {
        this.repository = new CalismaAlaniRepository();
    }

    public boolean calismaAlaniEkle(int alanId, String alanAdi) {
        if (alanAdi == null || alanAdi.equals("")) {
            return false;
        }
        CalismaAlani yeniAlan = new CalismaAlani(alanId, alanAdi);
        return repository.ekle(yeniAlan);
    }

    public CalismaAlani calismaAlaniBul(int alanId) {
        return repository.idIleBul(alanId);
    }

    public boolean calismaAlaniGuncelle(int alanId, String yeniAd) {
        return repository.adGuncelle(alanId, yeniAd);
    }

    public boolean calismaAlaniSil(int alanId) {
        return repository.idIleSil(alanId);
    }

    public void alanlariListele() {
        CalismaAlani[] liste = repository.tumunuGetir();
        if (liste.length == 0) {
            System.out.println("Listelenecek calisma alani bulunmuyor.");
            return;
        }
        for (int i = 0; i < liste.length; i++) {
            CalismaAlani alan = liste[i];
            System.out.println("Alan ID: " + alan.getAlanId() + ", Alan Adi: " + alan.getAlanAdi());
        }
    }
}
