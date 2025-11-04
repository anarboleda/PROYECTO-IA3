import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Clase que representa un nodo (variable) de una Red Bayesiana.
 * Guarda:
 *  - Nombre del nodo.
 *  - Valores posibles (dominio).
 *  - Padres e hijos.
 *  - Tabla de probabilidades condicionadas (CPT).
 */
public class NodoBayesiano {

    // Nombre de la variable (por ejemplo: "Lluvia")
    private String nombre;

    // Lista de valores posibles de la variable (ej: ["ninguna", "ligera", "fuerte"])
    private List<String> valoresPosibles = new ArrayList<>();

    // Lista de nodos padres (de los que depende este nodo)
    private List<NodoBayesiano> padres = new ArrayList<>();

    // Lista de nodos hijos (que dependen de este nodo)
    private List<NodoBayesiano> hijos = new ArrayList<>();

    /*
     * Tabla de probabilidades condicionadas (CPT).
     *
     * clave: combinación de valores de los padres (ej: "Lluvia=ligera|Mantenimiento=no")
     * valor: mapa valorNodo -> probabilidad
     *        ej: "puntual" -> 0.7, "retrasado" -> 0.3
     *
     * Si el nodo no tiene padres, usamos la clave especial "SIN_PADRES".
     */
    private Map<String, Map<String, Double>> tablaProbabilidades = new HashMap<>();

    /**
     * Constructor: crea un nodo con su nombre.
     */
    public NodoBayesiano(String nombre) {
        this.nombre = nombre;
    }

    // ===== Getters y setters básicos =====

    public String getNombre() {
        return nombre;
    }

    public List<String> getValoresPosibles() {
        return valoresPosibles;
    }

    /**
     * Define los valores posibles del nodo.
     */
    public void establecerValoresPosibles(List<String> valores) {
        this.valoresPosibles = valores;
    }

    public List<NodoBayesiano> getPadres() {
        return padres;
    }

    public List<NodoBayesiano> getHijos() {
        return hijos;
    }

    // ===== Relaciones padre / hijo =====

    /**
     * Añade un nodo padre a la lista de padres.
     */
    public void agregarPadre(NodoBayesiano padre) {
        if (!padres.contains(padre)) {
            padres.add(padre);
        }
    }

    /**
     * Añade un nodo hijo a la lista de hijos.
     */
    public void agregarHijo(NodoBayesiano hijo) {
        if (!hijos.contains(hijo)) {
            hijos.add(hijo);
        }
    }

    // ===== Manejo de la tabla de probabilidades =====

    /**
     * Agrega una probabilidad a la tabla CPT.
     *
     * @param clavePadres texto que representa la combinación de valores de padres.
     *                    Ejemplos:
     *                      "SIN_PADRES"
     *                      "Lluvia=ligera|Mantenimiento=no"
     * @param valorNodo   valor de este nodo (ej: "puntual").
     * @param probabilidad P(nodo = valorNodo | combinación de padres).
     */
    public void agregarProbabilidad(String clavePadres, String valorNodo, double probabilidad) {
        // Si no existe aún una entrada para esta combinación de padres, la creamos.
        if (!tablaProbabilidades.containsKey(clavePadres)) {
            tablaProbabilidades.put(clavePadres, new HashMap<String, Double>());
        }

        // Obtenemos el mapa de valores para este nodo y guardamos la probabilidad.
        Map<String, Double> mapaValores = tablaProbabilidades.get(clavePadres);
        mapaValores.put(valorNodo, probabilidad);
    }

    /**
     * Devuelve P(este_nodo = valorNodo | padres = valores_en_evidencia).
     *
     * @param valorNodo valor del nodo a evaluar (ej: "puntual").
     * @param evidencia mapa nombreVariable -> valor (debe contener los valores de TODOS los padres).
     */
    public double obtenerProbabilidad(String valorNodo, Map<String, String> evidencia) {

        String clavePadres;

        // Si el nodo no tiene padres, usamos la clave "SIN_PADRES".
        if (padres.isEmpty()) {
            clavePadres = "SIN_PADRES";
        } else {
            // Construimos la cadena con las asignaciones de los padres en orden.
            // Ej: "Lluvia=ligera|Mantenimiento=no"
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < padres.size(); i++) {
                NodoBayesiano padre = padres.get(i);
                String valorPadre = evidencia.get(padre.getNombre());

                if (valorPadre == null) {
                    throw new IllegalArgumentException(
                        "Falta el valor del padre '" + padre.getNombre() +
                        "' en la evidencia al calcular probabilidad de " + nombre
                    );
                }

                sb.append(padre.getNombre()).append("=").append(valorPadre);
                if (i < padres.size() - 1) {
                    sb.append("|");
                }
            }
            clavePadres = sb.toString();
        }

        // Buscamos la fila en la tabla de probabilidades.
        Map<String, Double> mapaValores = tablaProbabilidades.get(clavePadres);
        if (mapaValores == null) {
            throw new IllegalStateException(
                "No se encontró fila en la tabla de " + nombre +
                " para padres: " + clavePadres
            );
        }

        Double prob = mapaValores.get(valorNodo);
        if (prob == null) {
            throw new IllegalStateException(
                "No hay probabilidad para " + nombre + "=" + valorNodo +
                " con padres: " + clavePadres
            );
        }

        return prob;
    }

    /**
     * Imprime la tabla de probabilidades de este nodo.
     * Esto sirve para verificar que la carga desde archivo fue correcta.
     */
    public void imprimirTablaProbabilidades() {
        System.out.println("=== Tabla de probabilidades de " + nombre + " ===");

        if (padres.isEmpty()) {
            System.out.println("Nodo sin padres. P(" + nombre + "):");
        } else {
            System.out.print("Nodo con padres. P(" + nombre + " | ");
            for (int i = 0; i < padres.size(); i++) {
                System.out.print(padres.get(i).getNombre());
                if (i < padres.size() - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println("):");
        }

        for (String clavePadres : tablaProbabilidades.keySet()) {
            System.out.println("Combinación de padres: " + clavePadres);
            Map<String, Double> mapaValores = tablaProbabilidades.get(clavePadres);
            for (String valor : valoresPosibles) {
                Double prob = mapaValores.get(valor);
                System.out.println("  P(" + nombre + "=" + valor + ") = " + prob);
            }
        }

        System.out.println();
    }
}
