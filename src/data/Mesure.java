package data;

/** Lecture immuable avec les informations nécessaires pour l'interpréter. */
public record Mesure(String type, double valeur, String unite, long numeroPas,
                     Position position, String instrumentId) { }
