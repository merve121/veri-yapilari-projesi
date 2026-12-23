import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

// Bütün verileri projeye özel .chub uzantılı metin dosyalarında tutar.
//
// Açılışta : dosyalardaki veriler topluca veri yapılarına yüklenir.
// Değişiklikte: veri yapılarındaki verilerin tamamı dosyalara baştan yazılır.
//
// Her satır bir kayıttır, alanlar TAB karakteri ile ayrılır.
// Ayırma ve sayıya çevirme karakter karakter elle yapılır.
public class VeriDeposu {

    private static final String ALAN_DOSYASI = "alanlar.chub";
    private static final String UYE_DOSYASI = "uyeler.chub";
    private static final String GOREV_DOSYASI = "gorevler.chub";

    private CalismaAlaniYonetimi alanYonetimi;
    private UyeYonetimi uyeYonetimi;
    private GorevRepository gorevRepository;
    private GorevAtamaServisi atamaServisi;

    // Yüklenirken bozuk olduğu için atlanan satır sayısı
    private int atlananSatir;

    public VeriDeposu(CalismaAlaniYonetimi alanYonetimi,
                      UyeYonetimi uyeYonetimi,
                      GorevRepository gorevRepository,
                      GorevAtamaServisi atamaServisi) {

        this.alanYonetimi = alanYonetimi;
        this.uyeYonetimi = uyeYonetimi;
        this.gorevRepository = gorevRepository;
        this.atamaServisi = atamaServisi;
        this.atlananSatir = 0;
    }

    public int getAtlananSatir() {
        return atlananSatir;
    }

    // ==================== KAYDETME ====================

    // Her ekleme, silme ve güncellemeden sonra çağrılır.
    // Başarılıysa true döner.
    public boolean kaydet() {

        try {
            alanlariYaz();
            uyeleriYaz();
            gorevleriYaz();
            return true;

        } catch (IOException e) {
            return false;
        }
    }

    private void alanlariYaz() throws IOException {

        CalismaAlani[] alanlar = alanYonetimi.calismaAlanlariniGetir();
        OutputStreamWriter yazici = yaziciAc(ALAN_DOSYASI);

        for (int i = 0; i < alanlar.length; i++) {
            yazici.write(alanlar[i].getAlanId()
                    + "\t" + temizle(alanlar[i].getAlanAdi())
                    + "\n");
        }

        yazici.close();
    }

    private void uyeleriYaz() throws IOException {

        Uye[] uyeler = uyeYonetimi.uyeleriListele();
        OutputStreamWriter yazici = yaziciAc(UYE_DOSYASI);

        for (int i = 0; i < uyeler.length; i++) {

            Uye u = uyeler[i];
            String durum = u.isUygun() ? "UYGUN" : "UYGUN_DEGIL";

            // Aktif görev sayısı yazılmaz, görevler yüklenirken hesaplanır
            yazici.write(u.getUyeNo()
                    + "\t" + temizle(u.getAdSoyad())
                    + "\t" + temizle(u.getBolum())
                    + "\t" + temizle(u.getCalismaAlani())
                    + "\t" + durum
                    + "\n");
        }

        yazici.close();
    }

    private void gorevleriYaz() throws IOException {

        Gorev[] gorevler = gorevRepository.tumunuGetir();
        OutputStreamWriter yazici = yaziciAc(GOREV_DOSYASI);

        for (int i = 0; i < gorevler.length; i++) {

            Gorev g = gorevler[i];

            // Sorumlu numaraları virgülle ayrılır: 3,10,12
            // Sorumlusu olmayan görev için 0 yazılır
            Uye[] sorumlular = g.getSorumlular();
            String sorumluNolar = "";

            for (int j = 0; j < sorumlular.length; j++) {
                if (j > 0) {
                    sorumluNolar = sorumluNolar + ",";
                }
                sorumluNolar = sorumluNolar + sorumlular[j].getUyeNo();
            }

            if (sorumlular.length == 0) {
                sorumluNolar = "0";
            }

            yazici.write(g.getGorevId()
                    + "\t" + temizle(g.getGorevAdi())
                    + "\t" + temizle(g.getAciklama())
                    + "\t" + g.getGun()
                    + "\t" + g.getAy()
                    + "\t" + g.getYil()
                    + "\t" + g.getDurum()
                    + "\t" + sorumluNolar
                    + "\n");
        }

        yazici.close();
    }

