public class GorevRepository {

    // Bağlı listenin düğüm sınıfı
    static class GorevNode {

        Gorev veri;
        GorevNode sonraki;

        GorevNode(Gorev veri) {
            this.veri = veri;
            this.sonraki = null;
        }
    }

    // Listenin ilk düğümü
    private GorevNode bas;

    // Listedeki görev sayısı
    private int gorevSayisi;

    public GorevRepository() {
        bas = null;
        gorevSayisi = 0;
    }

    // Yeni görev ekleme
    public void gorevEkle(Gorev gorev) {

        if (gorev == null) {
            System.out.println("Gorev bos olamaz!");
            return;
        }

        GorevNode yeni = new GorevNode(gorev);

        if (bas == null) {
            bas = yeni;
        } else {

            GorevNode gecici = bas;

            while (gecici.sonraki != null) {
                gecici = gecici.sonraki;
            }

            gecici.sonraki = yeni;
        }

        gorevSayisi++;
        System.out.println("Gorev eklendi.");
    }

    // ID ile görev arama
    public Gorev gorevBul(int arananId) {

        GorevNode gecici = bas;

        while (gecici != null) {

            if (gecici.veri.getGorevId() == arananId) {
                return gecici.veri;
            }

            gecici = gecici.sonraki;
        }

        return null;
    }

    // ID ile görev silme
    public boolean gorevSil(int silinecekId) {

        if (bas == null) {
            return false;
        }

        Gorev bulunan = gorevBul(silinecekId);

        if (bulunan == null) {
            return false;
        }

        // Görev bir üyeye atanmışsa önce atama kaldırılmalı
        if (bulunan.getSorumluUye() != null) {
            return false;
        }

        if (bas.veri.getGorevId() == silinecekId) {

            bas = bas.sonraki;
            gorevSayisi--;

            return true;
        }

        GorevNode onceki = bas;
        GorevNode gecici = bas.sonraki;

        while (gecici != null) {

            if (gecici.veri.getGorevId() == silinecekId) {

                onceki.sonraki = gecici.sonraki;
                gorevSayisi--;

                return true;
            }

            onceki = gecici;
            gecici = gecici.sonraki;
        }

        return false;
    }

    // Görev bilgilerini güncelleme
    public boolean gorevGuncelle(int id, String ad,
                                 String aciklama,
                                 int gun, int ay, int yil) {

        Gorev bulunan = gorevBul(id);

        if (bulunan == null) {
            return false;
        }

        bulunan.gorevBilgileriniGuncelle(
                ad, aciklama, gun, ay, yil
        );

        return true;
    }

    // Bütün görevleri listeleme
    public void gorevleriGetir() {

        if (bas == null) {
            System.out.println("Listelenecek gorev yok.");
            return;
        }

        GorevNode gecici = bas;

        while (gecici != null) {

            gecici.veri.bilgileriYazdir();

            System.out.println("----------------");

            gecici = gecici.sonraki;
        }
    }

    // Görev sayısını döndürür
    public int getGorevSayisi() {
        return gorevSayisi;
    }

    // Listenin başlangıç düğümünü verir
    GorevNode getBas() {
        return bas;
    }
}
