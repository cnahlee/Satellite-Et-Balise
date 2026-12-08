package data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Stocke les mesures dans l'ordre de collecte, avec une capacité fixe. */
public final class MemoireBalise {
    private final int capacite;
    private final List<Mesure> mesures = new ArrayList<>();

    public MemoireBalise(int capacite) {
        if (capacite <= 0) throw new IllegalArgumentException("La capacité doit être positive");
        this.capacite = capacite;
    }

    public int getCapacite() { return capacite; }
    public int getNombreMesures() { return mesures.size(); }
    public boolean estPleine() { return mesures.size() == capacite; }
    public List<Mesure> getMesures() { return List.copyOf(mesures); }

    void ajouter(Mesure mesure) {
        if (estPleine()) throw new IllegalStateException("La mémoire est pleine");
        mesures.add(Objects.requireNonNull(mesure, "mesure"));
    }

    void vider() { mesures.clear(); }
}
