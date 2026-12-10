
import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) throws Exception {

        Hrac hrac = new Hrac();

        System.out.println("Hráč vytvořen.");
        System.out.println("Aktuální lokace: " + hrac.aktualniLokalita);

        ArrayList<Lokace> lokace = new ArrayList<>();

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

        ArrayList<Predmet> predmety = new ArrayList<>();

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

        for (Predmet predmet : predmety) {
            if (predmet.predmetId.equals("telefon")) {
                hrac.pridejPredmet(predmet);
                break;
            }
        }

        System.out.println("Počet načtených předmětů: " + predmety.size());

        ArrayList<NPC> npc = new ArrayList<>();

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


        System.out.println();
        System.out.println("================================");
        System.out.println("       CHEAT or repeat!");
        System.out.println("================================");
        System.out.println("Vítej ve hře, Denisi!");
        System.out.println("Napiš 'pomoc' pro seznam příkazů.");

        hrac.vypisDostupneLokace(lokace);

        Scanner vstup = new Scanner(System.in);

        boolean hraBezi = true;

        while (hraBezi) {

            System.out.print("\n> ");

            String prikaz = vstup.nextLine().trim();

            if (prikaz.equalsIgnoreCase("konec")) {

                hraBezi = false;
                System.out.println("Ukončuješ hru. Hodně štěstí u zkoušky!");

            } else if (prikaz.equalsIgnoreCase("inventar")) {

                hrac.vypisInventar();

            } else if (prikaz.toLowerCase().startsWith("seber ")) {
                String nazevPredmetu = prikaz.substring(6).trim();
                hrac.seberPredmet(nazevPredmetu, predmety);

            } else if (prikaz.equalsIgnoreCase("prozkoumej")) {

                hrac.prozkoumej(lokace, predmety);

            } else if (prikaz.equalsIgnoreCase("pomoc")) {

                System.out.println("Dostupné příkazy:");
                System.out.println("jdi [lokace] - přesun do jiné lokace");
                System.out.println("inventar - zobrazí inventář");
                System.out.println("pomoc - zobrazí příkazy");
                System.out.println("konec - ukončí hru");
                System.out.println("- seber [název předmětu] – sebere předmět");

            } else if (prikaz.toLowerCase().startsWith("jdi ")) {

                String cil = prikaz.substring(4).trim();

                hrac.prejdiDoLokace(cil, lokace);
                hrac.vypisDostupneLokace(lokace);

            } else {

                System.out.println("Tomuto příkazu nerozumím. Zkus napsat 'pomoc'.");
            }
        }

    }
}
