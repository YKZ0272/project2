
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Locale;

public class Hrac {

    String aktualniLokalita;
    ArrayList<Predmet> inventar;

    private ArrayList<String> ziskanePredmety;
    private int den;
    private int aura;
    private boolean klicVracenDoStolu;

    boolean hraSkoncila;

    public Hrac() {
        aktualniLokalita = "hala";
        inventar = new ArrayList<>();
        ziskanePredmety = new ArrayList<>();
        den = 1;
        aura = 100;
        klicVracenDoStolu = false;
        hraSkoncila = false;
    }

    public boolean pridejPredmet(Predmet predmet) {

        if (predmet == null || maZiskanyPredmet(predmet.predmetId)) {
            return false;
        }

        inventar.add(predmet);
        ziskanePredmety.add(predmet.predmetId);

        System.out.println("Získal jsi: " + predmet.nazev);
        return true;
    }

    public void odeberPredmet(Predmet predmet) {
        inventar.remove(predmet);
    }

    public boolean maPredmet(String identifikatorNeboNazev) {

        return inventar.stream()
                .anyMatch(p -> odpovidaPredmetu(p, identifikatorNeboNazev));
    }

    public boolean maZiskanyPredmet(String identifikator) {

        if (identifikator == null) {
            return false;
        }

        return ziskanePredmety.stream()
                .anyMatch(id -> normalizuj(id).equals(normalizuj(identifikator)));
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

    public void ztratAuru(int pocet) {

        aura -= pocet;

        if (aura < 0) {
            aura = 0;
        }

        System.out.println("Ztratil jsi " + pocet + " bodů aury.");
        System.out.println("Aktuální aura: " + aura + "/100");
    }

    public int getAura() {
        return aura;
    }

    public void prejdiDoLokace(
            String cilovaLokalita,
            ArrayList<Lokace> lokace,
            ArrayList<NPC> npc,
            ArrayList<Predmet> katalogPredmetu) {

        if (hraSkoncila) {
            return;
        }

        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);
        Lokace cil = najdiLokaciPodleIdNeboNazvu(lokace, cilovaLokalita);

        if (aktualni == null || cil == null) {
            System.out.println("Tato lokace neexistuje.");
            return;
        }

        if (aktualniLokalita.equalsIgnoreCase("kabinet")) {

            if (!maVyfocenyTest()) {
                System.out.println("Nejdřív musíš vyfotit test.");
                return;
            }

            Lokace kabinet = najdiLokaci(lokace, "kabinet");

            if (kabinet != null && kabinet.jeKabinetOtevren()) {
                System.out.println("Nejdřív kabinet zamkni.");
                return;
            }
        }

        if (aktualniLokalita.equalsIgnoreCase("zkousejici_trida")
                && maPredmet("zasedaci_poradek")) {

            Predmet poradek = najdiPredmet(
                    katalogPredmetu,
                    "zasedaci_poradek"
            );

            if (poradek == null || !poradek.jeZasedaciPoradekVracen()) {
                System.out.println("Nejdřív vrať zasedací pořádek příkazem 'poloz zasedaci poradek'.");
                return;
            }
        }

        boolean jeSoused = false;

        for (String soused : aktualni.sousedniLokality.split(";")) {

            if (normalizuj(soused).equals(normalizuj(cil.lokalitaId))) {
                jeSoused = true;
                break;
            }
        }

        if (!jeSoused) {
            System.out.println("Tudy se do této místnosti nedostaneš.");
            return;
        }

        if (cil.lokalitaId.equalsIgnoreCase("kabinet")) {

            if (!maPredmet("klic_kabinet")) {
                System.out.println("Dveře kabinetu jsou zamčené. Potřebuješ učitelský klíč.");
                return;
            }

            if (!cil.jeKabinetOtevren()) {
                System.out.println("Kabinet je zamčený. Nejdřív ho odemkni klíčem.");
                return;
            }
        }

        if (cil.lokalitaId.equalsIgnoreCase("zkousejici_trida")) {

            if (den == 1 && !aktualniLokalita.equalsIgnoreCase("dvur")) {
                System.out.println("První den se do zkoušející třídy dostaneš pouze přes dvůr.");
                return;
            }

            if (den >= 2 && !aktualniLokalita.equalsIgnoreCase("trida")) {
                System.out.println("Druhý den se do zkoušející třídy dostaneš přes běžnou třídu.");
                return;
            }

            NPC dozorce = najdiNPC(npc, "npc_dozorce");

            if (!cil.lzeVstoupit(dozorce, den)) {
                System.out.println("Dozorce ti blokuje cestu!");
                return;
            }
        }

        String puvodniLokalita = aktualniLokalita;
        aktualniLokalita = cil.lokalitaId;

        System.out.println("Přesunul ses do lokace: " + cil.nazev);

        if (den >= 2
                && puvodniLokalita.equalsIgnoreCase("zkousejici_trida")) {
            vyhodnotZkousku(katalogPredmetu, npc);
        }
    }

