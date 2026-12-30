package pl.uczelnia.bankkrwi.model;

import jakarta.persistence.*;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.StatusJednostki;
import java.time.LocalDate;

@Entity
@Table(name = "jednostka_krwi")
public class JednostkaKrwi {

    private static final int DNI_WAZNOSCI = 42;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String kodWoreczka;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GrupaKrwi grupaKrwi;

    private LocalDate dataPobrania;

    private LocalDate dataWaznosci;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusJednostki status = StatusJednostki.DOSTEPNA;

    @OneToOne
    @JoinColumn(name = "donacja_id")
    private Donacja donacja;

    @ManyToOne
    @JoinColumn(name = "zapotrzebowanie_id")
    private Zapotrzebowanie zapotrzebowanie;

    public JednostkaKrwi() {}

    public JednostkaKrwi(String kodWoreczka, Donacja donacja, StatusJednostki status) {
        this.kodWoreczka = kodWoreczka;
        this.donacja = donacja;
        this.status = status;
        this.grupaKrwi = donacja.getDawca().getGrupaKrwi();
        this.dataPobrania = donacja.getDataDonacji();
        this.dataWaznosci = dataPobrania.plusDays(DNI_WAZNOSCI);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getKodWoreczka() { return kodWoreczka; }
    public void setKodWoreczka(String kodWoreczka) { this.kodWoreczka = kodWoreczka; }

    public GrupaKrwi getGrupaKrwi() { return grupaKrwi; }
    public void setGrupaKrwi(GrupaKrwi grupaKrwi) { this.grupaKrwi = grupaKrwi; }

    public LocalDate getDataPobrania() { return dataPobrania; }
    public void setDataPobrania(LocalDate dataPobrania) { this.dataPobrania = dataPobrania; }

    public LocalDate getDataWaznosci() { return dataWaznosci; }
    public void setDataWaznosci(LocalDate dataWaznosci) { this.dataWaznosci = dataWaznosci; }

    public StatusJednostki getStatus() { return status; }
    public void setStatus(StatusJednostki status) { this.status = status; }

    public Donacja getDonacja() { return donacja; }
    public void setDonacja(Donacja donacja) { this.donacja = donacja; }

    public Zapotrzebowanie getZapotrzebowanie() { return zapotrzebowanie; }
    public void setZapotrzebowanie(Zapotrzebowanie zapotrzebowanie) { this.zapotrzebowanie = zapotrzebowanie; }
}
