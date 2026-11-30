import java.util.Scanner;

public class Görevatama {

    // Üye düğümü
    class UyeNode {
        String isim;
        int aktif;
        UyeNode next;

        UyeNode(String isim) {
            this.isim = isim;
            this.aktif = 0;
            this.next = null;
        }
    }

    // Görev atama düğümü
    class GorevNode {
        String gorev;
        String kisi;
        GorevNode next;

        GorevNode(String gorev, String kisi) {
            this.gorev = gorev;
            this.kisi = kisi;
            this.next = null;
        }
    }

    UyeNode uyeBas = null;
    GorevNode gorevBas = null;

    final int LIMIT = 3;
    GorevRepository repo;

    public Görevatama(GorevRepository repo) {
        this.repo = repo;

        uyeEkle("Ali");
        uyeEkle("Ayşe");
        uyeEkle("Samet");
    }

    // Üye ekleme
    public void uyeEkle(String isim) {
        UyeNode yeni = new UyeNode(isim);

        if (uyeBas == null) {
            uyeBas = yeni;
        } else {
            UyeNode temp = uyeBas;

            while (temp.next != null) {
                temp = temp.next;
            }

            temp.next = yeni;
        }
    }

    // Üye bulma
    public UyeNode uyeBul(String isim) {
        UyeNode temp = uyeBas;

        while (temp != null) {
            if (temp.isim.equals(isim)) {
                return temp;
            }
            temp = temp.next;
        }

        return null;
    }

    // Görev zaten atanmış mı?
    public boolean gorevVarMi(String gorev) {
        GorevNode temp = gorevBas;

        while (temp != null) {
            if (temp.gorev.equals(gorev)) {
                return true;
            }
            temp = temp.next;
        }

        return false;
    }

    // En az görevi olan uygun üyeyi bulma
    public UyeNode enAzGoreviOlan() {
        UyeNode temp = uyeBas;
        UyeNode secilen = null;

        while (temp != null) {
            if (temp.aktif < LIMIT) {
                if (secilen == null ||
                    temp.aktif < secilen.aktif) {
                    secilen = temp;
                }
            }

            temp = temp.next;
        }

        return secilen;
    }

    // Görev atama
    public void gorevAta(String gorev, String kisi) {
        GorevNode yeni = new GorevNode(gorev, kisi);

        if (gorevBas == null) {
            gorevBas = yeni;
        } else {
            GorevNode temp = gorevBas;

            while (temp.next != null) {
                temp = temp.next;
            }

            temp.next = yeni;
        }

        UyeNode uye = uyeBul(kisi);
        uye.aktif++;
    }

    // Görev silme
    public void gorevSil(int no) {
        if (gorevBas == null || no < 1) {
            return;
        }

        GorevNode temp = gorevBas;
        GorevNode onceki = null;
        int sayac = 1;

        while (temp != null && sayac < no) {
            onceki = temp;
            temp = temp.next;
            sayac++;
        }

        if (temp == null) {
            return;
        }

        UyeNode uye = uyeBul(temp.kisi);
        if (uye != null) {
            uye.aktif--;
        }

        if (onceki == null) {
            gorevBas = temp.next;
        } else {
            onceki.next = temp.next;
        }
    }

    // Görevleri listeleme
    public void gorevListele() {
        GorevNode temp = gorevBas;

        int sayac = 1;

        while (temp != null) {
            System.out.println(sayac + "- " +
                temp.kisi + " -> " + temp.gorev);

            temp = temp.next;
            sayac++;
        }
    }

    public void calistir() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n1-Ata  2-Sil  3-Listele  0-Çıkış");
            int secim = sc.nextInt();

            if (secim == 0) {
                break;
            }

            if (secim == 1) {

                for (int i = 0; i < repo.gorevSayisiniGetir(); i++) {
                    System.out.println((i + 1) + "- " +
                        repo.gorevGetir(i).getGorevAdi());
                }

                System.out.print("Hangi görev? ");
                int no = sc.nextInt();

                if (no < 1 || no > repo.gorevSayisiniGetir()) {
                    System.out.println("Görev yok");
                    continue;
                }

                Gorev g = repo.gorevGetir(no - 1);

                if (g == null) {
                    System.out.println("Görev yok");
                    continue;
                }

                if (gorevVarMi(g.getGorevAdi())) {
                    System.out.println("Bu görev zaten atanmış");
                    continue;
                }

                UyeNode temp = uyeBas;

                System.out.println("Uygun üyeler:");

                while (temp != null) {
                    if (temp.aktif < LIMIT) {
                        System.out.println(temp.isim +
                            " (aktif: " + temp.aktif + ")");
                    }

                    temp = temp.next;
                }

                UyeNode secilen = enAzGoreviOlan();

                if (secilen == null) {
                    System.out.println("Uygun üye yok");
                    continue;
                }

                System.out.print("Önerilen: " +
                    secilen.isim + ". Atansın mı? (e/h) ");

                if (sc.next().equals("e")) {
                    gorevAta(g.getGorevAdi(), secilen.isim);
                    System.out.println("Görev atandı.");
                }
            }

            else if (secim == 2) {
                gorevListele();

                System.out.print("Hangisi silinsin? ");
                int no = sc.nextInt();

                gorevSil(no);

                System.out.println("Silme işlemi tamamlandı.");
            }

            else if (secim == 3) {
                gorevListele();
            }
        }
    }
}