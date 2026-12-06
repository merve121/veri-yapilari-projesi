public class Main {

    public static void main(String[] args) {

        // Çalışma alanı yönetimini oluştur
        CalismaAlaniYonetimi calismaAlaniYonetimi =
                new CalismaAlaniYonetimi();

        // Üye yönetimini oluştur
        UyeYonetimi uyeYonetimi =
                new UyeYonetimi();

        // Üye yönetimine çalışma alanı yönetimini bağla
        uyeYonetimi.setCalismaAlaniYonetimi(
                calismaAlaniYonetimi);

        // Görev deposunu oluştur
        GorevRepository gorevRepository =
                new GorevRepository();

        // Görev atama servisini oluştur
        GorevAtamaServisi gorevAtamaServisi =
                new GorevAtamaServisi(
                        gorevRepository,
                        uyeYonetimi);

        // Görev yönetim servisini oluştur
        GorevYonetimService gorevYonetimService =
                new GorevYonetimService(
                        gorevRepository,
                        gorevAtamaServisi);

        System.out.println(
                "CampusHub sistemine hos geldiniz!");
    }
}
