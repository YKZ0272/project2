
import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;

public class Game {

    Hrac hrac;
    ArrayList<Lokace> lokace;
    ArrayList<Predmet> predmety;
    ArrayList<NPC> npc;

    public Game() {
        hrac = new Hrac();
        lokace = new ArrayList<>();
        predmety = new ArrayList<>();
        npc = new ArrayList<>();
    }

    public void spustHru() throws Exception {

        System.out.println("Hráč vytvořen.");
        System.out.println("Aktuální lokace: " + hrac.aktualniLokalita);

        // NAČTENÍ LOKACÍ

        Scanner scanner = new Scanner(new File("resources/lokality.csv"));

        scanner.nextLine();

        while (scanner.hasNextLine()) {

            String radek = scanner.nextLine();

            String[] udaje = radek.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

            for (int i = 0; i < udaje.length; i++) {
                udaje[i] = udaje[i].replace("\"", "");
            }

            Lokace novaLokace = new Lokace(
                    udaje[0],
                    udaje[1],
                    udaje[2],
                    udaje[3],
                    udaje[4]
            );

            lokace.add(novaLokace);
        }

        scanner.close();

        System.out.println("Počet načtených lokací: " + lokace.size());


        // NAČTENÍ PŘEDMĚTŮ

        Scanner scannerPredmetu = new Scanner(new File("resources/predmety.csv"));

        scannerPredmetu.nextLine();

        while (scannerPredmetu.hasNextLine()) {

            String radek = scannerPredmetu.nextLine();

            String[] udaje = radek.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

            for (int i = 0; i < udaje.length; i++) {
                udaje[i] = udaje[i].replace("\"", "");
            }

            Predmet novyPredmet = new Predmet(
                    udaje[0],
                    udaje[1],
                    udaje[2],
                    udaje[3],
                    udaje[4],
                    udaje[5].equalsIgnoreCase("ano"),
                    udaje[6].equalsIgnoreCase("ano"),
                    udaje[7],
                    udaje[8].equalsIgnoreCase("ano")
            );

            predmety.add(novyPredmet);
        }

        scannerPredmetu.close();


        // AUTOMATICKÉ PŘIDĚLENÍ TELEFONU

        for (Predmet predmet : predmety) {
            if (predmet.predmetId.equals("telefon")) {
                hrac.pridejPredmet(predmet);
                break;
            }
        }

        System.out.println("Počet načtených předmětů: " + predmety.size());


        // NAČTENÍ NPC

        Scanner scannerNPC = new Scanner(new File("resources/NPC.csv"));

        scannerNPC.nextLine();

        while (scannerNPC.hasNextLine()) {

            String radek = scannerNPC.nextLine();

            String[] udaje = radek.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

            if (udaje.length != 7) {
                System.out.println("Chybný řádek NPC: " + radek);
                continue;
            }

            for (int i = 0; i < udaje.length; i++) {
                udaje[i] = udaje[i].replace("\"", "");
            }

            NPC noveNPC = new NPC(
                    udaje[0],
                    udaje[1],
                    udaje[2],
                    udaje[3],
                    udaje[4],
                    udaje[5],
                    udaje[6]
            );

            npc.add(noveNPC);
        }

        scannerNPC.close();

        System.out.println("Počet načtených NPC: " + npc.size());


        // ÚVODNÍ OBRAZOVKA

        System.out.println();
        System.out.println("================================");
        System.out.println("       CHEAT or repeat!");
        System.out.println("================================");
        System.out.println("Vítej ve hře, Denisi!");
        System.out.println("Napiš 'pomoc' pro seznam příkazů.");

        hrac.vypisDostupneLokace(lokace);


        // HLAVNÍ HERNÍ CYKLUS

        Scanner vstup = new Scanner(System.in);

        boolean hraBezi = true;

        while (hraBezi) {

            System.out.print("> ");
            String prikaz = vstup.nextLine().trim();

            if (prikaz.equalsIgnoreCase("konec")) {

                hraBezi = false;
                System.out.println("Ukončuješ hru.");

            } else if (prikaz.equalsIgnoreCase("inventar")) {

                hrac.vypisInventar();

            } else if (prikaz.equalsIgnoreCase("pomoc")) {

                System.out.println("Dostupné příkazy:");
                System.out.println("- jdi [lokace]");
                System.out.println("- prozkoumej");
                System.out.println("- prohledni [předmět]");
                System.out.println("- seber [předmět]");
                System.out.println("- poloz [předmět]");
                System.out.println("- inventar");
                System.out.println("- pouzij [předmět]");
                System.out.println("- pouzij [předmět] na [postavu]");
                System.out.println("- mluv [postava]");
                System.out.println("- konec");

            } else if (prikaz.toLowerCase().startsWith("jdi ")) {
                String cil = prikaz.substring(4).trim();

                String puvodniLokalita = hrac.aktualniLokalita;

                hrac.prejdiDoLokace(cil, lokace);

                if (!puvodniLokalita.equalsIgnoreCase(hrac.aktualniLokalita)) {
                    hrac.vypisObsahLokace(predmety, npc, lokace);
                }


            } else if (prikaz.toLowerCase().startsWith("prohledni ")) {
                String nazev = prikaz.substring(10).trim();

                if (nazev.equalsIgnoreCase("kos")
                        || nazev.equalsIgnoreCase("koš")) {

                    if (!hrac.aktualniLokalita.equalsIgnoreCase("hala")) {
                        System.out.println("Tento koš se tady nenachází.");
                    } else {
                        Predmet.ziskejPredmet(
                                "tahak_matematika", hrac, predmety
                        );
                    }

                } else if (nazev.equalsIgnoreCase("stul")
                        || nazev.equalsIgnoreCase("stůl")) {

                    if (!hrac.aktualniLokalita.equalsIgnoreCase("trida")) {
                        System.out.println("Tento stůl se tady nenachází.");
                    } else {
                        hrac.stulProhledan = true;

                        System.out.println("Prohledal jsi učitelský stůl.");
                        System.out.println("Na stole vidíš:");

                        boolean necoNaStole = false;

                        for (Predmet predmet : predmety) {
                            if (predmet.vychoziLokalita.equalsIgnoreCase("trida")
                                    && (predmet.predmetId.equalsIgnoreCase("pero")
                                    || predmet.predmetId.equalsIgnoreCase("klic_kabinet"))) {

                                System.out.println("- " + predmet.nazev);
                                necoNaStole = true;
                            }
                        }

                        if (!necoNaStole) {
                            System.out.println("Na stole už nic není.");
                        }
                    }

                } else {
                    hrac.prohledniPredmet(nazev, predmety);
                }


        } else if (prikaz.toLowerCase().startsWith("seber ")) {

                String nazev = prikaz.substring(6).trim();
                hrac.seberPredmet(nazev, predmety);

            } else if (prikaz.toLowerCase().startsWith("poloz ")) {

                String nazev = prikaz.substring(6).trim();
                hrac.polozPredmet(nazev, predmety);

            } else if (prikaz.equalsIgnoreCase("pouzij telefon na volat")) {

                hrac.zavolejStudentum(predmety);

            } else if (prikaz.equalsIgnoreCase("pouzij telefon na fotit")) {

                System.out.println("Fotografování zatím není implementováno.");

            } else if (prikaz.toLowerCase().startsWith("pouzij ")
                    && prikaz.toLowerCase().contains(" na ")) {

                String[] casti = prikaz.substring(7).split(" na ", 2);

                hrac.pouzijPredmetNaNPC(
                        casti[0].trim(),
                        casti[1].trim()
                );

            } else if (prikaz.toLowerCase().startsWith("pouzij ")) {

                String nazevPredmetu = prikaz.substring(7).trim();
                hrac.pouzijPredmet(nazevPredmetu, predmety);

            } else if (prikaz.toLowerCase().startsWith("mluv ")) {

                hrac.mluvSNPC(prikaz, npc, predmety, lokace);

            } else {

                System.out.println("Tomuto příkazu nerozumím.");

            }
        }

        vstup.close();
    }
}
