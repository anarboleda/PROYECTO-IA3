import java.util.HashMap;
import java.util.Map;

/**
 * Clase principal:
 *  - Carga la red desde archivos.
 *  - Imprime estructura y tablas.
 *  - Ejecuta algunas consultas de ejemplo.
 */
public class Main {

    public static void main(String[] args) {
        try {
            // 1. Crear la red y cargar la estructura.
            RedBayesiana red = new RedBayesiana();
            red.cargarEstructura("estructura.txt");
            red.imprimirEstructura();

            // 2. Cargar las tablas de probabilidad.
            red.cargarProbabilidades("probabilidades.txt");
            red.imprimirTablasProbabilidad();

            // 3. Crear el motor de inferencia.
            MotorInferencia motor = new MotorInferencia(red);

            // ===== CONSULTA 1 =====
            // P(Reunion | Lluvia=ligera, Mantenimiento=no)
            Map<String, String> evidencia1 = new HashMap<>();
            evidencia1.put("Lluvia", "ligera");
            evidencia1.put("Mantenimiento", "no");

            System.out.println("===== CONSULTA 1: P(Reunion | Lluvia=ligera, Mantenimiento=no) =====");
            Map<String, Double> resultado1 = motor.consultar("Reunion", evidencia1, true);
            System.out.println("Resultado final consulta 1: " + resultado1);
            System.out.println();

            // ===== CONSULTA 2 =====
            // P(Tren | Lluvia=fuerte, Mantenimiento=si)
            Map<String, String> evidencia2 = new HashMap<>();
            evidencia2.put("Lluvia", "fuerte");
            evidencia2.put("Mantenimiento", "si");

            System.out.println("===== CONSULTA 2: P(Tren | Lluvia=fuerte, Mantenimiento=si) =====");
            Map<String, Double> resultado2 = motor.consultar("Tren", evidencia2, true);
            System.out.println("Resultado final consulta 2: " + resultado2);
            System.out.println();

        } catch (Exception e) {
            System.out.println("Ocurrió un error al ejecutar el programa:");
            e.printStackTrace();
        }
    }
}
