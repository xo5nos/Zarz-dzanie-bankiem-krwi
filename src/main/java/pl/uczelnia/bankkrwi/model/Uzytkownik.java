package pl.uczelnia.bankkrwi.model;

import jakarta.persistence.*;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.Plec;
import pl.uczelnia.bankkrwi.model.enums.Rola;
import java.time.LocalDate;

@Entity
@Table(name = "uzytkownik")
public class Uzytkownik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String haslo;

    @Column(nullable = false)
    private String nazwa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rola rola;

    @Enumerated(EnumType.STRING)
    private GrupaKrwi grupaKrwi;

    @Enumerated(EnumType.STRING)
    private Plec plec;

    private LocalDate dataOstatniejDonacji;

    public Uzytkownik() {}

    public Uzytkownik(String email, String haslo, String nazwa, Rola rola, GrupaKrwi grupaKrwi, Plec plec) {
        this.email = email;
        this.haslo = haslo;
        this.nazwa = nazwa;
        this.rola = rola;
        this.grupaKrwi = grupaKrwi;
        this.plec = plec;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getHaslo() { return haslo; }
    public void setHaslo(String haslo) { this.haslo = haslo; }

    public String getNazwa() { return nazwa; }
    public void setNazwa(String nazwa) { this.nazwa = nazwa; }

    public Rola getRola() { return rola; }
    public void setRola(Rola rola) { this.rola = rola; }

    public GrupaKrwi getGrupaKrwi() { return grupaKrwi; }
    public void setGrupaKrwi(GrupaKrwi grupaKrwi) { this.grupaKrwi = grupaKrwi; }

    public Plec getPlec() { return plec; }
    public void setPlec(Plec plec) { this.plec = plec; }

    public LocalDate getDataOstatniejDonacji() { return dataOstatniejDonacji; }
    public void setDataOstatniejDonacji(LocalDate dataOstatniejDonacji) { this.dataOstatniejDonacji = dataOstatniejDonacji; }
}
