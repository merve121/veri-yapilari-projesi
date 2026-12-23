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

    private AtamaNode bas;

    private GorevRepository gorevRepository;
    private UyeYonetimi uyeYonetimi;

    // Bir üyenin alabileceği en fazla aktif görev
    private final int LIMIT = 2;

    public GorevAtamaServisi(
            GorevRepository gorevRepository,
            UyeYonetimi uyeYonetimi) {

        this.gorevRepository = gorevRepository;
        this.uyeYonetimi = uyeYonetimi;
        bas = null;
    }

    // Göreve önerilecek üyeleri bulur: görev alabilecek üyelerden
    // aktif görev sayısı EN AZ olanların hepsi (eşitlik olabilir)
    public Uye[] uygunUyeleriOner(int gorevId) {

        Gorev gorev = gorevRepository.gorevBul(gorevId);

        if (gorev == null || gorev.getDurum() == 2 ||
            gorev.getSorumluSayisi() == Gorev.MAKS_SORUMLU) {

            return new Uye[0];
        }

        Uye[] adaylar = uygunUyeleriGetir();
        int enAz = -1;
        int sayac = 0;

        // En az görev sayısını ve bu sayıya sahip üye adedini bul
        for (int i = 0; i < adaylar.length; i++) {

            // Görevin şimdiki sorumluları tekrar önerilmez
            if (gorev.sorumluMu(adaylar[i])) {
                continue;
            }

            int gorevSayisi = adaylar[i].getAktifGorevSayisi();

            if (enAz == -1 || gorevSayisi < enAz) {
                enAz = gorevSayisi;
                sayac = 1;
            } else if (gorevSayisi == enAz) {
                sayac++;
            }
        }

        Uye[] sonuc = new Uye[sayac];
        int k = 0;

        for (int i = 0; i < adaylar.length; i++) {

            if (!gorev.sorumluMu(adaylar[i]) &&
                adaylar[i].getAktifGorevSayisi() == enAz) {

                sonuc[k] = adaylar[i];
                k++;
            }
        }

        return sonuc;
    }

    // Her düğüm bir görev-üye çiftidir; 3 sorumlulu görevin 3 düğümü olur.
    // Atamayı listenin sonuna ekler ve üyenin görev sayısını artırır
    private void atamaEkle(Gorev gorev, Uye uye) {

        AtamaNode yeni = new AtamaNode(gorev, uye);

        if (bas == null) {

            bas = yeni;

        } else {

            AtamaNode gecici = bas;

            while (gecici.sonraki != null) {
                gecici = gecici.sonraki;
            }

            gecici.sonraki = yeni;
        }

        uye.gorevArttir();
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

        // Görevde boş sorumlu yeri kalmadıysa atama yapılmaz
        if (gorev.getSorumluSayisi() == Gorev.MAKS_SORUMLU) {
            return false;
        }

        Uye uye = uyeYonetimi.uyeNoIleAra(uyeNo);

        // Aynı üye aynı göreve iki kez atanmaz
        if (uye == null || gorev.sorumluMu(uye)) {
            return false;
        }

        if (!uye.isUygun() ||
            uye.getAktifGorevSayisi() >= LIMIT) {

            return false;
        }

        gorev.sorumluEkle(uye);
        atamaEkle(gorev, uye);

        return true;
    }

    // Bir üyenin atamasını listeden çıkarır, görev sayısını azaltır
    private boolean atamaCikar(Gorev gorev, Uye uye) {

        AtamaNode gecici = bas;
        AtamaNode onceki = null;

        while (gecici != null) {

            if (gecici.gorev == gorev && gecici.uye == uye) {

                uye.gorevAzalt();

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

    // Seçilen üyeyi görevden çıkarır, diğer sorumlular kalır
    public boolean gorevAtamasiniSil(int gorevId, int uyeNo) {

        Gorev gorev = gorevRepository.gorevBul(gorevId);
        Uye uye = uyeYonetimi.uyeNoIleAra(uyeNo);

        if (gorev == null || !gorev.sorumluCikar(uye)) {
            return false;
        }

        // Tamamlanmış görevin aktif ataması yoktur, bu adım bir şey yapmaz
        atamaCikar(gorev, uye);

        return true;
    }

    // Görev tamamlandı: bütün sorumluların aktif görev sayısı azalır,
    // ama kimlerin yaptığı görev üzerinde kayıtlı kalır
    public void gorevTamamlandi(int gorevId) {

        Gorev gorev = gorevRepository.gorevBul(gorevId);

        if (gorev == null) {
            return;
        }

        Uye[] sorumlular = gorev.getSorumlular();

        for (int i = 0; i < sorumlular.length; i++) {
            atamaCikar(gorev, sorumlular[i]);
        }
    }

    // Tamamlanmış görev yeniden açılırken eski sorumlularına geri verilir.
    // Sorumlulardan biri bile artık görev alamıyorsa false döner.
    public boolean gorevYenidenAcilsin(Gorev gorev) {

        Uye[] sorumlular = gorev.getSorumlular();

        for (int i = 0; i < sorumlular.length; i++) {
            if (!sorumlular[i].isUygun() ||
                sorumlular[i].getAktifGorevSayisi() >= LIMIT) {

                return false;
            }
        }

        for (int i = 0; i < sorumlular.length; i++) {
            atamaEkle(gorev, sorumlular[i]);
        }

        return true;
    }

    // Dosyadan okunan atamayı geri kurar. Üye sonradan "uygun değil"
    // yapılmış olabilir, bu yüzden uygunluk kontrolü yapılmaz.
    public void kayitliAtamayiYukle(Gorev gorev, Uye uye) {

        // Tamamlanmış görev, üyenin aktif görev sayısına eklenmez
        if (gorev.sorumluEkle(uye) && gorev.getDurum() != 2) {
            atamaEkle(gorev, uye);
        }
    }

    // Aktif görevi olmayan üyeyi siler ve
    // tamamladığı eski görevlerdeki sorumlu bilgisini temizler
    public boolean uyeSil(int uyeNo) {

        Uye uye = uyeYonetimi.uyeNoIleAra(uyeNo);

        if (!uyeYonetimi.uyeSil(uyeNo)) {
            return false;
        }

        Gorev[] gorevler = gorevRepository.tumunuGetir();

        for (int i = 0; i < gorevler.length; i++) {
            gorevler[i].sorumluCikar(uye);
        }

        return true;
    }

    public int getLimit() {
        return LIMIT;
    }

    // Görevin sorumlularından birini başka bir üyeyle değiştirir.
    // Eski üyenin görev sayısı azalır, yeni üyeninki artar.
    public boolean gorevYenidenAta(
            int gorevId,
            int eskiUyeNo,
            int yeniUyeNo) {

        Gorev gorev = gorevRepository.gorevBul(gorevId);
        Uye eskiUye = uyeYonetimi.uyeNoIleAra(eskiUyeNo);
        Uye yeniUye = uyeYonetimi.uyeNoIleAra(yeniUyeNo);

        // Tamamlanmış görev yeniden atanamaz
        if (gorev == null || gorev.getDurum() == 2) {
            return false;
        }

        if (!gorev.sorumluMu(eskiUye) ||
            yeniUye == null || gorev.sorumluMu(yeniUye)) {

            return false;
        }

        if (!yeniUye.isUygun() ||
            yeniUye.getAktifGorevSayisi() >= LIMIT) {

            return false;
        }

        gorev.sorumluCikar(eskiUye);
        atamaCikar(gorev, eskiUye);

        gorev.sorumluEkle(yeniUye);
        atamaEkle(gorev, yeniUye);

        return true;
    }

    // Görev alabilecek üyeleri getirir
    public Uye[] uygunUyeleriGetir() {

        Uye[] uyeler = uyeYonetimi.uyeleriListele();

        int sayac = 0;

        for (int i = 0; i < uyeler.length; i++) {

            if (uyeler[i] != null &&
                uyeler[i].isUygun() &&
                uyeler[i].getAktifGorevSayisi() < LIMIT) {

                sayac++;
            }
        }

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
