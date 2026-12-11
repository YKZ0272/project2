
import java.util.ArrayList;

public class Hrac {

    String aktualniLokalita;
    ArrayList<Predmet> inventar;
    boolean dozorceOdlakan;
    boolean kabinetOtevren;
    boolean stulProhledan;

    public Hrac() {
        aktualniLokalita = "hala";
        inventar = new ArrayList<>();
        dozorceOdlakan = false;
        kabinetOtevren = false;
        stulProhledan = false;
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

        if (!aktualni.jeSousedniLokace(cil)) {
            System.out.println("Do této lokace se nemůžeš dostat.");
            return;
        }

        if (!cil.lzeVstoupitZ(aktualni, dozorceOdlakan,
                maPredmet("Klíč ke kabinetu"))) {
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

        boolean maPredmety = false;

        for (Predmet predmet : predmety) {
            if (predmet.vychoziLokalita.equalsIgnoreCase(aktualniLokalita)
                    && predmet.lzeSebrat
                    && (stulProhledan
                    || (!predmet.predmetId.equalsIgnoreCase("klic_kabinet")
                    && !predmet.predmetId.equalsIgnoreCase("pero")))) {

                System.out.println("- " + predmet.nazev);
                maPredmety = true;
            }
        }

        if (!maPredmety) {
            System.out.println("Žádné volně dostupné předměty.");
        }
    }

    public void vypisObsahLokace(ArrayList<Predmet> predmety,
                                 ArrayList<NPC> npc,
                                 ArrayList<Lokace> lokace) {

        System.out.println("Předměty v místnosti:");

        boolean maPredmety = false;

        for (Predmet predmet : predmety) {
            if (predmet.vychoziLokalita.equalsIgnoreCase(aktualniLokalita)
                    && predmet.lzeSebrat
                    && (stulProhledan
                    || (!predmet.predmetId.equalsIgnoreCase("klic_kabinet")
                    && !predmet.predmetId.equalsIgnoreCase("pero")))) {

                System.out.println("- " + predmet.nazev);
                maPredmety = true;
            }
        }

        if (!maPredmety) {
            System.out.println("Žádné volně dostupné předměty.");
        }

        String nazevAktualniLokace = "";

        for (Lokace lokalita : lokace) {
            if (lokalita.lokalitaId.equalsIgnoreCase(aktualniLokalita)) {
                nazevAktualniLokace = lokalita.nazev;
                break;
            }
        }

        System.out.println("Postavy v místnosti:");

        boolean maNPC = false;

        for (NPC postava : npc) {
            if (postava.lokalita.equalsIgnoreCase(nazevAktualniLokace)) {
                System.out.println("- " + postava.jmeno);
                maNPC = true;
            }
        }

        if (!maNPC) {
            System.out.println("Nikdo tu není.");
        }
    }

    public void prohledniPredmet(String nazev, ArrayList<Predmet> predmety) {

        Predmet nalezeny = null;

        for (Predmet predmet : inventar) {
            if (predmet.nazev.equalsIgnoreCase(nazev)
                    || predmet.predmetId.equalsIgnoreCase(nazev)) {
                nalezeny = predmet;
                break;
            }
        }

        if (nalezeny == null) {
            for (Predmet predmet : predmety) {
                if ((predmet.nazev.equalsIgnoreCase(nazev)
                        || predmet.predmetId.equalsIgnoreCase(nazev))
                        && aktualniLokalita.equalsIgnoreCase(predmet.vychoziLokalita)) {
                    nalezeny = predmet;
                    break;
                }
            }
        }

        if (nalezeny == null) {
            System.out.println("Tento předmět zde není k nalezení.");
            return;
        }

        if ((nalezeny.predmetId.equalsIgnoreCase("klic_kabinet")
                || nalezeny.predmetId.equalsIgnoreCase("pero"))
                && !stulProhledan) {
            System.out.println("Nejdřív musíš prohledat učitelský stůl.");
            return;
        }

        nalezeny.vypisInformace();
    }

    public void seberPredmet(String nazev, ArrayList<Predmet> predmety) {

        Predmet nalezeny = predmety.stream()
                .filter(p -> p.nazev.equalsIgnoreCase(nazev)
                        || p.nazev.toLowerCase().startsWith(nazev.toLowerCase())
                        || p.predmetId.equalsIgnoreCase(nazev)
                        || p.predmetId.toLowerCase().startsWith(nazev.toLowerCase()))
                .filter(p -> p.vychoziLokalita.equalsIgnoreCase(aktualniLokalita))
                .filter(p -> p.lzeSebrat)
                .findFirst()
                .orElse(null);

        if (nalezeny == null) {
            System.out.println("Tento předmět zde nemůžeš sebrat.");
            return;
        }

        if ((nalezeny.predmetId.equalsIgnoreCase("klic_kabinet")
                || nalezeny.predmetId.equalsIgnoreCase("pero"))
                && !stulProhledan) {
            System.out.println("Nejdřív musíš prohledat učitelský stůl.");
            return;
        }

        inventar.add(nalezeny);
        predmety.remove(nalezeny);

        System.out.println("Sebral jsi: " + nalezeny.nazev);
    }

    public void polozPredmet(String nazev, ArrayList<Predmet> predmety) {

        Predmet nalezeny = inventar.stream()
                .filter(p -> p.nazev.equalsIgnoreCase(nazev)
                        || p.predmetId.equalsIgnoreCase(nazev))
                .findFirst()
                .orElse(null);

        if (nalezeny == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        if (nalezeny.predmetId.equalsIgnoreCase("telefon")) {
            System.out.println("Nikdo se zdravou hlavou by neodložil telefon!");
            return;
        }

        inventar.remove(nalezeny);
        nalezeny.vychoziLokalita = aktualniLokalita;
        predmety.add(nalezeny);

        System.out.println("Položil jsi: " + nalezeny.nazev);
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

        nalezeny.vypisPouziti();
    }

    public void zavolejStudentum(ArrayList<Predmet> predmety) {
        Predmet.zavolejStudentum(this, predmety);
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

        nalezeneNPC.mluv(this, predmety);
    }

    public void pouzijPredmetNaNPC(String nazevPredmetu, String npcId) {
        Predmet.pouzijNaNPC(this, nazevPredmetu, npcId);
    }
}
