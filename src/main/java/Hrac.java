
import java.util.ArrayList;

public class Hrac {

    String aktualniLokalita;
    ArrayList<Predmet> inventar;
    boolean dozorceOdlakan;

    public Hrac() {
        aktualniLokalita = "hala";
        inventar = new ArrayList<>();
        dozorceOdlakan = false;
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

        if (cil.lokalitaId.equals("zkousejici_trida")
                && aktualniLokalita.equals("dvur")
                && !dozorceOdlakan) {
            System.out.println("Dozorce ti blokuje cestu!");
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

    public void prozkoumej(ArrayList<Lokace> lokace, ArrayList<Predmet> predmety) {

        System.out.println("Rozhlížíš se kolem sebe...");

        lokace.stream()
                .filter(l -> l.lokalitaId.equals(aktualniLokalita))
                .forEach(l -> {
                    System.out.println(l.nazev);
                    System.out.println(l.popis);
                });

        System.out.println("Předměty v okolí:");

        predmety.stream()
                .filter(p -> p.vychoziLokalita.equalsIgnoreCase(aktualniLokalita))
                .filter(p -> p.lzeSebrat)
                .forEach(p -> System.out.println("- " + p.nazev));
    }

    public void seberPredmet(String nazev, ArrayList<Predmet> predmety) {

        Predmet nalezeny = predmety.stream()
                .filter(p -> p.nazev.equalsIgnoreCase(nazev))
                .filter(p -> p.vychoziLokalita.equalsIgnoreCase(aktualniLokalita))
                .filter(p -> p.lzeSebrat)
                .findFirst()
                .orElse(null);

        if (nalezeny == null) {
            System.out.println("Tento předmět zde nemůžeš sebrat.");
            return;
        }

        inventar.add(nalezeny);
        predmety.remove(nalezeny);

        System.out.println("Sebral jsi: " + nalezeny.nazev);
    }

    public void pouzijPredmet(String nazevPredmetu, ArrayList<Predmet> predmety) {

        Predmet nalezeny = inventar.stream()
                .filter(p -> p.nazev.equalsIgnoreCase(nazevPredmetu)
                        || p.predmetId.equalsIgnoreCase(nazevPredmetu))
                .findFirst()
                .orElse(null);

        if (nalezeny == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        if (nalezeny.predmetId.equals("telefon")) {
            System.out.println("Co chceš s telefonem udělat?");
            System.out.println("- pouzij telefon na fotit");
            System.out.println("- pouzij telefon na volat");
        } else {
            System.out.println("Použití předmětu: " + nalezeny.nazev);
            System.out.println(nalezeny.pouziti);
        }
    }

    public void zavolejStudentum(ArrayList<Predmet> predmety) {

        if (!maPredmet("Kontakty na studenty")) {
            System.out.println("Nemáš kontakty na studenty!");
            return;
        }

        if (maPredmet("Tahák programování")) {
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

        inventar.add(tahak);

        System.out.println("Voláš studentům z vyššího ročníku...");
        System.out.println("Studenti ti poslali tahák programování!");
    }

    public void mluvSNPC(String prikaz, ArrayList<NPC> npc,
                         ArrayList<Predmet> predmety, ArrayList<Lokace> lokace) {

        String nazevAktualniLokace = lokace.stream()
                .filter(l -> l.lokalitaId.equalsIgnoreCase(aktualniLokalita))
                .map(l -> l.nazev)
                .findFirst()
                .orElse("");

        NPC nalezeneNPC = npc.stream()
                .filter(n -> n.prikaz.equalsIgnoreCase(prikaz))
                .filter(n -> n.lokalita.equalsIgnoreCase(nazevAktualniLokace))
                .findFirst()
                .orElse(null);

        if (nalezeneNPC == null) {
            System.out.println("Tady s nikým takovým mluvit nemůžeš.");
            return;
        }

        if (nalezeneNPC.npcId.equals("npc_dozorce")) {
            System.out.println("Hlídám, aby se na dvoře nic nestalo. Nemám čas si povídat.");
            return;
        }

        System.out.println(nalezeneNPC.role);

        if (nalezeneNPC.ziskanaPolozka == null
                || nalezeneNPC.ziskanaPolozka.isBlank()) {
            return;
        }

        Predmet novyPredmet = predmety.stream()
                .filter(p -> p.nazev.equalsIgnoreCase(nalezeneNPC.ziskanaPolozka))
                .findFirst()
                .orElse(null);

        if (novyPredmet == null) {
            System.out.println("Předmět se nepodařilo najít.");
            return;
        }

        if (maPredmet(novyPredmet.nazev)) {
            System.out.println("Tento předmět už máš.");
            return;
        }

        inventar.add(novyPredmet);
        System.out.println("Získal jsi: " + novyPredmet.nazev);
    }

    public void pouzijPredmetNaNPC(String nazevPredmetu, String npcId) {

        if (!npcId.equalsIgnoreCase("dozorce")) {
            System.out.println("Tento předmět na tuto postavu použít nemůžeš.");
            return;
        }

        if (!aktualniLokalita.equals("dvur")) {
            System.out.println("Dozorce tady není.");
            return;
        }

        if (!nazevPredmetu.equalsIgnoreCase("fantasy kniha")
                && !nazevPredmetu.equalsIgnoreCase("kniha_fantasy")) {
            System.out.println("Tohle dozorce nezaujme.");
            return;
        }

        if (dozorceOdlakan) {
            System.out.println("Dozorce už je zabraný do čtení.");
            return;
        }

        if (!maPredmet("Fantasy kniha")) {
            System.out.println("Fantasy knihu nemáš v inventáři.");
            return;
        }

        inventar.removeIf(p -> p.nazev.equalsIgnoreCase("Fantasy kniha"));
        dozorceOdlakan = true;

        System.out.println("Předal jsi dozorci fantasy knihu.");
        System.out.println("Dozorce se okamžitě začetl a zapomněl na své povinnosti.");
        System.out.println("Cesta do zkoušející třídy je volná!");
    }
}
