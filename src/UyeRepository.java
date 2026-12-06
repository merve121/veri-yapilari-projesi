public class UyeRepository {

    private Uye[] uyeler;
    private int uyeSayisi;

    public UyeRepository() {
        this.uyeler = new Uye[10];
        this.uyeSayisi = 0;
    }

    // Diziye yeni üye ekler
    public void kaydet(Uye uye) {

        if (uye == null) {
            return;
        }

        // Aynı üye numarası daha önce eklenmiş mi?
        if (indeksBul(uye.getUyeNo()) != -1) {
            return;
        }

        // Dizi doluysa kapasiteyi artır
        if (uyeSayisi == uyeler.length) {
            kapasiteArtir();
        }

        uyeler[uyeSayisi] = uye;
        uyeSayisi++;
    }

    // Üye numarasına göre indeks bulur
    public int indeksBul(int uyeNo) {

        for (int i = 0; i < uyeSayisi; i++) {

            if (uyeler[i].getUyeNo() == uyeNo) {
                return i;
            }
        }

        return -1;
    }

    // Üye numarasına göre üye bulur
    public Uye uyeNoIleBul(int uyeNo) {

        int indeks = indeksBul(uyeNo);

        if (indeks == -1) {
            return null;
        }

        return uyeler[indeks];
    }

    // İndekse göre üye siler
    public void indekstenSil(int silinecekIndeks) {

        if (silinecekIndeks < 0 ||
            silinecekIndeks >= uyeSayisi) {

            return;
        }

        // Sağdaki elemanları sola kaydır
        for (int i = silinecekIndeks; i < uyeSayisi - 1; i++) {

            uyeler[i] = uyeler[i + 1];
        }

        uyeler[uyeSayisi - 1] = null;

        uyeSayisi--;
    }

    // Bütün üyeleri döndürür
    public Uye[] tumunuGetir() {

        Uye[] sonuc = new Uye[uyeSayisi];

        for (int i = 0; i < uyeSayisi; i++) {

            sonuc[i] = uyeler[i];
        }

        return sonuc;
    }

    // İndeksteki üyeyi getirir
    public Uye indekstenGetir(int indeks) {

        if (indeks < 0 || indeks >= uyeSayisi) {
            return null;
        }

        return uyeler[indeks];
    }

    // İki üyenin yerini değiştirir
    public void yerDegistir(int i, int j) {

        if (i < 0 || i >= uyeSayisi ||
            j < 0 || j >= uyeSayisi) {

            return;
        }

        Uye gecici = uyeler[i];

        uyeler[i] = uyeler[j];

        uyeler[j] = gecici;
    }

    // Üye sayısını döndürür
    public int getUyeSayisi() {

        return uyeSayisi;
    }

    // Dizi kapasitesini manuel artırır
    private void kapasiteArtir() {

        Uye[] yeniDizi = new Uye[uyeler.length * 2];

        for (int i = 0; i < uyeSayisi; i++) {

            yeniDizi[i] = uyeler[i];
        }

        uyeler = yeniDizi;
    }
}
