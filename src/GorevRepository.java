
public class GorevRepository {

    // Bağlı listenin düğüm yapısı
    private class Node {
        Gorev veri;
        Node sonraki;

        Node(Gorev veri) {
            this.veri = veri;
            this.sonraki = null;
        }
    }

    private Node bas;
    private int gorevSayisi;

    // Constructor
    public GorevRepository() {
        bas = null;
        gorevSayisi = 0;
    }

    // Görev ekleme
    public boolean gorevEkle(Gorev gorev) {

        if (gorev == null || gorevBul(gorev.getGorevId()) != null) {
            return false;
        }

        Node yeni = new Node(gorev);

        if (bas == null) {
            bas = yeni;
        } else {
            Node gecici = bas;

            while (gecici.sonraki != null) {
                gecici = gecici.sonraki;
            }

            gecici.sonraki = yeni;
        }

        gorevSayisi++;
        return true;
    }

    // ID ile görev bulma
    public Gorev gorevBul(int id) {

        Node gecici = bas;

        while (gecici != null) {
            if (gecici.veri.getGorevId() == id) {
                return gecici.veri;
            }

            gecici = gecici.sonraki;
        }

        return null;
    }

    // Görev silme
    public boolean gorevSil(int id) {

        if (bas == null) {
            return false;
        }

        if (bas.veri.getGorevId() == id) {
            bas = bas.sonraki;
            gorevSayisi--;
            return true;
        }

        Node gecici = bas;

        while (gecici.sonraki != null) {

            if (gecici.sonraki.veri.getGorevId() == id) {
                gecici.sonraki = gecici.sonraki.sonraki;
                gorevSayisi--;
                return true;
            }

            gecici = gecici.sonraki;
        }

        return false;
    }

    // Görev güncelleme
    public boolean gorevGuncelle(Gorev yeniGorev) {

        if (yeniGorev == null) {
            return false;
        }

        Node gecici = bas;

        while (gecici != null) {

            if (gecici.veri.getGorevId() ==
                yeniGorev.getGorevId()) {

                gecici.veri = yeniGorev;
                return true;
            }

            gecici = gecici.sonraki;
        }

        return false;
    }

    // Tüm görevleri ekrana yazdırma
    public void gorevleriListele() {

        Node gecici = bas;

        if (bas == null) {
            System.out.println("Gorev listesi bos.");
            return;
        }

        while (gecici != null) {
            gecici.veri.gorevBilgileriniGoster();
            System.out.println("-------------------");

            gecici = gecici.sonraki;
        }
    }

    // Görev sayısını getirme
    public int gorevSayisiniGetir() {
        return gorevSayisi;
    }

    // Listenin boş olup olmadığını kontrol etme
    public boolean bosMu() {
        return bas == null;
    }
}
