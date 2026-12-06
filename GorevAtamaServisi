
public class GorevAtamaServisi {

    // Görev atamalarını tutan bağlı liste düğümü
    private static class AtamaNode {

        Gorev gorev;
        Uye uye;
        AtamaNode sonraki;

        public AtamaNode(Gorev gorev, Uye uye) {
            this.gorev = gorev;
            this.uye = uye;
            this.sonraki = null;
        }
    }

    // Bağlı listenin başlangıcı
    private AtamaNode bas;

    // Diğer sınıflarla bağlantı
    private GorevRepository gorevRepository;
    private UyeYonetimi uyeYonetimi;

    // Bir üyenin alabileceği en fazla aktif görev
    private final int LIMIT = 3;

    // Constructor
    public GorevAtamaServisi(
            GorevRepository gorevRepository,
            UyeYonetimi uyeYonetimi) {

        this.gorevRepository = gorevRepository;
        this.uyeYonetimi = uyeYonetimi;

        bas = null;
    }

    // Görev daha önce atanmış mı?
    private boolean gorevAtanmisMi(int gorevId) {

        AtamaNode gecici = bas;

        while (gecici != null) {

            if (gecici.gorev.getGorevId() == gorevId) {
                return true;
            }

            gecici = gecici.sonraki;
        }

        return false;
    }

    // Göreve en uygun üyeyi bulur
    public Uye uygunUyeOner(int gorevId) {

        Gorev gorev = gorevRepository.gorevBul(gorevId);

        if (gorev == null || gorev.getDurum() == 2) {
            return null;
        }

        if (gorevAtanmisMi(gorevId)) {
            return null;
        }

        Uye[] uyeler = uyeYonetimi.uyeleriListele();

        Uye secilenUye = null;

        for (int i = 0; i < uyeler.length; i++) {

            Uye uye = uyeler[i];

            if (uye != null &&
                uye.isUygun() &&
                uye.getAktifGorevSayisi() < LIMIT) {

                if (secilenUye == null ||
                    uye.getAktifGorevSayisi()
                    < secilenUye.getAktifGorevSayisi()) {

                    secilenUye = uye;
                }
            }
        }

        return secilenUye;
    }

    // Kullanıcı onay verirse görev ataması yapar
    public boolean gorevAta(
            int gorevId,
            int uyeNo,
            boolean onay) {

        if (!onay) {
            return false;
        }

        Gorev gorev = gorevRepository.gorevBul(gorevId);

        if (gorev == null || gorev.getDurum() == 2) {
            return false;
        }

        if (gorevAtanmisMi(gorevId)) {
            return false;
        }

        Uye uye = uyeYonetimi.uyeNoIleAra(uyeNo);

        if (uye == null) {
            return false;
        }

        if (!uye.isUygun() ||
            uye.getAktifGorevSayisi() >= LIMIT) {

            return false;
        }

        // Yeni atama düğümü oluşturulur
        AtamaNode yeni = new AtamaNode(gorev, uye);

        // Bağlı listeye ekleme
        if (bas == null) {

            bas = yeni;

        } else {

            AtamaNode gecici = bas;

            while (gecici.sonraki != null) {
                gecici = gecici.sonraki;
            }

            gecici.sonraki = yeni;
        }

        // Görevin sorumlu üyesini belirle
        gorev.setSorumluUye(uye);

        // Üyenin aktif görev sayısını artır
        uye.gorevArttir();

        return true;
    }

    // Görev atamasını siler
    public boolean gorevAtamasiniSil(int gorevId) {

        AtamaNode gecici = bas;
        AtamaNode onceki = null;

        while (gecici != null) {

            if (gecici.gorev.getGorevId() == gorevId) {

                // Üyenin görev sayısını azalt
                gecici.uye.gorevAzalt();

                // Görevin sorumlusunu kaldır
                gecici.gorev.setSorumluUye(null);

                // İlk düğüm siliniyorsa
                if (onceki == null) {
                    bas = gecici.sonraki;
                } else {
                    onceki.sonraki = gecici.sonraki;
                }

                return true;
            }

            onceki = gecici;
            gecici = gecici.sonraki;
        }

        return false;
    }

    // Görevi başka bir üyeye aktarır
    public boolean gorevYenidenAta(
            int gorevId,
            int yeniUyeNo) {

        AtamaNode gecici = bas;

        while (gecici != null) {

            if (gecici.gorev.getGorevId() == gorevId) {

                Uye yeniUye =
                    uyeYonetimi.uyeNoIleAra(yeniUyeNo);

                if (yeniUye == null) {
                    return false;
                }

                if (!yeniUye.isUygun()) {
                    return false;
                }

                // Aynı üyeye tekrar atama yapılmaz
                if (gecici.uye.getUyeNo() == yeniUyeNo) {
                    return true;
                }

                if (yeniUye.getAktifGorevSayisi() >= LIMIT) {
                    return false;
                }

                // Eski üyenin görev sayısını azalt
                gecici.uye.gorevAzalt();

                // Yeni üyenin görev sayısını artır
                yeniUye.gorevArttir();

                // Atama kaydını değiştir
                gecici.uye = yeniUye;

                // Görevdeki sorumlu üyeyi değiştir
                gecici.gorev.setSorumluUye(yeniUye);

                return true;
            }

            gecici = gecici.sonraki;
        }

        return false;
    }

    // Görev alabilecek üyeleri getirir
    public Uye[] uygunUyeleriGetir() {

        Uye[] uyeler = uyeYonetimi.uyeleriListele();

        int sayac = 0;

        // Önce uygun üye sayısını bul
        for (int i = 0; i < uyeler.length; i++) {

            if (uyeler[i] != null &&
                uyeler[i].isUygun() &&
                uyeler[i].getAktifGorevSayisi() < LIMIT) {

                sayac++;
            }
        }

        // Uygun üyeler için dizi oluştur
        Uye[] sonuc = new Uye[sayac];

        int indeks = 0;

        for (int i = 0; i < uyeler.length; i++) {

            if (uyeler[i] != null &&
                uyeler[i].isUygun() &&
                uyeler[i].getAktifGorevSayisi() < LIMIT) {

                sonuc[indeks] = uyeler[i];
                indeks++;
            }
        }

        return sonuc;
    }

    // Görev atamalarını listele
    public void gorevAtamalariniListele() {

        AtamaNode gecici = bas;

        if (bas == null) {
            System.out.println("Henüz görev ataması yok.");
            return;
        }

        while (gecici != null) {

            System.out.println(
                "Görev: " + gecici.gorev.getGorevAdi()
                + " | Üye: " + gecici.uye.getAdSoyad()
                + " | Üye No: " + gecici.uye.getUyeNo()
            );

            gecici = gecici.sonraki;
        }
    }
}
