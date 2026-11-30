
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
