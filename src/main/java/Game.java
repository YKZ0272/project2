import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Game {

    private Hrac hrac;
    private ArrayList<Lokace> lokace;
    private ArrayList<Predmet> predmety;
    private ArrayList<NPC> npc;
    private boolean tahakMatematikaOdhalen = false;

    public Game() {
        hrac = new Hrac();
        lokace = new ArrayList<>();
        predmety = new ArrayList<>();
        npc = new ArrayList<>();
    }

    public static void main(String[] args) throws IOException {
        Game hra = new Game();
        hra.spustHru();
    }

    public void spustHru() throws IOException {

        nactiLokace();
        nactiPredmety();
        nactiNPC();

        Predmet telefon = najdiPredmet("telefon");

        if (telefon == null) {
            System.out.println("Chyba: V predmety.csv chybí telefon.");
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

        Scanner vstup = new Scanner(System.in);

        while (!hrac.hraSkoncila && vstup.hasNextLine()) {

            System.out.print("> ");
            String prikaz = vstup.nextLine().trim();

            if (prikaz.isEmpty()) {
                continue;
            }

            zpracujPrikaz(prikaz);
        }

        System.out.println("Hra skončila.");
    }

    private void zpracujPrikaz(String prikaz) {

        String prikazMale = prikaz.toLowerCase(Locale.ROOT);

        if (prikazMale.equals("konec")) {

            hrac.hraSkoncila = true;
            System.out.println("Ukončuješ hru.");

        } else if (prikazMale.equals("napoveda")
                || prikazMale.equals("pomoc")) {

            vypisNapovedu();

        } else if (prikazMale.equals("inventar")) {

            hrac.vypisInventar();

        } else if (prikazMale.equals("prozkoumej")
                || prikazMale.equals("prohledni")) {

            prozkoumejAktualniLokaci();

        } else if (prikazMale.equals("jdi domu")) {

            String puvodniLokace = hrac.aktualniLokalita;

            hrac.prejdiDomu(lokace);

            if (!hrac.hraSkoncila
                    && !puvodniLokace.equals(hrac.aktualniLokalita)) {

                prozkoumejAktualniLokaci();
                hrac.vypisDostupneLokace(lokace);
            }

        } else if (prikazMale.startsWith("jdi ")) {

            String cil = prikaz.substring(4).trim();
            String puvodniLokace = hrac.aktualniLokalita;

            hrac.prejdiDoLokace(cil, lokace, npc, predmety);

            if (!puvodniLokace.equals(hrac.aktualniLokalita)
                    && !hrac.hraSkoncila) {

                prozkoumejAktualniLokaci();
                hrac.vypisDostupneLokace(lokace);
            }

        } else if (prikazMale.startsWith("prohledni ")) {

            prohledniObjekt(prikaz.substring(10).trim());

        } else if (prikazMale.startsWith("seber ")
                || prikazMale.startsWith("vezmi ")) {

            int mezera = prikaz.indexOf(' ');
            String nazev = prikaz.substring(mezera + 1).trim();

            String normalizovany = nazev.toLowerCase(Locale.ROOT)
                    .replace("á", "a")
                    .replace(" ", "_");

            if (normalizovany.equals("tahak")
                    || normalizovany.equals("tahak_matematika")) {

                if (!hrac.aktualniLokalita.equalsIgnoreCase("hala")) {
                    System.out.println("Tahák matematika se tady nenachází.");

                } else if (!tahakMatematikaOdhalen) {
                    System.out.println("Nejdřív musíš prohledat odpadkový koš.");

                } else {
                    hrac.seberPredmet("tahak_matematika", predmety);
                }

            } else {
                hrac.seberPredmet(nazev, predmety);
            }

        } else if (prikazMale.startsWith("poloz ")) {

            hrac.polozPredmet(
                    prikaz.substring(6).trim(),
                    lokace,
                    predmety
            );

        } else if (prikazMale.equals("pouzij telefon na volat")) {

            hrac.pouzijAkciPredmetu("telefon", "volat", predmety);

        } else if (prikazMale.equals("pouzij telefon na fotit")) {

            hrac.pouzijAkciPredmetu("telefon", "fotit", predmety);

        } else if (prikazMale.equals("pouzij pocitac")) {

            hrac.pouzijPocitac("", predmety);

        } else if (prikazMale.equals("pouzij pocitac na prohlizec")) {

            hrac.pouzijPocitac("prohlizec", predmety);

        } else if (prikazMale.equals("pouzij pocitac na soubory")) {

            hrac.pouzijPocitac("soubory", predmety);

        } else if (prikazMale.startsWith("zvol misto ")) {

            String pozice = prikaz.substring(11).trim();
            hrac.vyberMistoZasedacihoPoradku(pozice, predmety);

        } else if (prikazMale.startsWith("pouzij ")
                && prikazMale.contains(" na ")) {

            String[] casti = prikaz.substring(7).split(" na ", 2);

            if (casti.length == 2) {
                hrac.pouzijPredmetNaCil(
                        casti[0].trim(),
                        casti[1].trim(),
                        npc,
                        predmety
                );
            } else {
                System.out.println("Neplatný příkaz.");
            }

        } else if (prikazMale.startsWith("pouzij ")) {

            String nazev = prikaz.substring(7).trim();
            hrac.pouzijPredmet(nazev, lokace);

        } else if (prikazMale.startsWith("mluv ")) {

            boolean melPlanek = hrac.maZiskanyPredmet("skolni_planek");

            hrac.mluvSNPC(prikaz, npc, predmety, lokace);

            if (!melPlanek && hrac.maZiskanyPredmet("skolni_planek")) {
                prozkoumejAktualniLokaci();
                hrac.vypisDostupneLokace(lokace);
            }

        } else {

            System.out.println("Denis ti nerozumí. Napiš 'napoveda' pro seznam příkazů.");
        }
    }

    private void prozkoumejAktualniLokaci() {

        hrac.prozkoumej(lokace, predmety);

        if (hrac.maZiskanyPredmet("skolni_planek")) {
            vypisPostavyVLokaci();
        }
    }

    private void vypisPostavyVLokaci() {

        Lokace aktualni = lokace.stream()
                .filter(l -> l.lokalitaId.equalsIgnoreCase(hrac.aktualniLokalita))
                .findFirst()
                .orElse(null);

        if (aktualni == null) {
            return;
        }

        System.out.println();
        System.out.println("Postavy v okolí:");

        boolean nalezeno = false;

        for (NPC postava : npc) {

            if (postava.lokalita.equalsIgnoreCase(aktualni.nazev)) {

                System.out.println("- " + postava.jmeno);
                nalezeno = true;
            }
        }

        if (!nalezeno) {
            System.out.println("Nikdo se zde nenachází.");
        }
    }

    private void prohledniObjekt(String nazev) {

        if (nazev.equalsIgnoreCase("kos")
                || nazev.equalsIgnoreCase("koš")) {

            if (!hrac.aktualniLokalita.equalsIgnoreCase("hala")) {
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

        } else if (nazev.equalsIgnoreCase("regaly")
                || nazev.equalsIgnoreCase("regály")) {

            if (!hrac.aktualniLokalita.equalsIgnoreCase("knihovna")) {
                System.out.println("Knihovní regály se tady nenacházejí.");
                return;
            }

            System.out.println("Prohlédl sis knihovní regály.");

            for (Predmet predmet : predmety) {

                if (predmet.vychoziLokalita.equalsIgnoreCase("knihovna")
                        && (predmet.predmetId.equalsIgnoreCase("kniha_fantasy")
                        || predmet.predmetId.equalsIgnoreCase("kniha_romanticka")
                        || predmet.predmetId.equalsIgnoreCase("kniha_krimi"))
                        && !hrac.maZiskanyPredmet(predmet.predmetId)) {

                    System.out.println("- " + predmet.nazev);
                }
            }

        } else if (nazev.equalsIgnoreCase("stul")
                || nazev.equalsIgnoreCase("stůl")) {

            if (hrac.aktualniLokalita.equalsIgnoreCase("trida")) {

                System.out.println("Prohledal jsi učitelský stůl.");

                for (Predmet predmet : predmety) {

                    if (predmet.vychoziLokalita.equalsIgnoreCase("trida")
                            && !hrac.maZiskanyPredmet(predmet.predmetId)
                            && predmet.lzeSebrat) {

                        System.out.println("- " + predmet.nazev);
                    }
                }

            } else if (hrac.aktualniLokalita.equalsIgnoreCase("kabinet")) {

                System.out.println("Prohledal jsi stůl v kabinetu.");
                System.out.println("Na stole se nachází zadání testu.");
                System.out.println("Můžeš ho vyfotit telefonem.");

            } else {

                System.out.println("Tento stůl se tady nenachází.");
            }

        } else {

            System.out.println("Takový objekt tady nemůžeš prohledat.");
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
        System.out.println("konec - ukončení hry");
        System.out.println();
    }

    private void nactiLokace() throws IOException {

        List<String> radky = nactiCSV("lokality.csv");

        for (int i = 1; i < radky.size(); i++) {

            if (radky.get(i).isBlank()) {
                continue;
            }

            String[] udaje = rozdelRadek(radky.get(i));

            if (udaje.length < 5) {
                throw new IOException("Chybný řádek v lokality.csv: " + (i + 1));
            }

            lokace.add(new Lokace(
                    udaje[0],
                    udaje[1],
                    udaje[2],
                    udaje[3],
                    udaje[4]
            ));
        }
    }

    private void nactiPredmety() throws IOException {

        List<String> radky = nactiCSV("predmety.csv");

        for (int i = 1; i < radky.size(); i++) {

            if (radky.get(i).isBlank()) {
                continue;
            }

            String[] udaje = rozdelRadek(radky.get(i));

            if (udaje.length < 9) {
                throw new IOException("Chybný řádek v predmety.csv: " + (i + 1));
            }

            predmety.add(new Predmet(
                    udaje[0],
                    udaje[1],
                    udaje[2],
                    udaje[3],
                    udaje[4],
                    udaje[5].equalsIgnoreCase("ano"),
                    udaje[6].equalsIgnoreCase("ano"),
                    udaje[7],
                    udaje[8].equalsIgnoreCase("ano")
            ));
        }
    }

    private void nactiNPC() throws IOException {

        List<String> radky = nactiCSV("npc.csv");

        for (int i = 1; i < radky.size(); i++) {

            if (radky.get(i).isBlank()) {
                continue;
            }

            String[] udaje = rozdelRadek(radky.get(i));

            if (udaje.length < 7) {
                throw new IOException("Chybný řádek v npc.csv: " + (i + 1));
            }

            npc.add(new NPC(
                    udaje[0],
                    udaje[1],
                    udaje[2],
                    udaje[3],
                    udaje[4],
                    udaje[5],
                    udaje[6]
            ));
        }
    }

    private List<String> nactiCSV(String nazevSouboru) throws IOException {

        Path cesta = Path.of("resources", nazevSouboru);

        if (!Files.exists(cesta)) {
            throw new IOException(
                    "Soubor nebyl nalezen: " + cesta.toAbsolutePath()
            );
        }

        return Files.readAllLines(cesta, StandardCharsets.UTF_8);
    }

    private String[] rozdelRadek(String radek) {

        String[] hodnoty = radek.split(
                ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)",
                -1
        );

        for (int i = 0; i < hodnoty.length; i++) {

            hodnoty[i] = hodnoty[i].trim();

            if (hodnoty[i].startsWith("\"")
                    && hodnoty[i].endsWith("\"")
                    && hodnoty[i].length() >= 2) {

                hodnoty[i] = hodnoty[i].substring(
                        1,
                        hodnoty[i].length() - 1
                );

                hodnoty[i] = hodnoty[i].replace("\"\"", "\"");
            }
        }

        return hodnoty;
    }

    private Predmet najdiPredmet(String id) {

        return predmety.stream()
                .filter(p -> p.predmetId.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }
}