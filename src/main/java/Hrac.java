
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

    public void prejdiDoLokace(String cilovaLokalita, ArrayList<Lokace> lokace) {

        Lokace aktualni = null;
        Lokace cil = null;

        for (Lokace lokalita : lokace) {

            if (lokalita.lokalitaId.equals(aktualniLokalita)) {
                aktualni = lokalita;
            }

            if (lokalita.lokalitaId.equalsIgnoreCase(cilovaLokalita)
                    || lokalita.nazev.equalsIgnoreCase(cilovaLokalita)) {
                cil = lokalita;
            }
        }

        if (aktualni == null || cil == null) {
            System.out.println("Tato lokace neexistuje.");
            return;
        }

        String[] sousedi = aktualni.sousedniLokality.split(";");

        boolean jeSoused = false;

        for (String soused : sousedi) {
            if (soused.equalsIgnoreCase(cil.lokalitaId)) {
                jeSoused = true;
                break;
            }
        }

        if (!jeSoused) {
            System.out.println("Do této lokace se nemůžeš dostat.");
            return;
        }

        aktualniLokalita = cil.lokalitaId;

        System.out.println("Přesunul ses do lokace: " + cil.nazev);
        System.out.println(cil.popis);
    }

    public void vypisDostupneLokace(ArrayList<Lokace> lokace) {

        for (Lokace lokalita : lokace) {

            if (lokalita.lokalitaId.equals(aktualniLokalita)) {

                String[] sousedi = lokalita.sousedniLokality.split(";");

                System.out.println("Můžeš jít do:");

                for (String soused : sousedi) {
                    for (Lokace cil : lokace) {
                        if (cil.lokalitaId.equals(soused)) {
                            System.out.println("- " + cil.nazev);
                        }
                    }
                }

                return;
            }
        }
    }
}