    // ==================== YÜKLEME ====================

    // Program açılırken bir kez çağrılır.
    // Sıra önemli: üyeler alanlara, görevler üyelere bağlıdır.
    public void yukle() throws IOException {

        atlananSatir = 0;
        dosyaYukle(ALAN_DOSYASI, 2);
        dosyaYukle(UYE_DOSYASI, 5);
        dosyaYukle(GOREV_DOSYASI, 8);
    }

    // Dosyayı karakter karakter okur, her satırı alanlarına ayırır
    private void dosyaYukle(String dosyaAdi, int alanSayisi)
            throws IOException {

        // İlk çalıştırmada dosya henüz yoktur
        if (!new File(dosyaAdi).exists()) {
            return;
        }

        InputStreamReader okuyucu = new InputStreamReader(
                new FileInputStream(dosyaAdi), "UTF-8");

        String[] alanlar = new String[alanSayisi];
        int indeks = 0;
        String parca = "";
        boolean bitti = false;

        while (!bitti) {

            int okunan = okuyucu.read();
            char c = (char) okunan;

            if (okunan == -1 || c == '\n') {

                // Tamamen boş satır kayıt değildir
                if (indeks > 0 || parca.length() > 0) {

                    if (indeks < alanSayisi) {
                        alanlar[indeks] = parca;
                    }
                    indeks++;

                    if (indeks != alanSayisi ||
                        !kayitEkle(dosyaAdi, alanlar)) {

                        atlananSatir++;
                    }
                }

                indeks = 0;
                parca = "";
                bitti = (okunan == -1);

            } else if (c == '\t') {

                if (indeks < alanSayisi) {
                    alanlar[indeks] = parca;
                }
                indeks++;
                parca = "";

            } else if (c != '\r') {
                parca = parca + c;
            }
        }

        okuyucu.close();
    }

    private boolean kayitEkle(String dosyaAdi, String[] alanlar) {

        if (esitMi(dosyaAdi, ALAN_DOSYASI)) {
            return alanYonetimi.calismaAlaniEkle(
                    sayiyaCevir(alanlar[0]), alanlar[1]);
        }

        if (esitMi(dosyaAdi, UYE_DOSYASI)) {
            return uyeKaydiEkle(alanlar);
        }

        return gorevKaydiEkle(alanlar);
    }

    private boolean uyeKaydiEkle(String[] alanlar) {

        Uye uye = new Uye(sayiyaCevir(alanlar[0]),
                alanlar[1], alanlar[2], alanlar[3]);

        if (!esitMi(alanlar[4], "UYGUN")) {
            uye.setUygunlukDurumu(UygunlukDurumu.UYGUN_DEGIL);
        }

        // uyeEkle, çalışma alanının üye sayısını da artırır
        return uyeYonetimi.uyeEkle(uye);
    }

    private boolean gorevKaydiEkle(String[] alanlar) {

        int id = sayiyaCevir(alanlar[0]);
        int durum = sayiyaCevir(alanlar[6]);

        if (gorevRepository.gorevBul(id) != null ||
            durum < 0 || durum > 2) {

            return false;
        }

        Gorev gorev;

        try {
            gorev = new Gorev(id, alanlar[1], alanlar[2],
                    sayiyaCevir(alanlar[3]),
                    sayiyaCevir(alanlar[4]),
                    sayiyaCevir(alanlar[5]));

        } catch (IllegalArgumentException e) {
            return false;
        }

        gorev.durumDegistir(durum);
        gorevRepository.gorevEkle(gorev);

        sorumlulariYukle(gorev, alanlar[7]);

        return true;
    }

