public class UyeYonetimi {

    private UyeRepository uyeRepository;
    private CalismaAlaniYonetimi calismaAlaniYonetimi;

    private static final String TURKCE_ALFABE =
            "abcçdefgğhıijklmnoöprsştuüvyz";

    public UyeYonetimi() {
        this.uyeRepository = new UyeRepository();
        this.calismaAlaniYonetimi = null;
    }

    public UyeYonetimi(UyeRepository uyeRepository) {
        this.uyeRepository = uyeRepository;
        this.calismaAlaniYonetimi = null;
    }

    // Çalışma alanı yönetimini bağlama
    public void setCalismaAlaniYonetimi(
            CalismaAlaniYonetimi yonetim) {

        this.calismaAlaniYonetimi = yonetim;
    }

    public UyeRepository getUyeRepository() {
        return uyeRepository;
    }

    // 1. ÜYE EKLEME
    public boolean uyeEkle(Uye yeniUye) {

        if (yeniUye == null) {
            return false;
        }

        if (yeniUye.getUyeNo() <= 0 ||
            metinBosMu(yeniUye.getAdSoyad())) {

            return false;
        }

        if (uyeRepository.uyeNoIleBul(
                yeniUye.getUyeNo()) != null) {

            return false;
        }

        // Çalışma alanı bağlantısı varsa alan kontrolü yap
        CalismaAlani alan = null;

        if (calismaAlaniYonetimi != null) {

            alan = calismaAlaniYonetimi
                    .calismaAlaniAdinaGoreAra(
                            yeniUye.getCalismaAlani());

            if (alan == null) {
                return false;
            }
        }

        uyeRepository.kaydet(yeniUye);

        // Üye eklenince çalışma alanının sayısını artır
        if (alan != null) {
            calismaAlaniYonetimi.uyeSayisiArtir(
                    alan.getAlanId());
        }

        return true;
    }

    // 2. ÜYE SİLME
    public boolean uyeSil(int uyeNo) {

        int indeks = uyeRepository.indeksBul(uyeNo);

        if (indeks == -1) {
            return false;
        }

        Uye silinecekUye =
                uyeRepository.indekstenGetir(indeks);

        if (silinecekUye.getAktifGorevSayisi() > 0) {
            return false;
        }

        CalismaAlani alan = null;

        if (calismaAlaniYonetimi != null) {

            alan = calismaAlaniYonetimi
                    .calismaAlaniAdinaGoreAra(
                            silinecekUye.getCalismaAlani());
        }

        uyeRepository.indekstenSil(indeks);

        if (alan != null) {
            calismaAlaniYonetimi.uyeSayisiAzalt(
                    alan.getAlanId());
        }

        return true;
    }

    // 3. SADECE ÜYE ADINI GÜNCELLEME
    public boolean uyeBilgileriniGuncelle(
            int uyeNo, String yeniAdSoyad) {

        Uye uye = uyeRepository.uyeNoIleBul(uyeNo);

        if (uye == null || metinBosMu(yeniAdSoyad)) {
            return false;
        }

        uye.setAdSoyad(yeniAdSoyad);

        return true;
    }

