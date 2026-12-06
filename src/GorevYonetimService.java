
public class GorevYonetimService {

    private GorevRepository repository;
    private GorevAtamaServisi atamaServisi;

    // Constructor
    public GorevYonetimService(
            GorevRepository repository,
            GorevAtamaServisi atamaServisi) {

        this.repository = repository;
        this.atamaServisi = atamaServisi;
    }

    // Görev ekleme
    public boolean gorevEkle(Gorev gorev) {

        if (gorev == null) {
            return false;
        }

        // Aynı ID'ye sahip görev var mı?
        if (repository.gorevBul(gorev.getGorevId()) != null) {
            System.out.println("Bu ID zaten kullaniliyor!");
            return false;
        }

        repository.gorevEkle(gorev);

        return true;
    }

    // Görev silme
    public boolean gorevSil(int id) {

        boolean sonuc = repository.gorevSil(id);

        if (sonuc) {
            System.out.println("Gorev silindi.");
        } else {
            System.out.println("Gorev bulunamadi.");
        }

        return sonuc;
    }

    // Görev arama
    public Gorev gorevAra(int id) {

        return repository.gorevBul(id);
    }

    // Görev bilgilerini güncelleme
    public boolean gorevBilgileriniGuncelle(
            int id, String ad, String aciklama,
            int gun, int ay, int yil) {

        return repository.gorevGuncelle(
                id, ad, aciklama, gun, ay, yil
        );
    }

    // Görev durumunu değiştirme
    public boolean durumGuncelle(int id, int yeniDurum) {

        if (yeniDurum < 0 || yeniDurum > 2) {
            return false;
        }

        Gorev bulunan = repository.gorevBul(id);

        if (bulunan == null) {
            return false;
        }

        // Görev tamamlandıysa atamasını kaldır
        if (yeniDurum == 2 && bulunan.getDurum() != 2) {
            atamaServisi.gorevAtamasiniSil(id);
        }

        bulunan.durumDegistir(yeniDurum);

        return true;
    }

    // Bütün görevleri listeleme
    public void gorevleriListele() {

        repository.gorevleriGetir();
    }

    // Belirli durumdaki görevleri listeleme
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

    // Teslim tarihine göre sıralama
    public void teslimTarihineGoreSirala() {

        GorevRepository.GorevNode ilk =
                repository.getBas();

        if (ilk == null || ilk.sonraki == null) {
            return;
        }

        boolean degisimYapildi;

        // Bubble Sort algoritması
        do {

            degisimYapildi = false;

            GorevRepository.GorevNode gecici = ilk;

            while (gecici.sonraki != null) {

                Gorev gorev1 = gecici.veri;
                Gorev gorev2 = gecici.sonraki.veri;

                // Tarih karşılaştırması
                if (tarihKarsilastir(gorev1, gorev2) > 0) {

                    // Görev verilerini yer değiştir
                    gecici.veri = gorev2;
                    gecici.sonraki.veri = gorev1;

                    degisimYapildi = true;
                }

                gecici = gecici.sonraki;
            }

        } while (degisimYapildi);

        System.out.println("Gorevler tarihe gore siralandi.");
    }

    // İki görevin teslim tarihini karşılaştırır
    private int tarihKarsilastir(Gorev a, Gorev b) {

        if (a.getYil() > b.getYil()) {
            return 1;
        }

        if (a.getYil() < b.getYil()) {
            return -1;
        }

        if (a.getAy() > b.getAy()) {
            return 1;
        }

        if (a.getAy() < b.getAy()) {
            return -1;
        }

        if (a.getGun() > b.getGun()) {
            return 1;
        }

        if (a.getGun() < b.getGun()) {
            return -1;
        }

        return 0;
    }
}
