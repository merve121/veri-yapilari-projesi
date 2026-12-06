public class Main {

    public static void main(String[] args) {

        UyeYonetimi uyeYonetimi = new UyeYonetimi();

        GorevRepository gorevRepository = new GorevRepository();

        GorevAtamaServisi gorevAtamaServisi =
                new GorevAtamaServisi(
                        gorevRepository,
                        uyeYonetimi
                );

        GorevYonetimService gorevYonetimService =
                new GorevYonetimService(
                        gorevRepository,
                        gorevAtamaServisi
                );

        CalismaAlaniYonetimi calismaAlaniYonetimi =
                new CalismaAlaniYonetimi();

        System.out.println("CampusHub sistemine hos geldiniz!");
    }
}