    // ÜYE BİLGİLERİNİ VE ÇALIŞMA ALANINI GÜNCELLEME
    public boolean uyeBilgileriniGuncelle(
            int uyeNo,
            String yeniAdSoyad,
            String yeniBolum,
            String yeniCalismaAlani) {

        Uye uye = uyeRepository.uyeNoIleBul(uyeNo);

        if (uye == null || metinBosMu(yeniAdSoyad)) {
            return false;
        }

        CalismaAlani eskiAlan = null;
        CalismaAlani yeniAlan = null;

        if (calismaAlaniYonetimi != null &&
            !metinBosMu(yeniCalismaAlani)) {

            eskiAlan = calismaAlaniYonetimi
                    .calismaAlaniAdinaGoreAra(
                            uye.getCalismaAlani());

            yeniAlan = calismaAlaniYonetimi
                    .calismaAlaniAdinaGoreAra(
                            yeniCalismaAlani);

            if (yeniAlan == null) {
                return false;
            }
        }

        uye.setAdSoyad(yeniAdSoyad);

        if (!metinBosMu(yeniBolum)) {
            uye.setBolum(yeniBolum);
        }

        if (!metinBosMu(yeniCalismaAlani)) {

            uye.setCalismaAlani(yeniCalismaAlani);

            if (calismaAlaniYonetimi != null &&
                eskiAlan != yeniAlan) {

                if (eskiAlan != null) {
                    calismaAlaniYonetimi.uyeSayisiAzalt(
                            eskiAlan.getAlanId());
                }

                calismaAlaniYonetimi.uyeSayisiArtir(
                        yeniAlan.getAlanId());
            }
        }

        return true;
    }

    // 4. UYGUNLUK DURUMUNU DEĞİŞTİRME
    public boolean uygunlukDurumuDegistir(
            int uyeNo, UygunlukDurumu yeniDurum) {

        Uye uye = uyeRepository.uyeNoIleBul(uyeNo);

        if (uye == null || yeniDurum == null) {
            return false;
        }

        uye.setUygunlukDurumu(yeniDurum);

        return true;
    }

    public boolean uygunlukDurumuDegistir(
            int uyeNo, boolean uygunMu) {

        UygunlukDurumu durum = uygunMu
                ? UygunlukDurumu.UYGUN
                : UygunlukDurumu.UYGUN_DEGIL;

        return uygunlukDurumuDegistir(uyeNo, durum);
    }

    // 5. ÜYELERİ LİSTELEME
    public Uye[] uyeleriListele() {
        return uyeRepository.tumunuGetir();
    }

    // 6. ADINA GÖRE SIRALAMA
    public void uyeleriAdinaGoreSirala() {

        int n = uyeRepository.getUyeSayisi();

        for (int i = 0; i < n - 1; i++) {

            for (int j = 0; j < n - 1 - i; j++) {

                String ad1 =
                        uyeRepository.indekstenGetir(j)
                                .getAdSoyad();

                String ad2 =
                        uyeRepository.indekstenGetir(j + 1)
                                .getAdSoyad();

                if (metinKarsilastir(ad1, ad2) > 0) {
                    uyeRepository.yerDegistir(j, j + 1);
                }
            }
        }
    }

    // 7. AKTİF GÖREV SAYISINA GÖRE SIRALAMA
    public void uyeleriAktifGorevSayisinaGoreSirala() {

        int n = uyeRepository.getUyeSayisi();

        for (int i = 0; i < n - 1; i++) {

            for (int j = 0; j < n - 1 - i; j++) {

                int gorev1 =
                        uyeRepository.indekstenGetir(j)
                                .getAktifGorevSayisi();

                int gorev2 =
                        uyeRepository.indekstenGetir(j + 1)
                                .getAktifGorevSayisi();

                if (gorev1 > gorev2) {
                    uyeRepository.yerDegistir(j, j + 1);
                }
            }
        }
    }

    // 8. ÜYE NUMARASINA GÖRE ARAMA
    public Uye uyeNoIleAra(int uyeNo) {
        return uyeRepository.uyeNoIleBul(uyeNo);
    }

    // 9. UYGUN ÜYELERİ GETİRME
    public Uye[] uygunUyeleriGetir() {

        int n = uyeRepository.getUyeSayisi();
        int uygunSayisi = 0;

        for (int i = 0; i < n; i++) {

            if (uyeRepository.indekstenGetir(i)
                    .getUygunlukDurumu()
                    == UygunlukDurumu.UYGUN) {

                uygunSayisi++;
            }
        }

        Uye[] sonuc = new Uye[uygunSayisi];
        int k = 0;

        for (int i = 0; i < n; i++) {

            Uye u = uyeRepository.indekstenGetir(i);

            if (u.getUygunlukDurumu()
                    == UygunlukDurumu.UYGUN) {

                sonuc[k] = u;
                k++;
            }
        }

        return sonuc;
    }

