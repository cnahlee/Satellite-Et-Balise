package data;

/** Salinité fictive qui augmente avec la profondeur. */
public record CapteurSalinite(String id) implements Instrument {
    @Override
    public String libelle() { return "Salinité · " + id; }

    @Override
    public Mesure mesurer(Position position, long numeroPas) {
        double valeur = 34.0 + 0.01 * position.getProfondeur();
        return new Mesure("Salinité", valeur, "g/kg", numeroPas, position, id);
    }
}
