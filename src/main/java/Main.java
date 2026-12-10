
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

        for (Lokace lokalita : lokace) {
            System.out.println(lokalita.nazev);
        }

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

        System.out.println("Počet načtených předmětů: " + predmety.size());

        for (Predmet predmet : predmety) {
            System.out.println(predmet.nazev);
        }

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

        for (NPC postava : npc) {
            System.out.println(postava.jmeno);
        }

        hrac.vypisInventar();

    }
}
