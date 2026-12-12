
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
            System.out.println("Tuto lokaci nelze odemknout.");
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

    public boolean lzeVstoupit(NPC dozorce, int den) {

        if (lokalitaId.equalsIgnoreCase("zkousejici_trida")) {

            if (den >= 2) {
                return true;
            }

            return dozorce != null && dozorce.jeOdlakan();
        }

        return true;
    }

    public String getLokalitaId() {
        return lokalitaId;
    }

    public String getNazev() {
        return nazev;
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
}
