package pl.uczelnia.bankkrwi.dto;

import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;

public record PozycjaRankinguDto(
    Long dawcaId,
    String nazwa,
    GrupaKrwi grupaKrwi,
    Long sumaMl,
    Long liczbaDonacji
) {}
