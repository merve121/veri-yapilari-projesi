import java.util.Scanner;

public class Görevatama {
    String[] isimler = {"Ali", "Ayşe", "Samet"};
    int[] aktif = new int[3];
    String[] gorevler = new String[50];
    String[] kisiler = new String[50];
    int sayi = 0;
    final int LIMIT = 3;
    GorevRepository repo;

    public Görevatama(GorevRepository repo) {
        this.repo = repo;
    }

    public void calistir() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("1-Ata  2-Sil  3-Listele  0-Çıkış");
            int secim = sc.nextInt();
            if (secim == 0) break;

            if (secim == 1) {
                for (int i = 0; i < repo.gorevSayisiniGetir(); i++)
                    System.out.println((i + 1) + "- " + repo.gorevGetir(i).getGorevAdi());
                System.out.print("Hangi görev? ");
                Gorev g = repo.gorevGetir(sc.nextInt() - 1);
                if (g == null) {
                    System.out.println("Görev yok"); 
                    continue; 
                }
                // aynı görev zaten atanmış mı
                boolean var = false;
                for (int i = 0; i < sayi; i++)
                    if (gorevler[i].equals(g.getGorevAdi())) var = true;
                if (var) { 
                    System.out.println("Bu görev zaten atanmış");
                    continue;
                }

                // uygun üyeler (limiti dolmayanlar) ve en az görevi olan
                int enAz = -1;
                System.out.println("Uygun üyeler:");
                for (int i = 0; i < isimler.length; i++) {
                    if (aktif[i] < LIMIT) {
                        System.out.println("  " + isimler[i] + " (aktif: " + aktif[i] + ")");
                        if (enAz == -1 || aktif[i] < aktif[enAz]) enAz = i;
                    }
                }
                if (enAz == -1) {
                    System.out.println("Uygun üye yok");
                    continue;
                }

                System.out.print("Önerilen: " + isimler[enAz] + ". Atansın mı? (e/h) ");
                if (sc.next().equals("e")) {
                    gorevler[sayi] = g.getGorevAdi();
                    kisiler[sayi] = isimler[enAz];
                    sayi++;
                    aktif[enAz]++;
                }
            }

            if (secim == 2) {
                for (int i = 0; i < sayi; i++)
                    System.out.println((i + 1) + "- " + kisiler[i] + " -> " + gorevler[i]);
                System.out.print("Hangisi silinsin? ");
                int no = sc.nextInt() - 1;
                if (no < 0 || no >= sayi) continue;

                for (int i = 0; i < isimler.length; i++)
                    if (isimler[i].equals(kisiler[no])) aktif[i]--;
                for (int i = no; i < sayi - 1; i++) {
                    gorevler[i] = gorevler[i + 1];
                    kisiler[i] = kisiler[i + 1];
                }
                sayi--;
            }

            if (secim == 3) {
                for (int i = 0; i < sayi; i++)
                    System.out.println(kisiler[i] + " -> " + gorevler[i]);
            }
        }
    }
}
