package pl.uczelnia.bankkrwi.model.enums;

public enum GrupaKrwi {
    ZERO_MINUS("0 Rh-"),
    ZERO_PLUS("0 Rh+"),
    A_MINUS("A Rh-"),
    A_PLUS("A Rh+"),
    B_MINUS("B Rh-"),
    B_PLUS("B Rh+"),
    AB_MINUS("AB Rh-"),
    AB_PLUS("AB Rh+");

    private final String etykieta;

    GrupaKrwi(String etykieta) {
        this.etykieta = etykieta;
    }

    public String getEtykieta() {
        return etykieta;
    }
}
