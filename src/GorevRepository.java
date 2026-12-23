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

        // Aynı ID ile daha önce görev eklenmiş mi?
        if (gorevBul(gorev.getGorevId()) != null) {
            System.out.println("Bu ID ile zaten bir görev var!");
            return;
        }

        GorevNode yeni = new GorevNode(gorev);

        // Liste boşsa yeni düğüm ilk düğüm olur
        if (bas == null) {
            bas = yeni;
        } else {

            // Listenin sonuna kadar ilerle
            GorevNode gecici = bas;

            while (gecici.sonraki != null) {
                gecici = gecici.sonraki;
            }

            // Yeni düğümü listenin sonuna ekle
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

        // Tamamlanmamış görev bir üyeye atanmışsa önce atama kaldırılmalı
        if (bulunan.getSorumluSayisi() > 0 &&
            bulunan.getDurum() != 2) {

            return false;
        }

        // Silinecek görev ilk düğümse
        if (bas.veri.getGorevId() == silinecekId) {

            bas = bas.sonraki;
            gorevSayisi--;

            return true;
        }

        // Silinecek düğümü bul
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

        return bulunan.gorevBilgileriniGuncelle(
                ad, aciklama, gun, ay, yil
        );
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

    // Bütün görevleri dizi olarak döndürür
    public Gorev[] tumunuGetir() {

        Gorev[] sonuc = new Gorev[gorevSayisi];
        GorevNode gecici = bas;
        int i = 0;

        while (gecici != null) {
            sonuc[i] = gecici.veri;
            i++;
            gecici = gecici.sonraki;
        }

        return sonuc;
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
