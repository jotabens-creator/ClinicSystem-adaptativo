package pe.edu.utp.clinicsystem;

/**
 * Punto de entrada para {@code ./mvnw -pl launcher exec:java}.
 * Es una clase aparte porque JavaFX no permite lanzar una subclase de
 * {@code Application} directamente desde el classpath.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        ClinicSystem.main(args);
    }
}
