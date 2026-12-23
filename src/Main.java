
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        CalismaAlaniYonetimi calismaAlaniYonetimi =
                new CalismaAlaniYonetimi();

        UyeYonetimi uyeYonetimi =
                new UyeYonetimi();

        uyeYonetimi.setCalismaAlaniYonetimi(
                calismaAlaniYonetimi);

        // Kayıtlı çalışma alanı ve üyeleri dosyadan yükle
        VeriDeposu.yukle(calismaAlaniYonetimi, uyeYonetimi);

        // Program kapanırken verileri dosyaya kaydet
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
                VeriDeposu.kaydet(calismaAlaniYonetimi, uyeYonetimi)));

        GorevRepository gorevRepository =
                new GorevRepository();

        GorevAtamaServisi gorevAtamaServisi =
                new GorevAtamaServisi(
                        gorevRepository,
                        uyeYonetimi);

        GorevYonetimService gorevYonetimService =
                new GorevYonetimService(
                        gorevRepository,
                        gorevAtamaServisi);

        SwingUtilities.invokeLater(() -> {

            CampusHubArayuz arayuz =
                    new CampusHubArayuz(
                            uyeYonetimi,
                            calismaAlaniYonetimi,
                            gorevYonetimService,
                            gorevAtamaServisi,
                            gorevRepository);

            arayuz.setVisible(true);
        });
    }
}

