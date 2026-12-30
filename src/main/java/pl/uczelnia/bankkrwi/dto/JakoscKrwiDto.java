package pl.uczelnia.bankkrwi.dto;

public record JakoscKrwiDto(
    long zatwierdzone,
    long odrzucone,
    long wszystkie,
    double stosunek,
    double procentOdrzuconych
) {}
