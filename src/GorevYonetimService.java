public class GorevYonetimService {

    private GorevRepository repository;
    private GorevAtamaServisi atamaServisi;

    public GorevYonetimService(
            GorevRepository repository,
            GorevAtamaServisi atamaServisi) {

        this.repository = repository;
        this.atamaServisi = atamaServisi;
    }

    public boolean gorevEkle(Gorev gorev) {

        if (gorev == null) {
            return false;
        }

        if (repository.gorevBul(gorev.getGorevId()) != null) {
            System.out.println("Bu ID zaten kullaniliyor!");
            return false;
        }

        repository.gorevEkle(gorev);

        return true;
    }

    public boolean gorevSil(int id) {

        boolean sonuc = repository.gorevSil(id);

        if (sonuc) {
            System.out.println("Gorev silindi.");
        } else {
            System.out.println("Gorev silinemedi veya bulunamadi.");
        }

        return sonuc;
    }

    public Gorev gorevAra(int id) {
        return repository.gorevBul(id);
    }

    public boolean gorevBilgileriniGuncelle(
            int id, String ad, String aciklama,
            int gun, int ay, int yil) {

        return repository.gorevGuncelle(
                id, ad, aciklama, gun, ay, yil);
    }

    public boolean durumGuncelle(int id, int yeniDurum) {

        if (yeniDurum < 0 || yeniDurum > 2) {
            return false;
        }

        Gorev bulunan = repository.gorevBul(id);

        if (bulunan == null) {
            return false;
        }

        // Görev tamamlanınca sorumlunun aktif görev sayısı azalır
        if (yeniDurum == 2 && bulunan.getDurum() != 2) {
            atamaServisi.gorevTamamlandi(id);
        }

        // Tamamlanmış görev yeniden açılırsa sorumlunun sayısı tekrar artar
        if (yeniDurum != 2 && bulunan.getDurum() == 2) {
            if (!atamaServisi.gorevYenidenAcilsin(bulunan)) {
                return false;
            }
        }

        bulunan.durumDegistir(yeniDurum);

        return true;
    }

    public void gorevleriListele() {
        repository.gorevleriGetir();
    }

    public void durumaGoreListele(int arananDurum) {

        if (arananDurum < 0 || arananDurum > 2) {
            System.out.println("Gecersiz durum!");
            return;
        }

        GorevRepository.GorevNode gecici =
                repository.getBas();

        while (gecici != null) {

            if (gecici.veri.getDurum() == arananDurum) {
                gecici.veri.bilgileriYazdir();
                System.out.println("----------------");
            }

            gecici = gecici.sonraki;
        }
    }

    // Arayüz için duruma göre sorgulama
    public Gorev[] durumaGoreGetir(int arananDurum) {

        Gorev[] hepsi = repository.tumunuGetir();
        int sayac = 0;

        for (int i = 0; i < hepsi.length; i++) {
            if (hepsi[i].getDurum() == arananDurum) {
                sayac++;
            }
        }

        Gorev[] sonuc = new Gorev[sayac];
        int k = 0;

        for (int i = 0; i < hepsi.length; i++) {
            if (hepsi[i].getDurum() == arananDurum) {
                sonuc[k] = hepsi[i];
                k++;
            }
        }

        return sonuc;
    }

    // Arayüz için bütün görevler
    public Gorev[] gorevleriGetir() {
        return repository.tumunuGetir();
    }

    public void teslimTarihineGoreSirala() {

        GorevRepository.GorevNode ilk =
                repository.getBas();

        if (ilk == null || ilk.sonraki == null) {
            return;
        }

        boolean degisimYapildi;

        do {

            degisimYapildi = false;

            GorevRepository.GorevNode gecici = ilk;

            while (gecici.sonraki != null) {

                Gorev gorev1 = gecici.veri;
                Gorev gorev2 = gecici.sonraki.veri;

                if (tarihKarsilastir(gorev1, gorev2) > 0) {

                    gecici.veri = gorev2;
                    gecici.sonraki.veri = gorev1;

                    degisimYapildi = true;
                }

                gecici = gecici.sonraki;
            }

        } while (degisimYapildi);

        System.out.println("Gorevler tarihe gore siralandi.");
    }

    private int tarihKarsilastir(Gorev a, Gorev b) {

        if (a.getYil() > b.getYil()) return 1;
        if (a.getYil() < b.getYil()) return -1;

        if (a.getAy() > b.getAy()) return 1;
        if (a.getAy() < b.getAy()) return -1;

        if (a.getGun() > b.getGun()) return 1;
        if (a.getGun() < b.getGun()) return -1;

        return 0;
    }
}

