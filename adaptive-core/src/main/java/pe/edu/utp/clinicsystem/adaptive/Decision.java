package pe.edu.utp.clinicsystem.adaptive;

/**
 * Resultado del selector: qué clase cargar, qué regla lo decidió y por qué.
 *
 * @param className nombre completo de la clase del plugin
 * @param ruleName  nombre de la regla que decidió
 * @param reason    explicación legible con los valores medidos
 */
public record Decision(String className, String ruleName, String reason) {
}
