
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

        Gorev bulunan = repository.gorevBul(id);

        if (bulunan == null || ad == null || aciklama == null) {
            return false;
        }

        int eskiGun = bulunan.getGun();
        int eskiAy = bulunan.getAy();
        int eskiYil = bulunan.getYil();

        String eskiAd = bulunan.getGorevAdi();
        String eskiAciklama = bulunan.getAciklama();

        bulunan.gorevBilgileriniGuncelle(
                ad, aciklama, gun, ay, yil
        );

        if (bulunan.getGun() == eskiGun &&
            bulunan.getAy() == eskiAy &&
            bulunan.getYil() == eskiYil &&
            metinEsitMi(bulunan.getGorevAdi(), eskiAd) &&
            metinEsitMi(bulunan.getAciklama(), eskiAciklama)) {

            return false;
        }

        return true;
    }

    public boolean durumGuncelle(int id, int yeniDurum) {

        if (yeniDurum < 0 || yeniDurum > 2) {
            return false;
        }

        Gorev bulunan = repository.gorevBul(id);

        if (bulunan == null) {
            return false;
        }

        if (bulunan.getDurum() == 2 && yeniDurum != 2) {
            return false;
        }

        if (yeniDurum == 2 && bulunan.getDurum() != 2) {

            if (atamaServisi != null) {
                atamaServisi.gorevAtamasiniSil(id);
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

    private boolean metinEsitMi(String metin1, String metin2) {

        if (metin1 == null || metin2 == null) {
            return metin1 == metin2;
        }

        if (metin1.length() != metin2.length()) {
            return false;
        }

        for (int i = 0; i < metin1.length(); i++) {

            if (metin1.charAt(i) != metin2.charAt(i)) {
                return false;
            }
        }

        return true;
    }
}
