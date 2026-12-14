
import java.util.ArrayList;

public class Lokace {

    String lokalitaId;
    String nazev;
    String popis;
    String sousedniLokality;
    String podminkaVstupu;

    private boolean kabinetOtevren;

    public Lokace(
            String lokalitaId,
            String nazev,
            String popis,
            String sousedniLokality,
            String podminkaVstupu) {

        this.lokalitaId = lokalitaId;
        this.nazev = nazev;
        this.popis = popis;
        this.sousedniLokality = sousedniLokality;
        this.podminkaVstupu = podminkaVstupu;
        this.kabinetOtevren = false;
    }

    public void prepniStavKabinetu() {

        if (!lokalitaId.equalsIgnoreCase("kabinet")) {
            return;
        }

        kabinetOtevren = !kabinetOtevren;

        if (kabinetOtevren) {
            System.out.println("Odemkl jsi kabinet.");
        } else {
            System.out.println("Zamkl jsi kabinet.");
        }
    }

    public boolean jeKabinetOtevren() {
        return kabinetOtevren;
    }

    public boolean lzeVstoupit(NPC dozorce, int den, String odkud) {

        if (!lokalitaId.equalsIgnoreCase("zkousejici_trida")) {
            return true;
        }

        if (den >= 2 && !odkud.equalsIgnoreCase("trida")) {
            System.out.println("Tudy se do zkoušející třídy nedostaneš.");
            return false;
        }

        if (den == 1 && (dozorce == null || !dozorce.jeOdlakan())) {
            System.out.println("Dozorce ti zastoupil cestu.");
            return false;
        }

        return true;
    }

    public boolean lzeOpustit(
            ArrayList<Predmet> inventar,
            ArrayList<Predmet> katalogPredmetu) {

        if (!lokalitaId.equalsIgnoreCase("zkousejici_trida")) {
            return true;
        }

        boolean maZasedaciPoradek = inventar.stream()
                .anyMatch(p -> p.predmetId.equalsIgnoreCase("zasedaci_poradek"));

        if (!maZasedaciPoradek) {
            return true;
        }

        Predmet poradek = katalogPredmetu.stream()
                .filter(p -> p.predmetId.equalsIgnoreCase("zasedaci_poradek"))
                .findFirst()
                .orElse(null);

        if (poradek == null || !poradek.jeZasedaciPoradekVracen()) {
            System.out.println("Zasedací pořádek není v původním stavu.");
            return false;
        }

        return true;
    }
}
