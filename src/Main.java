import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> baslat());
    }

    private static void baslat() {

        // Onay pencerelerinin butonları Türkçe görünsün
        UIManager.put("OptionPane.yesButtonText", "Evet");
        UIManager.put("OptionPane.noButtonText", "Hayır");
        UIManager.put("OptionPane.okButtonText", "Tamam");
        UIManager.put("OptionPane.cancelButtonText", "Vazgeç");

        CalismaAlaniYonetimi calismaAlaniYonetimi =
                new CalismaAlaniYonetimi();

        UyeYonetimi uyeYonetimi = new UyeYonetimi();
        uyeYonetimi.setCalismaAlaniYonetimi(calismaAlaniYonetimi);

        GorevRepository gorevRepository = new GorevRepository();

        GorevAtamaServisi gorevAtamaServisi =
                new GorevAtamaServisi(gorevRepository, uyeYonetimi);

        GorevYonetimService gorevYonetimService =
                new GorevYonetimService(
                        gorevRepository, gorevAtamaServisi);

        VeriDeposu veriDeposu = new VeriDeposu(
                calismaAlaniYonetimi, uyeYonetimi,
                gorevRepository, gorevAtamaServisi);

        // İlk açılış: dosyadaki veriler topluca veri yapılarına yüklenir
        try {
            veriDeposu.yukle();

        } catch (IOException e) {
            // Boş veriyle açılıp dosyanın üzerine yazmamak için çık
            JOptionPane.showMessageDialog(null,
                    "Veri dosyaları okunamadı, program kapatılıyor.");
            System.exit(1);
        }

        CampusHubArayuz arayuz = new CampusHubArayuz(
                uyeYonetimi, calismaAlaniYonetimi,
                gorevYonetimService, gorevAtamaServisi, veriDeposu);

        arayuz.setVisible(true);

        if (veriDeposu.getAtlananSatir() > 0) {
            JOptionPane.showMessageDialog(arayuz,
                    veriDeposu.getAtlananSatir()
                    + " bozuk satır yüklenemedi. Değişiklik yapmadan önce"
                    + " .chub dosyalarını yedekleyin.");
        }
    }
}
