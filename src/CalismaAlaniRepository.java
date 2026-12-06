
public boolean guncelle(int alanId, String yeniAd) {

    if (metinBosMu(yeniAd)) {
        return false;
    }

    CalismaAlani bulunan = idIleBul(alanId);

    if (bulunan == null) {
        return false;
    }

    // Başka bir çalışma alanında aynı isim var mı?
    CalismaAlani ayniAd = adaGoreBul(yeniAd);

    if (ayniAd != null && ayniAd != bulunan) {
        return false;
    }

    // Üyesi olan alanın adı değiştirilemez.
    if (bulunan.getUyeSayisi() > 0 &&
        !metinEsitMiIgnoreCase(
            bulunan.getAlanAdi(), yeniAd)) {

        return false;
    }

    bulunan.setAlanAdi(yeniAd);

    return true;
}

