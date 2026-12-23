public class CalismaAlani {

    private int alanId;
    private String alanAdi;
    private int uyeSayisi;

    // Constructor
    public CalismaAlani(int alanId, String alanAdi) {
        this.alanId = alanId;
        this.alanAdi = alanAdi;
        this.uyeSayisi = 0;
    }

    public int getAlanId() {
        return alanId;
    }

    public void setAlanId(int alanId) {
        this.alanId = alanId;
    }

    public String getAlanAdi() {
        return alanAdi;
    }

    public void setAlanAdi(String alanAdi) {
        this.alanAdi = alanAdi;
    }

    public int getUyeSayisi() {
        return uyeSayisi;
    }

    public void setUyeSayisi(int uyeSayisi) {
        if (uyeSayisi >= 0) {
            this.uyeSayisi = uyeSayisi;
        }
    }

    // Üye eklenince sayıyı artırır
    public void uyeSayisiArtir() {
        uyeSayisi = uyeSayisi + 1;
    }

    // Üye silinince sayıyı azaltır
    public void uyeSayisiAzalt() {
        if (uyeSayisi > 0) {
            uyeSayisi = uyeSayisi - 1;
        }
    }
}




