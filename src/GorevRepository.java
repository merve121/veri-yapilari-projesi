import java.util.ArrayList;

public class GorevRepository {

    private ArrayList<Gorev> gorevler = new ArrayList<>();

    // Görev ekleme
    public void gorevEkle(Gorev gorev) {
        gorevler.add(gorev);
    }

    // Tüm görevleri listeleme
    public ArrayList<Gorev> gorevleriGetir() {
        return gorevler;
    }

    // ID ile görev bulma
    public Gorev gorevBul(int id) {
        for (Gorev gorev : gorevler) {
            if (gorev.getGorevId() == id) {
                return gorev;
            }
        }
        return null;
    }
}
