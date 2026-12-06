public class Main {

    public static void main(String[] args) {

        UyeYonetimi uyeYonetimi = new UyeYonetimi();

        GorevRepository gorevRepository = new GorevRepository();

        GorevYonetimService gorevYonetimService =
                new GorevYonetimService(gorevRepository);

        GorevAtamaServisi gorevAtamaServisi =
                new GorevAtamaServisi(gorevRepository, uyeYonetimi);

        CalismaAlaniYonetimi calismaAlaniYonetimi =
                new CalismaAlaniYonetimi();

        System.out.println("CampusHub sistemine hos geldiniz!");
    }
}
