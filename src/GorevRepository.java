public class GorevRepository {

    // Bağlı listenin her bir düğümünü temsil eder.
    private class Node {
        Gorev gorev;
        Node sonraki;

        public Node(Gorev gorev) {
            this.gorev = gorev;
            this.sonraki = null;
        }
    }

    // Listenin ilk elemanını gösterir.
    private Node bas;

    // Listedeki görev sayısını tutar.
    private int gorevSayisi;

    // Constructor
    public GorevRepository() {
        bas = null;
        gorevSayisi = 0;
    }

    // 1. GÖREV EKLEME
    public void gorevEkle(Gorev gorev) {

        Node yeniNode = new Node(gorev);

        // Liste boşsa yeni düğüm ilk düğüm olur.
        if (bas == null) {
            bas = yeniNode;
        } else {

            // Listenin son düğümüne kadar ilerle.
            Node gecici = bas;

            while (gecici.sonraki != null) {
                gecici = gecici.sonraki;
            }

            // Yeni düğümü listenin sonuna bağla.
            gecici.sonraki = yeniNode;
        }

        gorevSayisi++;
    }

