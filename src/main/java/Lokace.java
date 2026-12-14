import java.util.List;

public class Lokace extends HerniObjekt {

    private final String popis;
    private final String sousedniLokality;
    private final String podminkaVstupu;
    private boolean kabinetOtevren;

    public Lokace(
            String lokalitaId,
            String nazev,
            String popis,
            String sousedniLokality,
            String podminkaVstupu) {

        super(lokalitaId, nazev);
        this.popis = popis;
        this.sousedniLokality = sousedniLokality;
        this.podminkaVstupu = podminkaVstupu;
        this.kabinetOtevren = false;
    }

    public String getLokalitaId() {
        return getId();
    }

    public String getPopis() {
        return popis;
    }

    public String getSousedniLokality() {
        return sousedniLokality;
    }

    public String getPodminkaVstupu() {
        return podminkaVstupu;
    }

    public void prepniStavKabinetu() {
        if (!getLokalitaId().equalsIgnoreCase("kabinet")) {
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

    void obnovStavKabinetu(boolean otevren) {
        kabinetOtevren = otevren;
    }

    public boolean lzeVstoupit(NPC dozorce, int den, String odkud) {
        if (!getLokalitaId().equalsIgnoreCase("zkousejici_trida")) {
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

    public boolean lzeOpustit(List<Predmet> inventar, List<Predmet> katalogPredmetu) {
        if (!getLokalitaId().equalsIgnoreCase("zkousejici_trida")) {
            return true;
        }

        boolean maZasedaciPoradek = inventar.stream()
                .anyMatch(predmet -> predmet.getId().equalsIgnoreCase("zasedaci_poradek"));

        if (!maZasedaciPoradek) {
            return true;
        }

        Predmet poradek = katalogPredmetu.stream()
                .filter(predmet -> predmet.getId().equalsIgnoreCase("zasedaci_poradek"))
                .findFirst()
                .orElse(null);

        if (poradek == null || !poradek.jeZasedaciPoradekVracen()) {
            System.out.println("Zasedací pořádek není v původním stavu.");
            return false;
        }

        return true;
    }
}
