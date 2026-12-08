package data;

/** Produit une mesure simulée à une position et à un pas donnés. */
public interface Instrument {
    Mesure mesurer(Position position, long numeroPas);

    default String libelle() { return getClass().getSimpleName(); }
}
