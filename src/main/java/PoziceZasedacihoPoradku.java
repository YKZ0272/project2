import java.util.Optional;

/** Mozne pozice, ktere si Denis muze vybrat ve zkousejici tride. */
public enum PoziceZasedacihoPoradku {
    PREDNI("predni"),
    PROSTREDNI("prostredni"),
    ZADNI("zadni");

    private final String text;

    PoziceZasedacihoPoradku(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public static Optional<PoziceZasedacihoPoradku> zTextu(String text) {
        String hledany = TextUtils.normalizuj(text);

        for (PoziceZasedacihoPoradku pozice : values()) {
            if (pozice.text.equals(hledany)) {
                return Optional.of(pozice);
            }
        }

        return Optional.empty();
    }
}
