
public class CalismaAlani {

    private int alanId;
    private String alanAdi;
    private int uyeSayisi;

    public CalismaAlani(int alanId, String alanAdi) {

        if (alanId <= 0) {
            throw new IllegalArgumentException(
                "Alan ID pozitif olmalidir!"
            );
        }

        if (metinBosMu(alanAdi)) {
            throw new IllegalArgumentException(
                "Alan adi bos olamaz!"
            );
        }

        this.alanId = alanId;
        this.alanAdi = alanAdi;
        this.uyeSayisi = 0;
    }

    public int getAlanId() {
        return alanId;
    }

    public void setAlanId(int alanId) {
        if (alanId > 0) {
            this.alanId = alanId;
        }
    }

    public String getAlanAdi() {
        return alanAdi;
    }

    public void setAlanAdi(String alanAdi) {
        if (!metinBosMu(alanAdi)) {
            this.alanAdi = alanAdi;
        }
    }

    public int getUyeSayisi() {
        return uyeSayisi;
    }

    public void setUyeSayisi(int uyeSayisi) {
        if (uyeSayisi >= 0) {
            this.uyeSayisi = uyeSayisi;
        }
    }

    public void uyeSayisiArtir() {
        uyeSayisi = uyeSayisi + 1;
    }

    public void uyeSayisiAzalt() {
        if (uyeSayisi > 0) {
            uyeSayisi = uyeSayisi - 1;
        }
    }

    private boolean metinBosMu(String metin) {

        if (metin == null || metin.length() == 0) {
            return true;
        }

        for (int i = 0; i < metin.length(); i++) {

            char karakter = metin.charAt(i);

            if (karakter != ' ' &&
                karakter != '\t' &&
                karakter != '\n' &&
                karakter != '\r') {

                return false;
            }
        }

        return true;
    }
}


