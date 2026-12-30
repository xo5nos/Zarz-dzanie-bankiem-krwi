package pl.uczelnia.bankkrwi.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "donacja")
public class Donacja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "dawca_id")
    private Uzytkownik dawca;

    @ManyToOne
    @JoinColumn(name = "pracownik_id")
    private Uzytkownik pracownik;

    @Column(nullable = false)
    private LocalDate dataDonacji;

    private int objetoscMl;

    private String placowka;

    private boolean badanieZaliczone;

    public Donacja() {}

    public Donacja(Uzytkownik dawca, Uzytkownik pracownik, LocalDate dataDonacji, int objetoscMl,
                   String placowka, boolean badanieZaliczone) {
        this.dawca = dawca;
        this.pracownik = pracownik;
        this.dataDonacji = dataDonacji;
        this.objetoscMl = objetoscMl;
        this.placowka = placowka;
        this.badanieZaliczone = badanieZaliczone;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Uzytkownik getDawca() { return dawca; }
    public void setDawca(Uzytkownik dawca) { this.dawca = dawca; }

    public Uzytkownik getPracownik() { return pracownik; }
    public void setPracownik(Uzytkownik pracownik) { this.pracownik = pracownik; }

    public LocalDate getDataDonacji() { return dataDonacji; }
    public void setDataDonacji(LocalDate dataDonacji) { this.dataDonacji = dataDonacji; }

    public int getObjetoscMl() { return objetoscMl; }
    public void setObjetoscMl(int objetoscMl) { this.objetoscMl = objetoscMl; }

    public String getPlacowka() { return placowka; }
    public void setPlacowka(String placowka) { this.placowka = placowka; }

    public boolean isBadanieZaliczone() { return badanieZaliczone; }
    public void setBadanieZaliczone(boolean badanieZaliczone) { this.badanieZaliczone = badanieZaliczone; }
}
