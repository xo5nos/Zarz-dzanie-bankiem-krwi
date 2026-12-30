package pl.uczelnia.bankkrwi.dto;

import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.Odznaka;

public record StatystykiDawcyDto(
    String nazwa,
    GrupaKrwi grupaKrwi,
    long sumaMl,
    long liczbaDonacji,
    long wydane,
    long wyrzucone,
    long wMagazynie,
    Odznaka odznaka,
    Odznaka nastepnaOdznaka,
    int celMl,
    int procentPostepu,
    long brakujeMl
) {}
