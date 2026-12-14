import java.util.Arrays;

public enum Prikaz {
    KONEC("konec"),
    NAPOVEDA("napoveda", "pomoc"),
    INVENTAR("inventar"),
    PROZKOUMEJ("prozkoumej"),
    PROHLEDNI("prohledni"),
    JDI("jdi"),
    SEBER("seber", "vezmi"),
    POLOZ("poloz"),
    POUZIJ("pouzij"),
    ZVOL("zvol"),
    MLUV("mluv"),
    ULOZ("uloz"),
    NACTI("nacti"),
    NEZNAMY;

    private final String[] aliasy;

    Prikaz(String... aliasy) {
        this.aliasy = aliasy;
    }

    public static Prikaz najdi(String text) {
        String hledany = TextUtils.normalizuj(text);

        return Arrays.stream(values())
                .filter(prikaz -> prikaz != NEZNAMY)
                .filter(prikaz -> Arrays.asList(prikaz.aliasy).contains(hledany))
                .findFirst()
                .orElse(NEZNAMY);
    }
}
