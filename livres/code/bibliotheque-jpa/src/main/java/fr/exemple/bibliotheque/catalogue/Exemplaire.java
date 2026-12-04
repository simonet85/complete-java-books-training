package fr.exemple.bibliotheque.catalogue;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "exemplaire")
public class Exemplaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_barre", nullable = false, unique = true, length = 20)
    private String codeBarre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livre_id")
    private Livre livre;

    protected Exemplaire() {
        // exigé par JPA
    }

    Exemplaire(Livre livre, String codeBarre) { // seul Livre crée un exemplaire
        this.livre = livre;
        this.codeBarre = codeBarre;
    }

    public Long id() { return id; }
    public String codeBarre() { return codeBarre; }
    public Livre livre() { return livre; }
}
