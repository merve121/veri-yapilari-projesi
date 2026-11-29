public class CalismaAlani {
    private int alanId;
    private String alanAdi;
    private int uyeSayisi;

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

    public void uyeSayisiArtir() {
        this.uyeSayisi = this.uyeSayisi + 1;
    }

    public void uyeSayisiAzalt() {
        if (this.uyeSayisi > 0) {
            this.uyeSayisi = this.uyeSayisi - 1;
        }
    }
}
