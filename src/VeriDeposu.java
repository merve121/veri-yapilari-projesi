import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

// Çalışma alanlarını ve üyeleri dosyaya kaydeder / dosyadan yükler.
// Dosyalar programın çalıştığı klasörde oluşur: alanlar.txt, uyeler.txt
// Ayırma, sayıya çevirme, temizleme işlemleri hazır fonksiyon
// kullanılmadan karakter karakter elle yapılır.
public class VeriDeposu {

    private static final String ALAN_DOSYASI = "alanlar.txt";
    private static final String UYE_DOSYASI = "uyeler.txt";

    // Programdan çıkarken çağrılır
    public static void kaydet(CalismaAlaniYonetimi alanYonetimi,
                              UyeYonetimi uyeYonetimi) {
        try {
            OutputStreamWriter alanYazici = new OutputStreamWriter(
                    new FileOutputStream(ALAN_DOSYASI), "UTF-8");

            CalismaAlani[] alanlar =
                    alanYonetimi.calismaAlanlariniGetir();

            for (int i = 0; i < alanlar.length; i++) {
                String satir = "" + alanlar[i].getAlanId()
                        + '\t' + temizle(alanlar[i].getAlanAdi())
                        + '\n';
                alanYazici.write(satir);
            }
            alanYazici.close();

            OutputStreamWriter uyeYazici = new OutputStreamWriter(
                    new FileOutputStream(UYE_DOSYASI), "UTF-8");

            Uye[] uyeler = uyeYonetimi.getUyeRepository().tumunuGetir();

            for (int i = 0; i < uyeler.length; i++) {
                Uye u = uyeler[i];

                String durum = "UYGUN_DEGIL";
                if (u.isUygun()) {
                    durum = "UYGUN";
                }

                String satir = "" + u.getUyeNo()
                        + '\t' + temizle(u.getAdSoyad())
                        + '\t' + temizle(u.getBolum())
                        + '\t' + temizle(u.getCalismaAlani())
                        + '\t' + durum
                        + '\n';
                uyeYazici.write(satir);
            }
            uyeYazici.close();

        } catch (IOException e) {
            System.out.println("Veriler kaydedilemedi.");
        }
    }

    // Program açılırken çağrılır (önce alanlar, sonra üyeler yüklenmeli)
    public static void yukle(CalismaAlaniYonetimi alanYonetimi,
                             UyeYonetimi uyeYonetimi) {

        // ÇALIŞMA ALANLARI
        String icerik = dosyaOku(ALAN_DOSYASI);
        String[] alan = new String[2];
        int alanIndeks = 0;
        String parca = "";

        for (int i = 0; i < icerik.length(); i++) {
            char c = icerik.charAt(i);

            if (c == '\t') {
                if (alanIndeks < alan.length) {
                    alan[alanIndeks] = parca;
                }
                alanIndeks++;
                parca = "";

            } else if (c == '\n') {
                if (alanIndeks < alan.length) {
                    alan[alanIndeks] = parca;
                }
                alanIndeks++;

                if (alanIndeks >= 2) {
                    int id = sayiyaCevir(alan[0]);
                    if (id > 0) {
                        alanYonetimi.calismaAlaniEkle(id, alan[1]);
                    }
                }
                alanIndeks = 0;
                parca = "";

            } else if (c != '\r') {
                parca = parca + c;
            }
        }

        // ÜYELER
        icerik = dosyaOku(UYE_DOSYASI);
        String[] uyeBilgi = new String[5];
        alanIndeks = 0;
        parca = "";

        for (int i = 0; i < icerik.length(); i++) {
            char c = icerik.charAt(i);

            if (c == '\t') {
                if (alanIndeks < uyeBilgi.length) {
                    uyeBilgi[alanIndeks] = parca;
                }
                alanIndeks++;
                parca = "";

            } else if (c == '\n') {
                if (alanIndeks < uyeBilgi.length) {
                    uyeBilgi[alanIndeks] = parca;
                }
                alanIndeks++;

                if (alanIndeks >= 5) {
                    int no = sayiyaCevir(uyeBilgi[0]);

                    if (no > 0) {
                        Uye uye = new Uye(no, uyeBilgi[1],
                                uyeBilgi[2], uyeBilgi[3]);

                        // "UYGUN_DEGIL" ifadesi "UYGUN"dan uzundur
                        if (uyeBilgi[4].length() > 5) {
                            uye.setUygunlukDurumu(
                                    UygunlukDurumu.UYGUN_DEGIL);
                        }

                        // uyeEkle çalışma alanının üye sayısını da artırır
                        uyeYonetimi.uyeEkle(uye);
                    }
                }
                alanIndeks = 0;
                parca = "";

            } else if (c != '\r') {
                parca = parca + c;
            }
        }
    }

    // Dosyanın tamamını karakter karakter okuyup metin olarak döndürür
    // Dosya yoksa boş metin döner
    private static String dosyaOku(String dosyaAdi) {

        String sonuc = "";

        try {
            InputStreamReader okuyucu = new InputStreamReader(
                    new FileInputStream(dosyaAdi), "UTF-8");

            int karakter = okuyucu.read();

            while (karakter != -1) {
                sonuc = sonuc + (char) karakter;
                karakter = okuyucu.read();
            }

            okuyucu.close();

        } catch (IOException e) {
            return "";
        }

        return sonuc;
    }

    // Metni sayıya manuel çevirir, hatalıysa -1 döndürür
    private static int sayiyaCevir(String metin) {

        if (metin == null || metin.length() == 0) {
            return -1;
        }

        int sonuc = 0;

        for (int i = 0; i < metin.length(); i++) {
            char c = metin.charAt(i);

            if (c < '0' || c > '9') {
                return -1;
            }

            sonuc = sonuc * 10 + (c - '0');
        }

        return sonuc;
    }

    // Ayraç ve satır sonu karakterlerini boşlukla değiştirir
    private static String temizle(String metin) {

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
}