    public void prejdiDomu(ArrayList<Lokace> lokace) {

        if (hraSkoncila) {
            return;
        }

        if (den != 1) {
            System.out.println("Už jsi druhý den ve škole.");
            return;
        }

        if (!maVyfocenyTest()) {
            System.out.println("Nejdřív musíš vyfotit test v kabinetu.");
            return;
        }

        Lokace kabinet = najdiLokaci(lokace, "kabinet");

        if (kabinet != null && kabinet.jeKabinetOtevren()) {
            System.out.println("Nejdřív musíš zamknout kabinet.");
            return;
        }

        if (!klicVracenDoStolu) {
            System.out.println("Nejdřív vrať klíč do zásuvky učitelského stolu příkazem 'poloz klic'.");
            return;
        }

        den = 2;
        aktualniLokalita = "hala";

        System.out.println("Rozhodl ses jít domů. První den skončil.");
        System.out.println("Nastal druhý den. Denis se vrací do školy.");
        System.out.println("Nacházíš se ve vstupní hale.");
    }

    public void vypisDostupneLokace(ArrayList<Lokace> lokace) {

        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);

        if (aktualni == null) {
            return;
        }

        System.out.println("Můžeš jít do:");

        for (String soused : aktualni.sousedniLokality.split(";")) {

            Lokace cil = najdiLokaci(lokace, soused.trim());

            if (cil != null) {
                System.out.println("- " + cil.nazev);
            }
        }
    }

    public void prozkoumej(
            ArrayList<Lokace> lokace,
            ArrayList<Predmet> katalogPredmetu) {

        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);

        if (aktualni == null) {
            System.out.println("Tuto lokaci se nepodařilo najít.");
            return;
        }

        System.out.println();
        System.out.println(aktualni.nazev);
        System.out.println(aktualni.popis);
        System.out.println();
        System.out.println("Objekty v okolí:");

        switch (aktualni.lokalitaId.toLowerCase(Locale.ROOT)) {

            case "hala":
                System.out.println("- Odpadkový koš");
                System.out.println("- Recepce");
                System.out.println("- Lavičky");
                break;

            case "toaleta":
                System.out.println("- Umyvadla");
                System.out.println("- Toaletní kabinky");
                break;

            case "trida":
                System.out.println("- Učitelský stůl");
                System.out.println("- Školní lavice");
                break;

            case "knihovna":
                System.out.println("- Knihovní regály");
                System.out.println("- Počítač");
                break;

            case "dvur":
                System.out.println("- Lavičky");
                break;

            case "kabinet":
                System.out.println("- Stůl");
                break;

            case "zkousejici_trida":
                System.out.println("- Učitelský stůl");
                System.out.println("- Zasedací pořádek");
                break;

            default:
                System.out.println("Nic zajímavého tu není.");
        }
    }

    public void seberPredmet(
            String nazev,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet nalezeny = katalogPredmetu.stream()
                .filter(p -> odpovidaPredmetu(p, nazev))
                .filter(p -> p.vychoziLokalita.equalsIgnoreCase(aktualniLokalita))
                .findFirst()
                .orElse(null);

        if (nalezeny == null || !nalezeny.lzeSebrat) {
            System.out.println("Tento předmět zde nemůžeš sebrat.");
            return;
        }

        if (maZiskanyPredmet(nalezeny.predmetId)) {
            System.out.println("Tento předmět už jsi získal.");
            return;
        }

        pridejPredmet(nalezeny);
    }

    public void pouzijPredmet(String nazev, ArrayList<Lokace> lokace) {

        Predmet predmet = najdiPredmetVInventari(nazev);

        if (predmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        predmet.pouzij(this, lokace);
    }

    public void pouzijAkciPredmetu(
            String nazevPredmetu,
            String akce,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet predmet = najdiPredmetVInventari(nazevPredmetu);

        if (predmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        predmet.pouzijAkciTelefonu(akce, this, katalogPredmetu);
    }

    public void pouzijPocitac(
            String akce,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet pocitac = najdiPredmet(
                katalogPredmetu,
                "tahak_databaze"
        );

        if (pocitac == null) {
            System.out.println("Počítač nebo databázový tahák nebyl nalezen.");
            return;
        }

        pocitac.pouzijPocitac(akce, this);
    }

    public void pouzijPredmetNaCil(
            String nazevPredmetu,
            String nazevCile,
            ArrayList<NPC> npc,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet pouzivanyPredmet = najdiPredmetVInventari(nazevPredmetu);

        if (pouzivanyPredmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        NPC postava = npc.stream()
                .filter(n -> normalizuj(n.jmeno).equals(normalizuj(nazevCile))
                        || normalizuj(n.npcId).equals(normalizuj(nazevCile)))
                .findFirst()
                .orElse(null);

        if (postava != null) {

            if (!normalizuj(postava.lokalita).equals(normalizuj(nazevAktualniLokace()))) {
                System.out.println("Tato postava tady není.");
                return;
            }

            pouzivanyPredmet.pouzijNaNPC(this, postava);
            return;
        }

        Predmet cilovyPredmet = katalogPredmetu.stream()
                .filter(p -> normalizuj(p.nazev).equals(normalizuj(nazevCile))
                        || normalizuj(p.predmetId).equals(normalizuj(nazevCile)))
                .findFirst()
                .orElse(null);

        if (cilovyPredmet == null || !maPredmet(cilovyPredmet.predmetId)) {
            System.out.println("Tento cíl nemůžeš použít s daným předmětem.");
            return;
        }

        pouzivanyPredmet.pouzijNaPredmet(this, cilovyPredmet);
    }

    public void vyberMistoZasedacihoPoradku(
            String pozice,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet poradek = najdiPredmet(
                katalogPredmetu,
                "zasedaci_poradek"
        );

        if (poradek == null || !maPredmet("zasedaci_poradek")) {
            System.out.println("Zasedací pořádek nemáš u sebe.");
            return;
        }

        poradek.vyberPoziciZasedacihoPoradku(pozice);
    }

    public void polozPredmet(
            String nazev,
            ArrayList<Lokace> lokace,
            ArrayList<Predmet> katalogPredmetu) {

        Predmet predmet = najdiPredmetVInventari(nazev);

        if (predmet == null) {
            System.out.println("Tento předmět nemáš v inventáři.");
            return;
        }

        if (predmet.predmetId.equalsIgnoreCase("klic_kabinet")) {

            if (!aktualniLokalita.equalsIgnoreCase("trida")) {
                System.out.println("Klíč musíš vrátit do zásuvky ve třídě.");
                return;
            }

            Lokace kabinet = najdiLokaci(lokace, "kabinet");

            if (kabinet != null && kabinet.jeKabinetOtevren()) {
                System.out.println("Nejdřív zamkni kabinet.");
                return;
            }

            odeberPredmet(predmet);
            klicVracenDoStolu = true;

            System.out.println("Vrátil jsi klíč do zásuvky učitelského stolu.");
            return;
        }

        if (predmet.predmetId.equalsIgnoreCase("zasedaci_poradek")) {

            if (!aktualniLokalita.equalsIgnoreCase("zkousejici_trida")) {
                System.out.println("Zasedací pořádek musíš vrátit do zásuvky ve zkoušející třídě.");
                return;
            }

            if (!predmet.maVybranouPozici()) {
                System.out.println("Nejdřív pomocí pera vyber nové místo.");
                return;
            }

            predmet.oznacJakoVraceny();
            odeberPredmet(predmet);

            System.out.println("Vrátil jsi zasedací pořádek do původní zásuvky.");
            return;
        }

        if (predmet.predmetId.equalsIgnoreCase("telefon")) {
            System.out.println("Telefon nemůžeš odložit.");
            return;
        }

        odeberPredmet(predmet);

        ziskanePredmety.removeIf(
                id -> id.equalsIgnoreCase(predmet.predmetId)
        );

        predmet.vychoziLokalita = aktualniLokalita;
        predmet.lzeSebrat = true;

        System.out.println("Položil jsi: " + predmet.nazev);
    }

    public void mluvSNPC(
            String prikaz,
            ArrayList<NPC> npc,
            ArrayList<Predmet> katalogPredmetu,
            ArrayList<Lokace> lokace) {

        Lokace aktualni = najdiLokaci(lokace, aktualniLokalita);

        if (aktualni == null) {
            return;
        }

        String normalizovanyPrikaz = normalizuj(prikaz);

        String hledanaPostava = normalizovanyPrikaz
                .replaceFirst("^mluv\\s+", "")
                .trim();

        NPC nalezeneNPC = npc.stream()
                .filter(n -> normalizuj(n.lokalita).equals(normalizuj(aktualni.nazev)))
                .filter(n -> {

                    String jmeno = normalizuj(n.jmeno);
                    String id = normalizuj(n.npcId);
                    String prikazNPC = normalizuj(n.prikaz);

                    String alias = prikazNPC.replaceFirst("^mluv\\s+", "").trim();

                    return jmeno.equals(hledanaPostava)
                            || id.equals(hledanaPostava)
                            || alias.equals(hledanaPostava)
                            || alias.startsWith(hledanaPostava + " ");
                })
                .findFirst()
                .orElse(null);

        if (nalezeneNPC == null) {
            System.out.println("Tady s nikým takovým mluvit nemůžeš.");
            return;
        }

        nalezeneNPC.mluv(this, katalogPredmetu);
    }

    private void vyhodnotZkousku(
            ArrayList<Predmet> katalogPredmetu,
            ArrayList<NPC> npc) {

        if (hraSkoncila) {
            return;
        }

        ArrayList<String> chybi = new ArrayList<>();

        for (Predmet predmet : katalogPredmetu) {

            boolean predmetZiskan = maZiskanyPredmet(predmet.predmetId);

            if (predmet.predmetId.equalsIgnoreCase("test")) {
                predmetZiskan = maVyfocenyTest();
            }

            if (predmet.nutnyProHru && !predmetZiskan) {
                chybi.add(predmet.nazev);
            }
        }

        NPC dozorce = najdiNPC(npc, "npc_dozorce");

        if (dozorce == null || !dozorce.jeOdlakan()) {
            chybi.add("odlákání dozorce");
        }

        Predmet zasedaciPoradek = najdiPredmet(
                katalogPredmetu,
                "zasedaci_poradek"
        );

        if (zasedaciPoradek == null
                || !zasedaciPoradek.jeSpravneZmenenAVracen()) {
            chybi.add("změna zasedacího pořádku na přední místo a vrácení papíru");
        }

        if (!klicVracenDoStolu) {
            chybi.add("vrácení klíče do učitelského stolu");
        }

        System.out.println();

        if (chybi.isEmpty()) {

            System.out.println("================================");
            System.out.println("         ÚSPĚŠNÝ KONEC");
            System.out.println("================================");
            System.out.println("Po šesti hodinách psaní testů dostáváš ze všeho maximální počet bodů.");
            System.out.println("Úspěšně jsi dokončil semestr!");
            System.out.println("Neučil ses? Tak buď jak Denis!");

        } else {

            System.out.println("================================");
            System.out.println("         NEÚSPĚŠNÝ KONEC");
            System.out.println("================================");
            System.out.println("Bohužel jsi nesplnil všechny podmínky:");

            for (String podminka : chybi) {
                System.out.println("- " + podminka);
            }

            System.out.println("Testy jsi nedokončil a budeš muset semestr opakovat.");
        }

        hraSkoncila = true;
    }

    private boolean maVyfocenyTest() {
        return maZiskanyPredmet("vyfoceny_test")
                || maZiskanyPredmet("test");
    }

    private Predmet najdiPredmetVInventari(String nazev) {

        return inventar.stream()
                .filter(p -> odpovidaPredmetu(p, nazev))
                .findFirst()
                .orElse(null);
    }

    private Predmet najdiPredmet(
            ArrayList<Predmet> predmety,
            String id) {

        return predmety.stream()
                .filter(p -> p.predmetId.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private NPC najdiNPC(ArrayList<NPC> npc, String id) {

        return npc.stream()
                .filter(n -> n.npcId.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private Lokace najdiLokaci(ArrayList<Lokace> lokace, String id) {

        return lokace.stream()
                .filter(l -> l.lokalitaId.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private Lokace najdiLokaciPodleIdNeboNazvu(
            ArrayList<Lokace> lokace,
            String hodnota) {

        return lokace.stream()
                .filter(l -> normalizuj(l.lokalitaId).equals(normalizuj(hodnota))
                        || normalizuj(l.nazev).equals(normalizuj(hodnota)))
                .findFirst()
                .orElse(null);
    }

    private String nazevAktualniLokace() {

        switch (aktualniLokalita) {
            case "hala":
                return "Vstupní hala";
            case "toaleta":
                return "Toaleta";
            case "trida":
                return "Třída";
            case "knihovna":
                return "Knihovna";
            case "dvur":
                return "Dvůr";
            case "kabinet":
                return "Kabinet";
            case "zkousejici_trida":
                return "Zkoušející třída";
            default:
                return "";
        }
    }

    private boolean odpovidaPredmetu(
            Predmet predmet,
            String hledanyText) {

        String hledany = normalizuj(hledanyText);

        if (normalizuj(predmet.predmetId).equals(hledany)
                || normalizuj(predmet.nazev).equals(hledany)) {
            return true;
        }

        return predmet.predmetId.equalsIgnoreCase("klic_kabinet")
                && hledany.equals("klic");
    }

    private String normalizuj(String text) {

        if (text == null) {
            return "";
        }

        return Normalizer.normalize(
                        text,
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .replace('_', ' ')
                .trim()
                .toLowerCase(Locale.ROOT);
    }
}
