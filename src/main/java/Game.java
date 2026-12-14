
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Game {

    private final Hrac hrac;
    private final List<Lokace> lokace;
    private final List<Predmet> predmety;
    private final List<NPC> npc;
    private final HerniDataLoader nacitacDat;
    private final UlozeniHry ulozeni;

    private boolean hraSkoncila;
    private boolean tahakMatematikaOdhalen;

    public Game() {
        hrac = new Hrac();
        lokace = new ArrayList<>();
        predmety = new ArrayList<>();
        npc = new ArrayList<>();
        nacitacDat = new HerniDataLoader();
        ulozeni = new UlozeniHry();
        hraSkoncila = false;
        tahakMatematikaOdhalen = false;
    }

    public void spustHru() {
        try {
            lokace.addAll(nacitacDat.nactiLokace());
            predmety.addAll(nacitacDat.nactiPredmety());
            npc.addAll(nacitacDat.nactiNPC());
        } catch (IOException e) {
            System.out.println("Hru se nepodarilo spustit: " + e.getMessage());
            return;
        }

        Predmet telefon = najdiPredmet("telefon");
        if (telefon == null) {
            System.out.println("Chyba: V predmety.csv chybi telefon.");
            return;
        }

        hrac.pridejPredmet(telefon);

        System.out.println();
        System.out.println("================================");
        System.out.println("       CHEAT or repeat!");
        System.out.println("================================");
        System.out.println("Vítej ve hře, Denisi!");
        System.out.println("Začínáš ve vstupní hale.");
        System.out.println("Napiš 'napoveda' pro seznam příkazů.");

        prozkoumejAktualniLokaci();
        hrac.vypisDostupneLokace(lokace);

        // BufferedReader nacita vstup po jednotlivych radcich.
        BufferedReader vstup = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));

        try {
            while (!hraSkoncila) {
                System.out.print("> ");
                String prikaz = vstup.readLine();
                if (prikaz == null) {
                    break;
                }

                prikaz = prikaz.trim();
                if (!prikaz.isEmpty()) {
                    zpracujPrikaz(prikaz);
                }
            }
        } catch (IOException e) {
            System.out.println("Nepodarilo se nacist vstup: " + e.getMessage());
        }
    }

    private void zpracujPrikaz(String prikaz) {
        String prikazMale = TextUtils.normalizuj(prikaz);
        String[] casti = prikazMale.split("\\s+", 2);
        String argument = casti.length > 1 ? casti[1].trim() : "";
        Prikaz akce = Prikaz.najdi(casti[0]);

        switch (akce) {
            case KONEC:
                hraSkoncila = true;
                System.out.println("Ukončuješ hru.");
                break;
            case NAPOVEDA:
                vypisNapovedu();
                break;
            case INVENTAR:
                hrac.vypisInventar();
                break;
            case PROZKOUMEJ:
                prozkoumejAktualniLokaci();
                break;
            case PROHLEDNI:
                if (argument.isEmpty()) {
                    prozkoumejAktualniLokaci();
                } else {
                    prohledniObjekt(argument);
                }
                break;
            case JDI:
                zpracujPohyb(argument);
                break;
            case SEBER:
                seberPredmet(argument);
                break;
            case POLOZ:
                hrac.polozPredmet(argument, lokace, predmety);
                break;
            case POUZIJ:
                zpracujPouziti(argument);
                break;
            case ZVOL:
                zpracujVyberMista(argument);
                break;
            case MLUV:
                zpracujRozhovor(prikaz);
                break;
            case ULOZ:
                ulozHru();
                break;
            case NACTI:
                nactiHru();
                break;
            default:
                System.out.println("Denis ti nerozumí. Napiš 'napoveda' pro seznam příkazů.");
                break;
        }
    }

    private void ulozHru() {
        try {
            ulozeni.uloz(hrac, lokace, predmety, npc, tahakMatematikaOdhalen);
            System.out.println("Hra byla uložena do souboru: " + ulozeni.getCesta());
        } catch (IOException e) {
            System.out.println("Hru se nepodařilo uložit: " + e.getMessage());
        }
    }

    private void nactiHru() {
        try {
            Optional<Boolean> vysledek = ulozeni.nacti(hrac, lokace, predmety, npc);
            if (!vysledek.isPresent()) {
                System.out.println("Zatím nemáš žádnou uloženou hru. Použij nejdřív příkaz 'uloz'.");
                return;
            }

            tahakMatematikaOdhalen = vysledek.get();
            System.out.println("Uložená hra byla načtena.");
            prozkoumejAktualniLokaci();
            hrac.vypisDostupneLokace(lokace);
        } catch (IOException e) {
            System.out.println("Uloženou hru se nepodařilo načíst: " + e.getMessage());
        }
    }

    private void zpracujPohyb(String cil) {

        switch (cil) {

            case "domu":

                if (hrac.prejdiDomu()) {

                    System.out.println("Rozhodl ses jít domů.");
                    System.out.println("První den skončil.");
                    System.out.println();
                    System.out.println("Nastal druhý den. Denis se vrací do školy.");
                    System.out.println("Nacházíš se ve vstupní hale.");

                    prozkoumejAktualniLokaci();
                    hrac.vypisDostupneLokace(lokace);
                }
                break;

            case "":
                System.out.println("Kam chceš jít? Upřesni prosím.");
                break;

            default:

                String puvodniLokace = hrac.getAktualniLokalita();

                hrac.prejdiDoLokace(cil, lokace, npc, predmety);

                if (!puvodniLokace.equals(hrac.getAktualniLokalita())) {

                    if (hrac.getDen() >= 2
                            && hrac.getAktualniLokalita().equalsIgnoreCase("zkousejici_trida")) {

                        vyhodnotZkousku();

                    } else {

                        prozkoumejAktualniLokaci();
                        hrac.vypisDostupneLokace(lokace);
                    }
                }
                break;
        }
    }

    private void seberPredmet(String nazev) {

        String normalizovany = TextUtils.normalizuj(nazev).replace(' ', '_');

        switch (normalizovany) {

            case "tahak":
            case "tahak_matematika":

                if (!hrac.getAktualniLokalita().equalsIgnoreCase("hala")) {
                    System.out.println("Tahák matematika se tady nenachází.");

                } else if (!tahakMatematikaOdhalen) {
                    System.out.println("Nejdřív musíš prohledat odpadkový koš.");

                } else {
                    hrac.seberPredmet("tahak_matematika", predmety);
                }
                break;

            default:
                hrac.seberPredmet(nazev, predmety);
                break;
        }
    }

    private void zpracujPouziti(String argument) {

        switch (argument) {

            case "telefon na volat":
                hrac.pouzijAkciPredmetu("telefon", "volat", predmety);
                break;

            case "telefon na fotit":
                hrac.pouzijAkciPredmetu("telefon", "fotit", predmety);
                break;

            case "pocitac":
                hrac.pouzijPocitac("", predmety);
                break;

            case "pocitac na prohlizec":
                hrac.pouzijPocitac("prohlizec", predmety);
                break;

            case "pocitac na soubory":
                hrac.pouzijPocitac("soubory", predmety);
                break;

            default:

                int oddelovac = argument.indexOf(" na ");

                if (oddelovac >= 0) {

                    String nazevPredmetu = argument.substring(0, oddelovac).trim();
                    String nazevCile = argument.substring(oddelovac + 4).trim();

                    hrac.pouzijPredmetNaCil(
                            nazevPredmetu,
                            nazevCile,
                            npc,
                            predmety
                    );

                } else if (!argument.isEmpty()) {

                    hrac.pouzijPredmet(argument, lokace);

                } else {

                    System.out.println("Jaký předmět chceš použít?");
                }
                break;
        }
    }

    private void zpracujVyberMista(String argument) {

        String[] casti = argument.split("\\s+", 2);

        switch (casti[0]) {

            case "misto":

                if (casti.length < 2) {
                    System.out.println("Vyber místo: predni, prostredni nebo zadni.");
                    return;
                }

                hrac.vyberMistoZasedacihoPoradku(casti[1], predmety);
                break;

            default:
                System.out.println("Neznámý příkaz. Použij: zvol misto [pozice].");
                break;
        }
    }

    private void zpracujRozhovor(String prikaz) {

        boolean melPlanek = hrac.maZiskanyPredmet("skolni_planek");

        hrac.mluvSNPC(prikaz, npc, predmety, lokace);

        if (!melPlanek && hrac.maZiskanyPredmet("skolni_planek")) {
            prozkoumejAktualniLokaci();
            hrac.vypisDostupneLokace(lokace);
        }
    }

    private void vyhodnotZkousku() {

        if (hraSkoncila) {
            return;
        }

        boolean vseSplneno = true;

        for (Predmet predmet : predmety) {

            boolean predmetZiskan = hrac.maZiskanyPredmet(predmet.getId());

            if (predmet.getId().equalsIgnoreCase("test")
                    || predmet.getId().equalsIgnoreCase("vyfoceny_test")) {
                predmetZiskan = hrac.maVyfocenyTest();
            }

            if (predmet.jeNutnyProHru() && !predmetZiskan) {
                vseSplneno = false;
            }
        }

        NPC dozorce = najdiNPC("npc_dozorce");

        if (dozorce == null || !dozorce.jeOdlakan()) {
            vseSplneno = false;
        }

        Predmet zasedaciPoradek = najdiPredmet("zasedaci_poradek");

        if (zasedaciPoradek == null
                || !zasedaciPoradek.jeSpravneZmenenAVracen()) {
            vseSplneno = false;
        }

        if (!hrac.jeKlicVracenDoStolu()) {
            vseSplneno = false;
        }

        zobrazEnding(vseSplneno);
    }

    private void zobrazEnding(boolean vyhra) {

        hraSkoncila = true;

        System.out.println();
        System.out.println("========================================");
        System.out.println("          CHEAT or repeat!");
        System.out.println("========================================");
        System.out.println();

        if (vyhra) {

            System.out.println("           GOOD ENDING");
            System.out.println();
            System.out.println("Denis vešel do zkoušející třídy sebevědomě.");
            System.out.println();
            System.out.println("Po krutých 6 hodin psaní testů, dostal ze");
            System.out.println("všeho maximální počet a úspěšně dokončil");
            System.out.println("semestr!");
            System.out.println();
            System.out.println("Neučil ses? Tak buď jak Denis!");

        } else {

            System.out.println("           BAD ENDING");
            System.out.println();
            System.out.println("Denis vešel do zkoušející třídy sebevědomě.");
            System.out.println();
            System.out.println("Čekalo ho 6 hodin psaní testů. Po pár");
            System.out.println("hodinách zjistil, že není dostatečně");
            System.out.println("připraven a testy nedodělal.");
            System.out.println();
            System.out.println("Bohužel bude muset semestr opakovat.");
            System.out.println("Neber si příklad z Denise a začni se učit!");
        }

        System.out.println();
        System.out.println("========================================");
        System.out.println("                GAME OVER");
        System.out.println("========================================");
        System.out.println();
        System.out.println("       Děkujeme za hraní!");
        System.out.println("          CHEAT or repeat!");
        System.out.println();
        System.out.println("========================================");
    }

    private void prozkoumejAktualniLokaci() {

        hrac.prozkoumej(lokace, predmety);

        if (hrac.maZiskanyPredmet("skolni_planek")) {
            vypisPostavyVLokaci();
        }
    }

    private void vypisPostavyVLokaci() {

        Lokace aktualni = najdiLokaciPodleIdNeboNazvu(hrac.getAktualniLokalita());

        if (aktualni == null) {
            return;
        }

        ArrayList<String> postavyVOkoli = new ArrayList<>();

        for (NPC postava : npc) {

            if (postava.getLokalita().equalsIgnoreCase(aktualni.getNazev())) {
                postavyVOkoli.add(postava.getNazev());
            }
        }

        System.out.println();

        if (postavyVOkoli.isEmpty()) {
            System.out.println("Postavy v okolí: Nikdo se zde nenachází.");
        } else {
            System.out.println("Postavy v okolí: " + String.join(", ", postavyVOkoli));
        }
    }

    private void prohledniObjekt(String nazev) {

        String hledany = TextUtils.normalizuj(nazev);

        switch (hledany) {

            case "kos":
            case "odpadkovy kos":

                if (!hrac.getAktualniLokalita().equalsIgnoreCase("hala")) {
                    System.out.println("Tento koš se tady nenachází.");
                    return;
                }

                if (hrac.maZiskanyPredmet("tahak_matematika")) {
                    System.out.println("V koši už nic dalšího není.");
                    return;
                }

                tahakMatematikaOdhalen = true;

                System.out.println("Prohledal jsi odpadkový koš.");
                System.out.println("Mezi odpadky se nachází Tahák matematika.");
                System.out.println("Můžeš ho sebrat příkazem: seber tahak matematika");
                break;

            case "regaly":
            case "knihovni regaly":

                if (!hrac.getAktualniLokalita().equalsIgnoreCase("knihovna")) {
                    System.out.println("Knihovní regály se tady nenacházejí.");
                    return;
                }

                System.out.println("Prohlédl sis knihovní regály.");

                ArrayList<String> knihy = new ArrayList<>();

                for (Predmet predmet : predmety) {

                    if (predmet.getVychoziLokalita().equalsIgnoreCase("knihovna")
                            && (predmet.getId().equalsIgnoreCase("kniha_fantasy")
                            || predmet.getId().equalsIgnoreCase("kniha_romanticka")
                            || predmet.getId().equalsIgnoreCase("kniha_krimi"))
                            && !hrac.maZiskanyPredmet(predmet.getId())) {

                        knihy.add(predmet.getNazev());
                    }
                }

                if (knihy.isEmpty()) {
                    System.out.println("V regálech už tě nic dalšího nezaujme.");
                } else {
                    System.out.println("V regálech tě zaujaly tyto knihy: "
                            + String.join(", ", knihy));
                }
                break;

            case "stul":
            case "ucitelsky stul":

                switch (hrac.getAktualniLokalita()) {

                    case "trida":

                        System.out.println("Prohledal jsi učitelský stůl.");

                        for (Predmet predmet : predmety) {

                            if (predmet.getVychoziLokalita().equalsIgnoreCase("trida")
                                    && !hrac.maZiskanyPredmet(predmet.getId())
                                    && predmet.lzeSebrat()) {

                                System.out.println("- " + predmet.getNazev());
                            }
                        }
                        break;

                    case "kabinet":

                        System.out.println("Prohledal jsi stůl v kabinetu.");
                        System.out.println("Na stole se nachází zadání testu.");
                        System.out.println("Můžeš ho vyfotit telefonem.");
                        break;

                    case "zkousejici_trida":

                        System.out.println("Prohledal jsi učitelský stůl.");

                        if (!hrac.maZiskanyPredmet("zasedaci_poradek")) {
                            System.out.println("Na stole se nachází zasedací pořádek.");
                            System.out.println("Můžeš ho sebrat příkazem: seber zasedaci poradek");
                        } else {
                            System.out.println("Zasedací pořádek už máš u sebe.");
                        }
                        break;

                    default:
                        System.out.println("Tento stůl se tady nenachází.");
                        break;
                }
                break;

            default:
                System.out.println("Takový objekt tady nemůžeš prohledat.");
                break;
        }
    }

    private void vypisNapovedu() {

        System.out.println();
        System.out.println("DOSTUPNÉ PŘÍKAZY");
        System.out.println("jdi [lokace] - přesun do jiné místnosti");
        System.out.println("jdi domu - přechod na druhý den");
        System.out.println("prozkoumej - prozkoumání aktuální lokace");
        System.out.println("prohledni [objekt] - prohledání objektu");
        System.out.println("seber [predmet] - sebrání předmětu");
        System.out.println("poloz [predmet] - odložení nebo vrácení předmětu");
        System.out.println("pouzij [predmet] - použití předmětu");
        System.out.println("pouzij [predmet] na [cil] - použití předmětu na cíl");
        System.out.println("pouzij telefon na volat - zavolání studentům");
        System.out.println("pouzij telefon na fotit - fotografování");
        System.out.println("pouzij pocitac - použití počítače");
        System.out.println("pouzij pocitac na prohlizec - otevření prohlížeče");
        System.out.println("pouzij pocitac na soubory - kontrola souborů");
        System.out.println("zvol misto [pozice] - výběr místa v učebně");
        System.out.println("mluv [postava] - rozhovor s postavou");
        System.out.println("inventar - zobrazení inventáře");
        System.out.println("uloz - uložení aktuálního postupu");
        System.out.println("nacti - načtení uloženého postupu");
        System.out.println("konec - ukončení hry");
        System.out.println();
    }

    private Predmet najdiPredmet(String id) {

        return predmety.stream()
                .filter(p -> p.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private NPC najdiNPC(String id) {

        return npc.stream()
                .filter(n -> n.getNpcId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    private Lokace najdiLokaciPodleIdNeboNazvu(String hodnota) {

        return lokace.stream()
                .filter(l -> TextUtils.normalizuj(l.getLokalitaId()).equals(TextUtils.normalizuj(hodnota))
                        || TextUtils.normalizuj(l.getNazev()).equals(TextUtils.normalizuj(hodnota)))
                .findFirst()
                .orElse(null);
    }

}