    // "3,10,12" metnini elle ayırır, atama kayıtlarını ve
    // üyelerin aktif görev sayılarını yeniden kurar
    private void sorumlulariYukle(Gorev gorev, String nolar) {

        String parca = "";

        for (int i = 0; i <= nolar.length(); i++) {

            if (i == nolar.length() || nolar.charAt(i) == ',') {

                Uye uye = uyeYonetimi.uyeNoIleAra(
                        sayiyaCevir(parca));

                if (uye != null) {
                    atamaServisi.kayitliAtamayiYukle(gorev, uye);
                }
                parca = "";

            } else {
                parca = parca + nolar.charAt(i);
            }
        }
    }

    // ==================== YARDIMCILAR ====================

    // Dosyayı sıfırdan yazmak üzere açar
    private OutputStreamWriter yaziciAc(String dosyaAdi)
            throws IOException {

        return new OutputStreamWriter(
                new FileOutputStream(dosyaAdi), "UTF-8");
    }

    // Kayıt biçimini bozacak TAB ve satır sonlarını boşluğa çevirir
    private String temizle(String metin) {

        if (metin == null) {
            return "";
        }

        String sonuc = "";

        for (int i = 0; i < metin.length(); i++) {

            char c = metin.charAt(i);

            if (c == '\t' || c == '\n' || c == '\r') {
                sonuc = sonuc + ' ';
            } else {
                sonuc = sonuc + c;
            }
        }

        return sonuc;
    }

    // ==================== METİN METOTLARI ====================
    // Hazır metotlar (trim, equals, contains, toLowerCase, parseInt ...)
    // yerine elle yazıldı. Yalnızca length() ve charAt() kullanılır.
    // Arayüz de bu metotları kullanır.

    // Metin boş mu veya sadece boşluklardan mı oluşuyor?
    public static boolean bosMu(String metin) {

        if (metin == null) {
            return true;
        }

        for (int i = 0; i < metin.length(); i++) {
            if (!boslukMu(metin.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    // Baştaki ve sondaki boşlukları atar (trim yerine)
    public static String kirp(String metin) {

        if (metin == null) {
            return "";
        }

        int bas = 0;
        int son = metin.length() - 1;

        while (bas <= son && boslukMu(metin.charAt(bas))) {
            bas++;
        }

        while (son >= bas && boslukMu(metin.charAt(son))) {
            son--;
        }

        String sonuc = "";

        for (int i = bas; i <= son; i++) {
            sonuc = sonuc + metin.charAt(i);
        }

        return sonuc;
    }

    // İki metin birebir aynı mı? (equals yerine)
    public static boolean esitMi(String a, String b) {

        if (a == null || b == null) {
            return false;
        }

        if (a.length() != b.length()) {
            return false;
        }

        for (int i = 0; i < a.length(); i++) {
            if (a.charAt(i) != b.charAt(i)) {
                return false;
            }
        }

        return true;
    }

    // aranan, metnin içinde geçiyor mu? Büyük-küçük harf fark etmez
    // (toLowerCase + contains yerine)
    public static boolean iceriyorMu(String metin, String aranan) {

        if (metin == null || aranan == null) {
            return false;
        }

        // Aranan metni her başlangıç noktasından tek tek dene
        for (int i = 0; i <= metin.length() - aranan.length(); i++) {

            int j = 0;

            while (j < aranan.length() &&
                   kucukHarf(metin.charAt(i + j))
                   == kucukHarf(aranan.charAt(j))) {
                j++;
            }

            if (j == aranan.length()) {
                return true;
            }
        }

        return false;
    }

    // Metni sayıya çevirir (parseInt yerine).
    // Rakam dışı karakter varsa, boşsa veya int sınırını aşarsa -1 döner.
    public static int sayiyaCevir(String metin) {

        if (metin == null || metin.length() == 0) {
            return -1;
        }

        int sonuc = 0;

        for (int i = 0; i < metin.length(); i++) {

            char c = metin.charAt(i);

            if (c < '0' || c > '9') {
                return -1;
            }

            int rakam = c - '0';

            // int en fazla 2147483647 olabilir, taşmayı önle
            if (sonuc > (2147483647 - rakam) / 10) {
                return -1;
            }

            sonuc = sonuc * 10 + rakam;
        }

        return sonuc;
    }

    // Türkçe karakterlere uygun küçük harf çevirimi
    public static char kucukHarf(char c) {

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

    private static boolean boslukMu(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }
}
