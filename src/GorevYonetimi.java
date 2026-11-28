
public class GorevYonetimService {

    private GorevRepository repository;

    // Constructor
    public GorevYonetimService() {
        repository = new GorevRepository();
    }

    // 1. Görev ekleme
    public boolean gorevEkle(Gorev gorev) {

        if (gorev == null) {
            System.out.println("Gorev bilgisi bos olamaz.");
            return false;
        }

        if (gorev.getGorevId() <= 0) {
            System.out.println("Gorev ID pozitif olmalidir.");
            return false;
        }

        if (gorev.getGorevAdi() == null ||
            gorev.getGorevAdi().trim().isEmpty()) {
            System.out.println("Gorev adi bos olamaz.");
            return false;
        }

        if (!tarihGecerliMi(gorev.getTeslimTarihi())) {
            System.out.println("Tarih formati hatali. GG.AA.YYYY kullanin.");
            return false;
        }

        if (repository.gorevBul(gorev.getGorevId()) != null) {
            System.out.println("Bu ID ile kayitli gorev var.");
            return false;
        }

        return repository.gorevEkle(gorev);
    }

    // 2. Görev silme
    public boolean gorevSil(int id) {

        if (repository.gorevBul(id) == null) {
            System.out.println("Gorev bulunamadi.");
            return false;
        }

        return repository.gorevSil(id);
    }

    // 3. Görev güncelleme
    public boolean gorevGuncelle(Gorev yeniGorev) {

        if (yeniGorev == null ||
            yeniGorev.getGorevAdi() == null ||
            yeniGorev.getGorevAdi().trim().isEmpty() ||
            !tarihGecerliMi(yeniGorev.getTeslimTarihi())) {

            System.out.println("Gorev bilgileri gecersiz.");
            return false;
        }

        if (repository.gorevBul(yeniGorev.getGorevId()) == null) {
            System.out.println("Gorev bulunamadi.");
            return false;
        }

        return repository.gorevGuncelle(yeniGorev);
    }

    // 4. ID ile görev arama
    public Gorev gorevAra(int id) {

        return repository.gorevBul(id);
    }

    // 5. Bütün görevleri listeleme
    public void gorevleriListele() {

        repository.gorevleriListele();
    }

    // 6. Görev durumunu değiştirme
    public boolean durumGuncelle(int id, String yeniDurum) {

        Gorev gorev = repository.gorevBul(id);

        if (gorev == null) {
            System.out.println("Gorev bulunamadi.");
            return false;
        }

        if (yeniDurum == null ||
            (!yeniDurum.equals("Bekliyor") &&
             !yeniDurum.equals("Devam Ediyor") &&
             !yeniDurum.equals("Tamamlandi"))) {

            System.out.println("Gecersiz gorev durumu.");
            return false;
        }

        gorev.setDurum(yeniDurum);
        return true;
    }

    // 7. Duruma göre görevleri listeleme
    public void durumaGoreListele(String durum) {

        int sayi = repository.gorevSayisiniGetir();
        boolean bulundu = false;

        for (int i = 0; i < sayi; i++) {

            Gorev gorev = repository.gorevGetir(i);

            if (gorev != null &&
                gorev.getDurum().equals(durum)) {

                gorev.gorevBilgileriniGoster();
                System.out.println("----------------");
                bulundu = true;
            }
        }

        if (!bulundu) {
            System.out.println("Bu durumda gorev bulunamadi.");
        }
    }

    // 8. Teslim tarihine göre sıralama (Bubble Sort)
    public void tariheGoreSirala() {

        int sayi = repository.gorevSayisiniGetir();

        Gorev[] gorevler = new Gorev[sayi];

        // Bağlı listeden diziye aktarma
        for (int i = 0; i < sayi; i++) {
            gorevler[i] = repository.gorevGetir(i);
        }

        // Bubble Sort algoritması
        for (int i = 0; i < sayi - 1; i++) {

            for (int j = 0; j < sayi - i - 1; j++) {

                int tarih1 = tarihSayisinaCevir(
                    gorevler[j].getTeslimTarihi()
                );

                int tarih2 = tarihSayisinaCevir(
                    gorevler[j + 1].getTeslimTarihi()
                );

                if (tarih1 > tarih2) {

                    Gorev gecici = gorevler[j];
                    gorevler[j] = gorevler[j + 1];
                    gorevler[j + 1] = gecici;
                }
            }
        }

        // Sıralanmış görevleri gösterme
        for (int i = 0; i < sayi; i++) {
            gorevler[i].gorevBilgileriniGoster();
            System.out.println("----------------");
        }
    }

    // Tarihi GG.AA.YYYY biçiminde sayıya çevirme
    private int tarihSayisinaCevir(String tarih) {

        int gun = (tarih.charAt(0) - '0') * 10
                + (tarih.charAt(1) - '0');

        int ay = (tarih.charAt(3) - '0') * 10
               + (tarih.charAt(4) - '0');

        int yil = 0;

        for (int i = 6; i < 10; i++) {
            yil = yil * 10 + (tarih.charAt(i) - '0');
        }

        return yil * 10000 + ay * 100 + gun;
    }

    // Tarih kontrolü
    private boolean tarihGecerliMi(String tarih) {

        if (tarih == null || tarih.length() != 10) {
            return false;
        }

        if (tarih.charAt(2) != '.' ||
            tarih.charAt(5) != '.') {
            return false;
        }

        for (int i = 0; i < 10; i++) {
            if (i != 2 && i != 5) {
                if (tarih.charAt(i) < '0' ||
                    tarih.charAt(i) > '9') {
                    return false;
                }
            }
        }

        int gun = (tarih.charAt(0) - '0') * 10
                + (tarih.charAt(1) - '0');

        int ay = (tarih.charAt(3) - '0') * 10
               + (tarih.charAt(4) - '0');

        int yil = 0;

        for (int i = 6; i < 10; i++) {
            yil = yil * 10 + (tarih.charAt(i) - '0');
        }

        if (yil < 1 || ay < 1 || ay > 12) {
            return false;
        }

        int[] ayGunleri = {
            31, 28, 31, 30, 31, 30,
            31, 31, 30, 31, 30, 31
        };

        // Artık yıl kontrolü
        if (yil % 400 == 0 ||
            (yil % 4 == 0 && yil % 100 != 0)) {
            ayGunleri[1] = 29;
        }

        return gun >= 1 && gun <= ayGunleri[ay - 1];
    }
}
