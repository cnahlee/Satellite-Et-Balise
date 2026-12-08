import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import data.Balise;
import data.Domaine;
import data.EtatBalise;
import data.Position;
import data.Satellite;
import data.Simulation;
import data.Deplacement.Deplacement;
import data.Deplacement.DeplacementHorizontal;
import data.Deplacement.DeplacementSinusoidal;
import data.Deplacement.DeplacementStationnaire;
import data.Deplacement.DeplacementVertical;

/** Plain Java tests, matching the existing project's dependency-free test setup. */
public final class ModelCheck {
    public static void main(String[] args) {
        mouvementsEtBornes();
        changementDeStrategie();
        cycleEtDurees();
        attenteSansSatellite();
        concurrenceEtLiberation();
        perteEtReconnexion();
        satellitesEtPortee();
        validation();
        invariantsSurPlusieursCycles();
        System.out.println("PASS: 9 model checks (strategies, bounds, lifecycle, timing, waiting, "
                + "competition, loss/reconnect, range, validation and repeated cycles)");
    }

    private static void mouvementsEtBornes() {
        Domaine domaine = new Domaine(100, 50);
        Position origine = new Position(95, 20);
        position(new DeplacementHorizontal(4).calculerPosition(origine, 2, domaine), 3, 20);
        position(new DeplacementHorizontal(-4).calculerPosition(new Position(2, 20), 2, domaine), 94, 20);
        position(new DeplacementVertical(20).calculerPosition(origine, 2, domaine), 95, 50);
        position(new DeplacementVertical(-20).calculerPosition(origine, 2, domaine), 95, 0);
        position(new DeplacementStationnaire().calculerPosition(origine, 12, domaine), 95, 20);
        Deplacement sinus = new DeplacementSinusoidal(2, 10, 4);
        position(sinus.calculerPosition(origine, 0, domaine), 95, 20);
        position(sinus.calculerPosition(origine, 1, domaine), 97, 30);
        position(sinus.calculerPosition(origine, 2, domaine), 99, 20);
        position(sinus.calculerPosition(origine, 3, domaine), 1, 10);
        position(sinus.calculerPosition(origine, 4, domaine), 3, 20);
        position(new DeplacementSinusoidal(0, 100, 4).calculerPosition(origine, 1, domaine), 95, 50);
        position(new DeplacementSinusoidal(0, 100, 4).calculerPosition(origine, 3, domaine), 95, 0);
        position(domaine.normaliser(300, 70), 0, 50);
        position(domaine.normaliser(-300, -1), 0, 0);
    }

    private static void changementDeStrategie() {
        Balise balise = new Balise("B", new Position(10, 10), new DeplacementHorizontal(2), 3, 2, 5);
        Simulation simulation = simulation(List.of(balise), List.of());
        simulation.avancer();
        position(balise.getPosition(), 12, 10);
        balise.changerDeplacement(new DeplacementVertical(3));
        simulation.avancer();
        position(balise.getPosition(), 12, 13);
        simulation.avancer();
        position(balise.getPosition(), 12, 16);
        etat(balise, EtatBalise.REMONTEE);
        check(balise.getPasCollecte() == 3, "Strategy change reset collection duration");
        balise.changerDeplacement(new DeplacementHorizontal(100));
        simulation.avancer();
        position(balise.getPosition(), 12, 11); // Ascent must ignore exploration strategy.
    }

    private static void cycleEtDurees() {
        Balise balise = new Balise("B", new Position(50, 9), new DeplacementStationnaire(), 2, 3, 5);
        Satellite satellite = new Satellite("S", new Position(50, 0), 0, 0);
        Simulation simulation = simulation(List.of(balise), List.of(satellite));
        simulation.avancer();
        etat(balise, EtatBalise.COLLECTE);
        simulation.avancer();
        etat(balise, EtatBalise.REMONTEE);
        position(balise.getPosition(), 50, 9);
        simulation.avancer();
        position(balise.getPosition(), 50, 4);
        simulation.avancer();
        etat(balise, EtatBalise.ATTENTE);
        position(balise.getPosition(), 50, 0);
        simulation.avancer();
        etat(balise, EtatBalise.TRANSMISSION);
        check(balise.getPasTransmission() == 0, "Reservation consumed a transmission step");
        check(!satellite.estDisponible() && satellite.getBaliseConnectee() == balise, "Missing reservation");
        avancer(simulation, 2);
        etat(balise, EtatBalise.TRANSMISSION);
        check(balise.getPasTransmission() == 2, "Wrong transmission duration");
        simulation.avancer();
        etat(balise, EtatBalise.COLLECTE);
        check(satellite.estDisponible() && balise.getSatellite() == null, "Reservation not released");
        check(balise.getPasCollecte() == 0, "Collection counter not reset");
        position(balise.getPosition(), 50, 0); // No teleportation on success.
        balise.changerDeplacement(new DeplacementVertical(2));
        simulation.avancer();
        position(balise.getPosition(), 50, 2);
    }

