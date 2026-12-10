
import java.util.ArrayList;

public class Hrac {

    String aktualniLokalita;
    ArrayList<Predmet> inventar;

    public Hrac() {
        aktualniLokalita = "hala";
        inventar = new ArrayList<>();
    }

    public void pridejPredmet(Predmet predmet) {
        inventar.add(predmet);
        System.out.println("Získal jsi: " + predmet.nazev);
    }

    public boolean maPredmet(String nazev) {
        for (Predmet predmet : inventar) {
            if (predmet.nazev.equalsIgnoreCase(nazev)) {
                return true;
            }
        }

        return false;
    }

    public void vypisInventar() {
        System.out.println("Tvůj inventář:");

        if (inventar.isEmpty()) {
            System.out.println("Inventář je prázdný.");
            return;
        }

        for (Predmet predmet : inventar) {
            System.out.println("- " + predmet.nazev);
        }
    }
}
