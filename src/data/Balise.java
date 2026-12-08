package data;

import java.util.List;
import java.util.Objects;

import data.Deplacement.Deplacement;

/** Enum-based state machine; exploration is delegated to an interchangeable Strategy. */
public final class Balise {
    public record BilanTransmission(String satelliteId, int nombreMesures, long numeroPas) { }

    private final String id;
    private Position position;
    private EtatBalise etat = EtatBalise.COLLECTE;
    private Deplacement deplacement;
    private Position origineExploration;
    private long pasExploration;
    private final int dureeCollecte;
    private final int dureeTransmission;
    private final double vitesseRemontee;
    private final List<Instrument> instruments;
    private final MemoireBalise memoire;
    private int pasCollecte;
    private int pasTransmission;
    private Satellite satellite;
    private BilanTransmission derniereTransmission;

    public Balise(String id, Position position, Deplacement deplacement,
                  int dureeCollecte, int dureeTransmission, double vitesseRemontee) {
        this(id, position, deplacement, dureeCollecte, dureeTransmission, vitesseRemontee,
                List.of(), 1);
    }

    public Balise(String id, Position position, Deplacement deplacement,
                  int dureeCollecte, int dureeTransmission, double vitesseRemontee,
                  List<Instrument> instruments, int capaciteMemoire) {
        if (id == null || id.isBlank() || dureeCollecte <= 0 || dureeTransmission <= 0
                || !Double.isFinite(vitesseRemontee) || vitesseRemontee <= 0) {
            throw new IllegalArgumentException("Parametres de la balise invalides");
        }
        this.id = id;
        this.position = Objects.requireNonNull(position, "position");
        this.deplacement = Objects.requireNonNull(deplacement, "deplacement");
        this.origineExploration = position;
        this.dureeCollecte = dureeCollecte;
        this.dureeTransmission = dureeTransmission;
        this.vitesseRemontee = vitesseRemontee;
        this.instruments = List.copyOf(instruments);
        this.memoire = new MemoireBalise(capaciteMemoire);
    }

    public String getId() { return id; }
    public Position getPosition() { return position; }
    public EtatBalise getEtat() { return etat; }
    public Deplacement getDeplacement() { return deplacement; }
    public int getPasCollecte() { return pasCollecte; }
    public int getPasTransmission() { return pasTransmission; }
    public int getDureeTransmission() { return dureeTransmission; }
    public BilanTransmission getDerniereTransmission() { return derniereTransmission; }
    public List<Instrument> getInstruments() { return instruments; }
    public MemoireBalise getMemoire() { return memoire; }
    /** Null outside TRANSMISSION. */
    public Satellite getSatellite() { return satellite; }

    /** Restart the strategy's local phase, without restarting the collection timer. */
    public void changerDeplacement(Deplacement nouveauDeplacement) {
        deplacement = Objects.requireNonNull(nouveauDeplacement, "deplacement");
        origineExploration = position;
        pasExploration = 0;
    }

    void avancer(Domaine domaine, long numeroPas) {
        switch (etat) {
            case COLLECTE:
                collecter(domaine, numeroPas);
                break;
            case REMONTEE:
                // Ascent is independent from the chosen exploration movement.
                position = domaine.normaliser(position.getX(), position.getProfondeur() - vitesseRemontee);
                if (position.getProfondeur() == 0) etat = EtatBalise.ATTENTE;
                break;
            case ATTENTE:
                // Reservation is a separate phase, after every satellite has been released if needed.
                break;
            case TRANSMISSION:
                if (!satellite.estAPortee(position, domaine)) {
                    terminerConnexion();
                    etat = EtatBalise.ATTENTE;
                } else {
                    pasTransmission++;
                    if (pasTransmission >= dureeTransmission) {
                        transmettreMesures(numeroPas);
                        terminerConnexion();
                        etat = EtatBalise.COLLECTE;
                        pasCollecte = 0;
                        pasExploration = 0;
                        origineExploration = position;
                    }
                }
                break;
        }
    }

    /** Le lot est conservé par le satellite avant de libérer la mémoire de la balise. */
    private void transmettreMesures(long numeroPas) {
        int nombreMesures = memoire.getNombreMesures();
        if (nombreMesures == 0) return;
        satellite.recevoir(this, memoire.getMesures());
        memoire.vider();
        derniereTransmission = new BilanTransmission(satellite.getId(), nombreMesures, numeroPas);
    }

    /** Déplace la balise puis remplit les places restantes dans l'ordre des instruments. */
    private void collecter(Domaine domaine, long numeroPas) {
        if (memoire.estPleine()) {
            etat = EtatBalise.REMONTEE;
            return;
        }

        Position suivante = deplacement.calculerPosition(origineExploration, pasExploration + 1, domaine);
        domaine.verifierPosition(suivante);
        position = suivante;
        pasExploration++;
        pasCollecte++;
        for (Instrument instrument : instruments) {
            if (memoire.estPleine()) break;
            memoire.ajouter(instrument.mesurer(position, numeroPas));
        }
        if (memoire.estPleine() || pasCollecte >= dureeCollecte) etat = EtatBalise.REMONTEE;
    }

    void chercherSatellite(List<Satellite> satellites, Domaine domaine) {
        if (etat != EtatBalise.ATTENTE) return;
        for (Satellite candidat : satellites) {
            if (candidat.estAPortee(position, domaine) && candidat.reserver(this)) {
                satellite = candidat;
                pasTransmission = 0;
                etat = EtatBalise.TRANSMISSION;
                return;
            }
        }
    }

    private void terminerConnexion() {
        satellite.liberer(this);
        satellite = null;
        pasTransmission = 0;
    }
}
