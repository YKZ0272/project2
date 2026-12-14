
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class HerniDataLoader {

    public List<Lokace> nactiLokace() throws IOException {
        List<Lokace> lokace = new ArrayList<>();
        List<String[]> radky = nactiCSV(
                "lokality.csv", 5, "lokalita_id"
        );

        for (String[] udaje : radky) {
            lokace.add(new Lokace(
                    udaje[0],
                    udaje[1],
                    udaje[2],
                    udaje[3],
                    udaje[4]
            ));
        }

        return lokace;
    }

    public List<Predmet> nactiPredmety() throws IOException {
        List<Predmet> predmety = new ArrayList<>();
        List<String[]> radky = nactiCSV(
                "predmety.csv", 9, "predmet_id"
        );

        for (String[] udaje : radky) {
            predmety.add(new Predmet(
                    udaje[0],
                    udaje[1],
                    udaje[2],
                    udaje[3],
                    udaje[4],
                    jeAno(udaje[5]),
                    jeAno(udaje[6]),
                    udaje[7],
                    jeAno(udaje[8])
            ));
        }

        return predmety;
    }

    public List<NPC> nactiNPC() throws IOException {
        List<NPC> npc = new ArrayList<>();
        List<String[]> radky = nactiCSV(
                "npc.csv", 7, "npc_id"
        );

        for (String[] udaje : radky) {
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

        return npc;
    }

    private List<String[]> nactiCSV(
            String nazevSouboru,
            int pocetSloupcu,
            String nazevPrvnihoSloupce
    ) throws IOException {

        List<String[]> vysledek = new ArrayList<>();

        try (BufferedReader reader = otevriSoubor(nazevSouboru)) {
            String radek;
            int cisloRadku = 0;

            while ((radek = reader.readLine()) != null) {
                cisloRadku++;

                if (radek.isBlank()) {
                    continue;
                }

                String[] udaje = rozdelRadek(radek);

                String prvniSloupec = udaje[0]
                        .replace("\uFEFF", "")
                        .trim();

                if (prvniSloupec.equalsIgnoreCase(nazevPrvnihoSloupce)) {
                    continue;
                }

                if (udaje.length < pocetSloupcu) {
                    throw new IOException(
                            "Chybny radek " + cisloRadku
                                    + " v souboru " + nazevSouboru
                                    + ". Ocekavano alespon " + pocetSloupcu
                                    + " sloupcu, nalezeno " + udaje.length + "."
                    );
                }

                vysledek.add(udaje);
            }
        }

        return vysledek;
    }

    private BufferedReader otevriSoubor(String nazevSouboru)
            throws IOException {

        InputStream resource = getClass()
                .getClassLoader()
                .getResourceAsStream(nazevSouboru);

        if (resource != null) {
            return new BufferedReader(
                    new InputStreamReader(resource, StandardCharsets.UTF_8)
            );
        }

        Path cesta = Path.of("resources", nazevSouboru);

        if (!Files.exists(cesta)) {
            throw new IOException(
                    "Soubor nebyl nalezen: " + cesta.toAbsolutePath()
            );
        }

        return Files.newBufferedReader(cesta, StandardCharsets.UTF_8);
    }

    private String[] rozdelRadek(String radek) {
        List<String> hodnoty = new ArrayList<>();
        StringBuilder hodnota = new StringBuilder();
        boolean vUvozovkach = false;

        for (int i = 0; i < radek.length(); i++) {
            char znak = radek.charAt(i);

            if (znak == '"') {
                if (vUvozovkach
                        && i + 1 < radek.length()
                        && radek.charAt(i + 1) == '"') {

                    hodnota.append('"');
                    i++;

                } else {
                    vUvozovkach = !vUvozovkach;
                }

            } else if (znak == ',' && !vUvozovkach) {
                hodnoty.add(hodnota.toString().trim());
                hodnota.setLength(0);

            } else {
                hodnota.append(znak);
            }
        }

        hodnoty.add(hodnota.toString().trim());

        return hodnoty.toArray(new String[0]);
    }

    private boolean jeAno(String hodnota) {
        return "ano".equalsIgnoreCase(hodnota.trim());
    }
}
