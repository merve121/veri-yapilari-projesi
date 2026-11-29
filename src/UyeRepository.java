public class UyeRepository {
    private Uye[] uyeler;
    private int uyeSayisi;

    public UyeRepository() {
        this.uyeler = new Uye[10];
        this.uyeSayisi = 0;
    }

    // Diziye yeni üye ekler, kapasite dolduysa diziyi manuel büyütür
    public void kaydet(Uye uye) {
        if (uyeSayisi == uyeler.length) {
            kapasiteArtir();
        }
        uyeler[uyeSayisi] = uye;
        uyeSayisi++;
    }

    // Üye numarasına göre dizideki indeksi bulur, bulunamazsa -1 döndürür
    public int indeksBul(int uyeNo) {
        for (int i = 0; i < uyeSayisi; i++) {
            if (uyeler[i].getUyeNo() == uyeNo) {
                return i;
            }
        }
        return -1;
    }

    // Üye numarasına göre nesneyi döndürür
    public Uye uyeNoIleBul(int uyeNo) {
        int indeks = indeksBul(uyeNo);
        if (indeks == -1) {
            return null;
        }
        return uyeler[indeks];
    }

    // Verilen indeksteki üyeyi siler ve sağdaki elemanları sola kaydırır
    public void indekstenSil(int silinecekIndeks) {
        if (silinecekIndeks < 0 || silinecekIndeks >= uyeSayisi) {
            return;
        }
        for (int i = silinecekIndeks; i < uyeSayisi - 1; i++) {
            uyeler[i] = uyeler[i + 1];
        }
        uyeler[uyeSayisi - 1] = null;
        uyeSayisi--;
    }

    // Null eleman içermeyen, yalnızca kayıtlı üyelerden oluşan dizi döndürür
    public Uye[] tumunuGetir() {
        Uye[] sonuc = new Uye[uyeSayisi];
        for (int i = 0; i < uyeSayisi; i++) {
            sonuc[i] = uyeler[i];
        }
        return sonuc;
    }

    // Sıralama ve sorgulama için indeks tabanlı erişim
    public Uye indekstenGetir(int indeks) {
        if (indeks < 0 || indeks >= uyeSayisi) {
            return null;
        }
        return uyeler[indeks];
    }

    // Sıralama algoritmaları için iki elemanın yerini değiştirir
    public void yerDegistir(int i, int j) {
        if (i < 0 || i >= uyeSayisi || j < 0 || j >= uyeSayisi) {
            return;
        }
        Uye gecici = uyeler[i];
        uyeler[i] = uyeler[j];
        uyeler[j] = gecici;
    }

    public int getUyeSayisi() {
        return uyeSayisi;
    }

    // Arrays.copyOf() yerine manuel dizi büyütme
    private void kapasiteArtir() {
        Uye[] yeniDizi = new Uye[uyeler.length * 2];
        for (int i = 0; i < uyeSayisi; i++) {
            yeniDizi[i] = uyeler[i];
        }
        uyeler = yeniDizi;
    }
}