    // 10. ÇALIŞMA ALANINA GÖRE ÜYELERİ BULMA
    public Uye[] calismaAlaninaGoreUyeleriBul(
            String calismaAlani) {

        if (metinBosMu(calismaAlani)) {
            return new Uye[0];
        }

        int n = uyeRepository.getUyeSayisi();
        int eslesenSayisi = 0;

        for (int i = 0; i < n; i++) {

            if (metinEsitMiIgnoreCase(
                    uyeRepository.indekstenGetir(i)
                            .getCalismaAlani(),
                    calismaAlani)) {

                eslesenSayisi++;
            }
        }

        Uye[] sonuc = new Uye[eslesenSayisi];
        int k = 0;

        for (int i = 0; i < n; i++) {

            Uye u = uyeRepository.indekstenGetir(i);

            if (metinEsitMiIgnoreCase(
                    u.getCalismaAlani(), calismaAlani)) {

                sonuc[k] = u;
                k++;
            }
        }

        return sonuc;
    }

    // BOŞ METİN KONTROLÜ
    private boolean metinBosMu(String s) {

        if (s == null) {
            return true;
        }

        for (int i = 0; i < s.length(); i++) {

            char c = s.charAt(i);

            if (c != ' ' && c != '\t' &&
                c != '\n' && c != '\r') {

                return false;
            }
        }

        return true;
    }

    // BÜYÜK-KÜÇÜK HARF DUYARSIZ KARŞILAŞTIRMA
    private boolean metinEsitMiIgnoreCase(
            String s1, String s2) {

        if (s1 == null || s2 == null) {
            return false;
        }

        if (s1.length() != s2.length()) {
            return false;
        }

        for (int i = 0; i < s1.length(); i++) {

            if (kucukHarfeCevir(s1.charAt(i)) !=
                kucukHarfeCevir(s2.charAt(i))) {

                return false;
            }
        }

        return true;
    }

    // TÜRKÇE ALFABEYE GÖRE KARŞILAŞTIRMA
    private int metinKarsilastir(String s1, String s2) {

        if (s1 == null && s2 == null) return 0;
        if (s1 == null) return -1;
        if (s2 == null) return 1;

        int minUzunluk =
                (s1.length() < s2.length())
                ? s1.length() : s2.length();

        for (int i = 0; i < minUzunluk; i++) {

            int sira1 =
                    karakterSirasiBul(s1.charAt(i));

            int sira2 =
                    karakterSirasiBul(s2.charAt(i));

            if (sira1 != sira2) {
                return sira1 - sira2;
            }
        }

        return s1.length() - s2.length();
    }

    // KARAKTERİN TÜRKÇE ALFABEDEKİ SIRASINI BULMA
    private int karakterSirasiBul(char c) {

        char kucuk = kucukHarfeCevir(c);

        // Boşluk bütün harflerden önce gelir: "Ali Can" < "Alican"
        if (kucuk == ' ') {
            return -1;
        }

        for (int i = 0; i < TURKCE_ALFABE.length(); i++) {

            if (TURKCE_ALFABE.charAt(i) == kucuk) {
                return i;
            }
        }

        return 100 + (int) kucuk;
    }

    // TÜRKÇE KARAKTERLERİ KÜÇÜK HARFE ÇEVİRME
    private char kucukHarfeCevir(char c) {

        if (c == 'İ') return 'i';
        if (c == 'I') return 'ı';
        if (c == 'Ç') return 'ç';
        if (c == 'Ğ') return 'ğ';
        if (c == 'Ö') return 'ö';
        if (c == 'Ş') return 'ş';
        if (c == 'Ü') return 'ü';

        if (c >= 'A' && c <= 'Z') {
            return (char) (c + 32);
        }

        return c;
    }
}
