public class Lokace {

    String lokalitaId;
    String nazev;
    String popis;
    String sousedniLokality;
    String podminkaVstupu;

    public Lokace(String lokalitaId, String nazev, String popis,
                  String sousedniLokality, String podminkaVstupu) {

        this.lokalitaId = lokalitaId;
        this.nazev = nazev;
        this.popis = popis;
        this.sousedniLokality = sousedniLokality;
        this.podminkaVstupu = podminkaVstupu;
    }

    public boolean jeSousedniLokace(Lokace cil) {

        String[] sousedi = sousedniLokality.split(";");

        for (String soused : sousedi) {
            if (soused.equalsIgnoreCase(cil.lokalitaId)) {
                return true;
            }
        }

        return false;
    }

    public boolean lzeVstoupitZ(Lokace aktualni, boolean dozorceOdlakan,
                                boolean maKlicKeKabinetu) {

        if (lokalitaId.equals("zkousejici_trida")
                && aktualni.lokalitaId.equals("dvur")
                && !dozorceOdlakan) {
            System.out.println("Dozorce ti blokuje cestu!");
            return false;
        }

        if (lokalitaId.equals("kabinet") && !maKlicKeKabinetu) {
            System.out.println("Kabinet je zamčený. Potřebuješ učitelský klíč.");
            return false;
        }

        return true;
    }
}
