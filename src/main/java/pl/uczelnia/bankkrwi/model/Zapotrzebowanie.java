package pl.uczelnia.bankkrwi.model;

import jakarta.persistence.*;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.Pilnosc;
import pl.uczelnia.bankkrwi.model.enums.StatusZapotrzebowania;
import java.time.LocalDateTime;

@Entity
@Table(name = "zapotrzebowanie")
public class Zapotrzebowanie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "szpital_id")
    private Uzytkownik szpital;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GrupaKrwi grupaKrwi;

    private int liczbaJednostek;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Pilnosc pilnosc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusZapotrzebowania status = StatusZapotrzebowania.ZLOZONE;

    @Column(nullable = false)
    private LocalDateTime dataZlozenia = LocalDateTime.now();

    public Zapotrzebowanie() {}

    public Zapotrzebowanie(Uzytkownik szpital, GrupaKrwi grupaKrwi, int liczbaJednostek, Pilnosc pilnosc) {
        this.szpital = szpital;
        this.grupaKrwi = grupaKrwi;
        this.liczbaJednostek = liczbaJednostek;
        this.pilnosc = pilnosc;
    }

    public boolean isOtwarte() {
        return status == StatusZapotrzebowania.ZLOZONE || status == StatusZapotrzebowania.W_REALIZACJI;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Uzytkownik getSzpital() { return szpital; }
    public void setSzpital(Uzytkownik szpital) { this.szpital = szpital; }

    public GrupaKrwi getGrupaKrwi() { return grupaKrwi; }
    public void setGrupaKrwi(GrupaKrwi grupaKrwi) { this.grupaKrwi = grupaKrwi; }

    public int getLiczbaJednostek() { return liczbaJednostek; }
    public void setLiczbaJednostek(int liczbaJednostek) { this.liczbaJednostek = liczbaJednostek; }

    public Pilnosc getPilnosc() { return pilnosc; }
    public void setPilnosc(Pilnosc pilnosc) { this.pilnosc = pilnosc; }

    public StatusZapotrzebowania getStatus() { return status; }
    public void setStatus(StatusZapotrzebowania status) { this.status = status; }

    public LocalDateTime getDataZlozenia() { return dataZlozenia; }
    public void setDataZlozenia(LocalDateTime dataZlozenia) { this.dataZlozenia = dataZlozenia; }
}
