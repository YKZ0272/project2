import java.util.ArrayList;

public class Predmet {

    String predmetId;
    String nazev;
    String popis;
    String vychoziLokalita;
    String ziskani;
    boolean lzeSebrat;
    boolean spotrebujeSePoPouziti;
    String pouziti;
    boolean nutnyProHru;

    public Predmet(String predmetId, String nazev, String popis,
                   String vychoziLokalita, String ziskani,
                   boolean lzeSebrat, boolean spotrebujeSePoPouziti,
                   String pouziti, boolean nutnyProHru) {

        this.predmetId = predmetId;
        this.nazev = nazev;
        this.popis = popis;
        this.vychoziLokalita = vychoziLokalita;
        this.ziskani = ziskani;
        this.lzeSebrat = lzeSebrat;
        this.spotrebujeSePoPouziti = spotrebujeSePoPouziti;
        this.pouziti = pouziti;
        this.nutnyProHru = nutnyProHru;
    }

    public void vypisPouziti() {

        if (predmetId.equals("telefon")) {
            System.out.println("Co chceš s telefonem udělat?");
            System.out.println("- pouzij telefon na fotit");
            System.out.println("- pouzij telefon na volat");
        } else {
            System.out.println("Použití předmětu: " + nazev);
            System.out.println(pouziti);
        }
    }

    public static void zavolejStudentum(Hrac hrac, ArrayList<Predmet> predmety) {

        if (!hrac.maPredmet("Kontakty na studenty")) {
            System.out.println("Nemáš kontakty na studenty!");
            return;
        }

        if (hrac.maPredmet("Tahák programování")) {
            System.out.println("Tahák programování už máš.");
            return;
        }

        Predmet tahak = predmety.stream()
                .filter(p -> p.predmetId.equals("tahak_programovani"))
                .findFirst()
                .orElse(null);

        if (tahak == null) {
            System.out.println("Tahák se nepodařilo najít.");
            return;
        }

        hrac.inventar.add(tahak);

        System.out.println("Voláš studentům z vyššího ročníku...");
        System.out.println("Studenti ti poslali tahák programování!");
    }

    public void vypisInformace() {
        System.out.println("Předmět: " + nazev);
        System.out.println(popis);
        System.out.println("Použití: " + pouziti);
    }

    public static void ziskejPredmet(String predmetId,
                                     Hrac hrac,
                                     ArrayList<Predmet> predmety) {

        Predmet nalezeny = predmety.stream()
                .filter(p -> p.predmetId.equalsIgnoreCase(predmetId))
                .findFirst()
                .orElse(null);

        if (nalezeny == null) {
            System.out.println("Tento předmět se nepodařilo najít.");
            return;
        }

        if (!nalezeny.lzeSebrat) {
            System.out.println("Tento předmět nelze sebrat.");
            return;
        }

        predmety.remove(nalezeny);
        hrac.inventar.add(nalezeny);

        System.out.println("Získal jsi: " + nalezeny.nazev);
    }

    public static void pouzijNaNPC(Hrac hrac, String nazevPredmetu, String npcId) {

        if (!npcId.equalsIgnoreCase("dozorce")) {
            System.out.println("Tento předmět na tuto postavu použít nemůžeš.");
            return;
        }

        if (!hrac.aktualniLokalita.equals("dvur")) {
            System.out.println("Dozorce tady není.");
            return;
        }

        if (!nazevPredmetu.equalsIgnoreCase("fantasy kniha")
                && !nazevPredmetu.equalsIgnoreCase("kniha_fantasy")) {
            System.out.println("Tohle dozorce nezaujme.");
            return;
        }

        if (hrac.dozorceOdlakan) {
            System.out.println("Dozorce už je zabraný do čtení.");
            return;
        }

        if (!hrac.maPredmet("Fantasy kniha")) {
            System.out.println("Fantasy knihu nemáš v inventáři.");
            return;
        }

        hrac.inventar.removeIf(p -> p.nazev.equalsIgnoreCase("Fantasy kniha"));
        hrac.dozorceOdlakan = true;

        System.out.println("Předal jsi dozorci fantasy knihu.");
        System.out.println("Dozorce se okamžitě začetl a zapomněl na své povinnosti.");
        System.out.println("Cesta do zkoušející třídy je volná!");
    }
}