    private static void attenteSansSatellite() {
        Balise balise = surface("B", 2);
        Satellite loin = new Satellite("S", new Position(150, 0), 0, 10);
        Simulation simulation = simulation(List.of(balise), List.of(loin));
        avancer(simulation, 8);
        etat(balise, EtatBalise.ATTENTE);
        check(loin.estDisponible(), "Out-of-range satellite reserved");
        Balise seule = surface("SEULE", 1);
        Simulation sansSatellites = simulation(List.of(seule), List.of());
        avancer(sansSatellites, 5);
        etat(seule, EtatBalise.ATTENTE);
        Simulation vide = simulation(List.of(), List.of());
        vide.avancer();
        check(vide.getNumeroPas() == 1, "Empty simulation did not advance");
    }

    private static void concurrenceEtLiberation() {
        Balise premiere = surface("A", 2);
        Balise seconde = surface("B", 2);
        Satellite satellite = new Satellite("S", new Position(50, 0), 0, 5);
        Simulation simulation = simulation(List.of(premiere, seconde), List.of(satellite));
        avancer(simulation, 3);
        etat(premiere, EtatBalise.TRANSMISSION);
        etat(seconde, EtatBalise.ATTENTE);
        check(satellite.getBaliseConnectee() == premiere, "Tie-break order not deterministic");
        avancer(simulation, 2);
        etat(premiere, EtatBalise.COLLECTE);
        etat(seconde, EtatBalise.TRANSMISSION);
        check(satellite.getBaliseConnectee() == seconde, "Waiting balise did not receive released satellite");

        // A later entity releases before an earlier waiting entity is allocated.
        Balise attend = new Balise("ATTEND", new Position(50, 0), new DeplacementStationnaire(), 2, 2, 1);
        Balise transmet = surface("TRANSMET", 1);
        Simulation ordreInverse = simulation(List.of(attend, transmet),
                List.of(new Satellite("S", new Position(50, 0), 0, 5)));
        avancer(ordreInverse, 4);
        etat(attend, EtatBalise.TRANSMISSION);
        etat(transmet, EtatBalise.COLLECTE);
    }

    private static void perteEtReconnexion() {
        Balise balise = surface("B", 4);
        Satellite passage = new Satellite("PASSAGE", new Position(10, 0), 10, 25);
        Satellite secours = new Satellite("SECOURS", new Position(50, 0), 0, 0);
        Simulation simulation = simulation(List.of(balise), List.of(passage, secours));
        avancer(simulation, 3);
        check(balise.getSatellite() == passage, "Moving satellite not selected at intersection");
        avancer(simulation, 3);
        check(balise.getPasTransmission() == 3, "Transmission made no progress before loss");
        simulation.avancer();
        etat(balise, EtatBalise.ATTENTE);
        // Range is checked before completion, even on the final scheduled step.
        check(passage.estDisponible() && balise.getSatellite() == null, "Lost link not released");
        simulation.avancer();
        check(balise.getSatellite() == secours, "Balise did not reconnect to available satellite");
        check(balise.getPasTransmission() == 0, "Lost transmission progress was retained");
        avancer(simulation, 4);
        etat(balise, EtatBalise.COLLECTE);
        check(secours.estDisponible(), "Backup satellite not released");
    }

    private static void satellitesEtPortee() {
        Domaine domaine = new Domaine(200, 50);
        Satellite lent = new Satellite("L", new Position(195, 0), 2, 5);
        Satellite rapide = new Satellite("R", new Position(195, 0), 10, 5);
        Satellite fixe = new Satellite("F", new Position(195, 0), 0, 5);
        Simulation simulation = new Simulation(domaine, List.of(), List.of(lent, rapide, fixe));
        simulation.avancer();
        position(lent.getPosition(), 197, 0);
        position(rapide.getPosition(), 5, 0);
        position(fixe.getPosition(), 195, 0);
        check(fixe.estAPortee(new Position(0, 0), domaine), "Inclusive range across seam failed");
        check(!fixe.estAPortee(new Position(1, 0), domaine), "Outside range accepted");
        check(!fixe.estAPortee(new Position(195, 1), domaine), "Underwater communication accepted");
    }

