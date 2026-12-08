package data;

/** Température fictive qui diminue avec la profondeur. */
public record CapteurTemperature(String id) implements Instrument {
    @Override
    public String libelle() { return "Température · " + id; }

    @Override
    public Mesure mesurer(Position position, long numeroPas) {
        double valeur = 15.0 - 0.1 * position.getProfondeur();
        return new Mesure("Température", valeur, "°C", numeroPas, position, id);
    }
}
