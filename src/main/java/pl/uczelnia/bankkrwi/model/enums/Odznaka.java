package pl.uczelnia.bankkrwi.model.enums;

public enum Odznaka {
    BRAK("Brak odznaki", 0, 0),
    ZHDK_III("Zasłużony Honorowy Dawca Krwi III stopnia", 5000, 6000),
    ZHDK_II("Zasłużony Honorowy Dawca Krwi II stopnia", 10000, 12000),
    ZHDK_I("Zasłużony Honorowy Dawca Krwi I stopnia", 15000, 18000),
    HDK_ZDN("Honorowy Dawca Krwi – Zasłużony dla Zdrowia Narodu", 20000, 20000);

    private final String nazwa;
    private final int progKobietMl;
    private final int progMezczyznMl;

    Odznaka(String nazwa, int progKobietMl, int progMezczyznMl) {
        this.nazwa = nazwa;
        this.progKobietMl = progKobietMl;
        this.progMezczyznMl = progMezczyznMl;
    }

    public String getNazwa() {
        return nazwa;
    }

    public int getProgMl(Plec plec) {
        return plec == Plec.KOBIETA ? progKobietMl : progMezczyznMl;
    }
}