    private static void validation() {
        invalide(() -> new Position(Double.NaN, 0));
        invalide(() -> new Position(0, -1));
        invalide(() -> new Domaine(0, 10));
        invalide(() -> new Domaine(10, Double.POSITIVE_INFINITY));
        invalide(() -> new Satellite("", new Position(0, 0), 0, 10));
        invalide(() -> new Satellite("S", new Position(0, 1), 0, 10));
        invalide(() -> new Satellite("S", new Position(0, 0), Double.NaN, 10));
        invalide(() -> new Satellite("S", new Position(0, 0), 0, -1));
        invalide(() -> new Balise("B", new Position(0, 0), new DeplacementStationnaire(), 0, 1, 1));
        invalide(() -> new Balise("B", new Position(0, 0), new DeplacementStationnaire(), 1, 0, 1));
        invalide(() -> new Balise("B", new Position(0, 0), new DeplacementStationnaire(), 1, 1, 0));
        invalide(() -> new DeplacementHorizontal(Double.NaN));
        invalide(() -> new DeplacementVertical(Double.POSITIVE_INFINITY));
        invalide(() -> new DeplacementSinusoidal(1, -1, 4));
        invalide(() -> new DeplacementSinusoidal(1, 1, 0));
        invalide(() -> new DeplacementStationnaire().calculerPosition(new Position(0, 0), -1, new Domaine(10, 10)));
        invalide(() -> simulation(List.of(surface("B", 1), surface("B", 1)), List.of()));
        invalide(() -> simulation(List.of(), List.of(new Satellite("S", new Position(200, 0), 0, 1))));
        invalide(() -> simulation(List.of(new Balise("B", new Position(0, 51),
                new DeplacementStationnaire(), 1, 1, 1)), List.of()));
        List<Balise> initiales = new ArrayList<>(List.of(surface("B", 1)));
        Simulation simulation = simulation(initiales, List.of());
        initiales.clear();
        check(simulation.getBalises().size() == 1, "Simulation did not copy entity list");
        try {
            simulation.getBalises().clear();
            throw new AssertionError("Entity list should be read-only");
        } catch (UnsupportedOperationException expected) { }
    }

    private static void invariantsSurPlusieursCycles() {
        Domaine domaine = new Domaine(200, 50);
        List<Balise> balises = List.of(
                new Balise("H", new Position(10, 10), new DeplacementHorizontal(3), 3, 2, 5),
                new Balise("V", new Position(30, 10), new DeplacementVertical(2), 4, 3, 5),
                new Balise("F", new Position(50, 15), new DeplacementStationnaire(), 5, 2, 5),
                new Balise("S", new Position(70, 20), new DeplacementSinusoidal(2, 8, 6), 6, 2, 5));
        Simulation simulation = new Simulation(domaine, balises,
                List.of(new Satellite("S1", new Position(0, 0), 3, 100),
                        new Satellite("S2", new Position(100, 0), 7, 100)));
        Map<String, EnumSet<EtatBalise>> etatsVus = new HashMap<>();
        Map<String, Integer> succes = new HashMap<>();
        for (int pas = 0; pas < 500; pas++) {
            Set<Balise> avantTransmission = new HashSet<>();
            for (Balise balise : balises) {
                if (balise.getEtat() == EtatBalise.TRANSMISSION) avantTransmission.add(balise);
            }
            simulation.avancer();
            Set<Satellite> reserves = new HashSet<>();
            for (Balise balise : balises) {
                domaine.verifierPosition(balise.getPosition());
                etatsVus.computeIfAbsent(balise.getId(), id -> EnumSet.noneOf(EtatBalise.class)).add(balise.getEtat());
                if (avantTransmission.contains(balise) && balise.getEtat() == EtatBalise.COLLECTE) {
                    succes.merge(balise.getId(), 1, Integer::sum);
                }
                if (balise.getEtat() == EtatBalise.TRANSMISSION) {
                    Satellite satellite = balise.getSatellite();
                    check(satellite != null && reserves.add(satellite), "Duplicate or missing reservation");
                    check(satellite.getBaliseConnectee() == balise && !satellite.estDisponible(), "Asymmetric link");
                    check(satellite.estAPortee(balise.getPosition(), domaine), "Connected outside range");
                } else {
                    check(balise.getSatellite() == null, "Stale link outside transmission");
                }
                if (balise.getEtat() == EtatBalise.ATTENTE || balise.getEtat() == EtatBalise.TRANSMISSION) {
                    check(balise.getPosition().getProfondeur() == 0, "Surface state underwater");
                }
            }
            for (Satellite satellite : simulation.getSatellites()) {
                domaine.verifierPosition(satellite.getPosition());
                check(satellite.estDisponible() == !reserves.contains(satellite), "Stale satellite owner");
            }
        }
        for (Balise balise : balises) {
            check(etatsVus.get(balise.getId()).equals(EnumSet.allOf(EtatBalise.class)), "Missing lifecycle state");
            check(succes.getOrDefault(balise.getId(), 0) >= 2, "Balise did not complete repeated cycles");
        }
    }

    private static Simulation simulation(List<Balise> balises, List<Satellite> satellites) {
        return new Simulation(new Domaine(200, 50), balises, satellites);
    }

    private static Balise surface(String id, int transmission) {
        return new Balise(id, new Position(50, 0), new DeplacementStationnaire(), 1, transmission, 5);
    }

    private static void avancer(Simulation simulation, int pas) {
        for (int i = 0; i < pas; i++) simulation.avancer();
    }

    private static void etat(Balise balise, EtatBalise attendu) {
        check(balise.getEtat() == attendu, balise.getId() + ": expected " + attendu + ", got " + balise.getEtat());
    }

    private static void position(Position position, double x, double profondeur) {
        check(Math.abs(position.getX() - x) < 1e-8 && Math.abs(position.getProfondeur() - profondeur) < 1e-8,
                "Unexpected position " + position + "; expected (" + x + ", " + profondeur + ")");
    }

    private static void invalide(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected invalid argument rejection");
        } catch (IllegalArgumentException expected) { }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
