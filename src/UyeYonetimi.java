public class UyeYonetimi {
    private UyeRepository uyeRepository;

    private static final String TURKCE_ALFABE = "abcçdefgğhıijklmnoöprsştuüvyz";

    public UyeYonetimi() {
        this.uyeRepository = new UyeRepository();
    }

    public UyeYonetimi(UyeRepository uyeRepository) {
        this.uyeRepository = uyeRepository;
    }

    public UyeRepository getUyeRepository() {
        return uyeRepository;
    }

    // 1. ÜYE EKLEME
    public boolean uyeEkle(Uye yeniUye) {
        if (yeniUye == null) {
            return false;
        }
        if (yeniUye.getUyeNo() <= 0 || metinBosMu(yeniUye.getAdSoyad())) {
            return false;
        }
        // Aynı üye numarasıyla kayıt varsa ekleme
        if (uyeRepository.uyeNoIleBul(yeniUye.getUyeNo()) != null) {
            return false;
        }
        uyeRepository.kaydet(yeniUye);
        return true;
    }

    // 2. ÜYE SİLME (Sadece aktif görevi olmayan üyeyi siler)
    public boolean uyeSil(int uyeNo) {
        int indeks = uyeRepository.indeksBul(uyeNo);
        if (indeks == -1) {
            return false;
        }

        Uye silinecekUye = uyeRepository.indekstenGetir(indeks);
        if (silinecekUye.getAktifGorevSayisi() > 0) {
            return false;
        }

        uyeRepository.indekstenSil(indeks);
        return true;
    }

    // 3. ÜYE BİLGİLERİNİ GÜNCELLEME
    public boolean uyeBilgileriniGuncelle(int uyeNo, String yeniAdSoyad) {
        Uye uye = uyeRepository.uyeNoIleBul(uyeNo);
        if (uye == null || metinBosMu(yeniAdSoyad)) {
            return false;
        }
        uye.setAdSoyad(yeniAdSoyad);
        return true;
    }

    public boolean uyeBilgileriniGuncelle(int uyeNo, String yeniAdSoyad, String yeniBolum, String yeniCalismaAlani) {
        Uye uye = uyeRepository.uyeNoIleBul(uyeNo);
        if (uye == null || metinBosMu(yeniAdSoyad)) {
            return false;
        }
        uye.setAdSoyad(yeniAdSoyad);
        if (!metinBosMu(yeniBolum)) {
            uye.setBolum(yeniBolum);
        }
        if (!metinBosMu(yeniCalismaAlani)) {
            uye.setCalismaAlani(yeniCalismaAlani);
        }
        return true;
    }

    // 4. UYGUNLUK DURUMUNU DEĞİŞTİRME
    public boolean uygunlukDurumuDegistir(int uyeNo, UygunlukDurumu yeniDurum) {
        Uye uye = uyeRepository.uyeNoIleBul(uyeNo);
        if (uye == null || yeniDurum == null) {
            return false;
        }
        uye.setUygunlukDurumu(yeniDurum);
        return true;
    }

    public boolean uygunlukDurumuDegistir(int uyeNo, boolean uygunMu) {
        UygunlukDurumu durum = uygunMu ? UygunlukDurumu.UYGUN : UygunlukDurumu.UYGUN_DEGIL;
        return uygunlukDurumuDegistir(uyeNo, durum);
    }

    // 5. ÜYELERİ LİSTELEME
    public Uye[] uyeleriListele() {
        return uyeRepository.tumunuGetir();
    }

    // 6. ÜYELERİ ADINA GÖRE SIRALAMA (Bubble Sort)
    public void uyeleriAdinaGoreSirala() {
        int n = uyeRepository.getUyeSayisi();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                String ad1 = uyeRepository.indekstenGetir(j).getAdSoyad();
                String ad2 = uyeRepository.indekstenGetir(j + 1).getAdSoyad();

                if (metinKarsilastir(ad1, ad2) > 0) {
                    uyeRepository.yerDegistir(j, j + 1);
                }
            }
        }
    }

    // 7. ÜYELERİ AKTİF GÖREV SAYISINA GÖRE SIRALAMA (Bubble Sort - Azdan Çoğa)
    public void uyeleriAktifGorevSayisinaGoreSirala() {
        int n = uyeRepository.getUyeSayisi();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                int gorev1 = uyeRepository.indekstenGetir(j).getAktifGorevSayisi();
                int gorev2 = uyeRepository.indekstenGetir(j + 1).getAktifGorevSayisi();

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

    // EKİP YARDIMCI METOTLARI (Uygun üyeler ve çalışma alanına göre üyeler)
    public Uye[] uygunUyeleriGetir() {
        int n = uyeRepository.getUyeSayisi();
        int uygunSayisi = 0;

        for (int i = 0; i < n; i++) {
            if (uyeRepository.indekstenGetir(i).getUygunlukDurumu() == UygunlukDurumu.UYGUN) {
                uygunSayisi++;
            }
        }

        Uye[] sonuc = new Uye[uygunSayisi];
        int k = 0;
        for (int i = 0; i < n; i++) {
            Uye u = uyeRepository.indekstenGetir(i);
            if (u.getUygunlukDurumu() == UygunlukDurumu.UYGUN) {
                sonuc[k] = u;
                k++;
            }
        }
        return sonuc;
    }

    public Uye[] calismaAlaninaGoreUyeleriBul(String calismaAlani) {
        if (metinBosMu(calismaAlani)) {
            return new Uye[0];
        }

        int n = uyeRepository.getUyeSayisi();
        int eslesenSayisi = 0;

        for (int i = 0; i < n; i++) {
            if (metinEsitMiIgnoreCase(uyeRepository.indekstenGetir(i).getCalismaAlani(), calismaAlani)) {
                eslesenSayisi++;
            }
        }

        Uye[] sonuc = new Uye[eslesenSayisi];
        int k = 0;
        for (int i = 0; i < n; i++) {
            Uye u = uyeRepository.indekstenGetir(i);
            if (metinEsitMiIgnoreCase(u.getCalismaAlani(), calismaAlani)) {
                sonuc[k] = u;
                k++;
            }
        }
        return sonuc;
    }

    // =========================================================================
    // HAZIR FONKSİYON YERİNE YAZILAN MANUEL YARDIMCI ALGORİTMALAR
    // =========================================================================

    // String.trim().isEmpty() yerine manuel boşluk kontrolü
    private boolean metinBosMu(String s) {
        if (s == null) {
            return true;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r') {
                return false;
            }
        }
        return true;
    }

    // String.equalsIgnoreCase() yerine manuel büyük/küçük harf duyarsız eşitlik kontrolü
    private boolean metinEsitMiIgnoreCase(String s1, String s2) {
        if (s1 == null || s2 == null) {
            return false;
        }
        if (s1.length() != s2.length()) {
            return false;
        }
        for (int i = 0; i < s1.length(); i++) {
            if (kucukHarfeCevir(s1.charAt(i)) != kucukHarfeCevir(s2.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // String.compareTo() yerine Türkçe karakter destekli alfabetik karşılaştırma
    private int metinKarsilastir(String s1, String s2) {
        if (s1 == null && s2 == null) return 0;
        if (s1 == null) return -1;
        if (s2 == null) return 1;

        int minUzunluk = (s1.length() < s2.length()) ? s1.length() : s2.length();

        for (int i = 0; i < minUzunluk; i++) {
            int sira1 = karakterSirasiBul(s1.charAt(i));
            int sira2 = karakterSirasiBul(s2.charAt(i));

            if (sira1 != sira2) {
                return sira1 - sira2;
            }
        }
        return s1.length() - s2.length();
    }

    // String.indexOf() yerine manuel alfabe sırası bulma
    private int karakterSirasiBul(char c) {
        char kucuk = kucukHarfeCevir(c);
        for (int i = 0; i < TURKCE_ALFABE.length(); i++) {
            if (TURKCE_ALFABE.charAt(i) == kucuk) {
                return i;
            }
        }
        return 100 + (int) kucuk;
    }

    // String.toLowerCase() yerine manuel küçük harfe çevirme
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
