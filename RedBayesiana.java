import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Clase que representa una Red Bayesiana completa.
 *
 * Se encarga de:
 *  - Guardar todos los nodos.
 *  - Cargar la estructura (arcos) desde archivo.
 *  - Cargar las tablas de probabilidad desde archivo.
 *  - Calcular un orden topológico sencillo.
 *  - Imprimir estructura y tablas.
 */
public class RedBayesiana {

    // Mapa: nombreNodo -> objeto NodoBayesiano
    private Map<String, NodoBayesiano> nodos = new LinkedHashMap<>();

    // Lista con los nodos en orden topológico
    private List<NodoBayesiano> ordenTopologico = new ArrayList<>();

    /**
     * Devuelve el nodo con ese nombre, creándolo si no existe.
     */
    public NodoBayesiano obtenerONuevoNodo(String nombre) {
        NodoBayesiano nodo = nodos.get(nombre);
        if (nodo == null) {
            nodo = new NodoBayesiano(nombre);
            nodos.put(nombre, nodo);
        }
        return nodo;
    }

    /**
     * Devuelve un nodo existente; si no existe, lanza error.
     */
    public NodoBayesiano obtenerNodo(String nombre) {
        NodoBayesiano nodo = nodos.get(nombre);
        if (nodo == null) {
            throw new IllegalArgumentException("Nodo no encontrado: " + nombre);
        }
        return nodo;
    }

    /**
     * Devuelve la lista de nodos en orden topológico.
     */
    public List<NodoBayesiano> getOrdenTopologico() {
        return ordenTopologico;
    }

    /**
     * Agrega un arco (padre -> hijo) a la red.
     */
    public void agregarArco(String nombrePadre, String nombreHijo) {
        NodoBayesiano padre = obtenerONuevoNodo(nombrePadre);
        NodoBayesiano hijo = obtenerONuevoNodo(nombreHijo);

        hijo.agregarPadre(padre);
        padre.agregarHijo(hijo);
    }

    /**
     * Carga la estructura de la red desde un archivo de texto.
     *
     * Formato (ejemplo):
     *   # Padre Hijo
     *   Lluvia Mantenimiento
     *   Lluvia Tren
     *   Mantenimiento Tren
     *   Tren Reunion
     */
    public void cargarEstructura(String rutaArchivo) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();

                // Ignoramos líneas vacías o comentarios.
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }

                String[] partes = linea.split("\\s+");
                if (partes.length != 2) {
                    throw new IllegalArgumentException(
                        "Línea inválida en archivo de estructura: " + linea
                    );
                }

                String padre = partes[0];
                String hijo = partes[1];

                agregarArco(padre, hijo);
            }
        }

        // Calculamos el orden topológico al final.
        calcularOrdenTopologico();
    }

    /**
     * Calcula un orden topológico sencillo:
     *  - Siempre agregamos nodos cuyos padres ya estén agregados.
     */
    private void calcularOrdenTopologico() {
        ordenTopologico.clear();
        int total = nodos.size();

        while (ordenTopologico.size() < total) {
            boolean seAgregoAlguno = false;

            for (NodoBayesiano nodo : nodos.values()) {
                if (ordenTopologico.contains(nodo)) {
                    continue;
                }

                boolean todosPadresEnOrden = true;
                for (NodoBayesiano padre : nodo.getPadres()) {
                    if (!ordenTopologico.contains(padre)) {
                        todosPadresEnOrden = false;
                        break;
                    }
                }

                if (todosPadresEnOrden) {
                    ordenTopologico.add(nodo);
                    seAgregoAlguno = true;
                }
            }

            if (!seAgregoAlguno) {
                throw new IllegalStateException(
                    "No se pudo obtener un orden topológico. ¿La red tiene ciclos?"
                );
            }
        }
    }

    /**
     * Carga las tablas de probabilidades desde un archivo de texto.
     *
     * Formato básico:
     *
     *  NODO Lluvia
     *  VALORES ninguna ligera fuerte
     *  PROB
     *  ninguna 0.7
     *  ligera  0.2
     *  fuerte  0.1
     *
     *  NODO Mantenimiento
     *  VALORES no si
     *  PARENTS Lluvia
     *  PROB
     *  ninguna no 0.9
     *  ninguna si 0.1
     *  ...
     */
    public void cargarProbabilidades(String rutaArchivo) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            NodoBayesiano nodoActual = null;
            boolean leyendoProbabilidades = false;

            while ((linea = br.readLine()) != null) {
                linea = linea.trim();

                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }

                String[] partes = linea.split("\\s+");
                String palabra = partes[0];

                if (palabra.equalsIgnoreCase("NODO")) {
                    if (partes.length < 2) {
                        throw new IllegalArgumentException("Línea NODO inválida: " + linea);
                    }
                    String nombreNodo = partes[1];
                    nodoActual = obtenerNodo(nombreNodo);
                    leyendoProbabilidades = false;

                } else if (palabra.equalsIgnoreCase("VALORES")) {
                    if (nodoActual == null) {
                        throw new IllegalStateException("Se encontró VALORES antes de NODO");
                    }
                    List<String> valores = new ArrayList<>();
                    for (int i = 1; i < partes.length; i++) {
                        valores.add(partes[i]);
                    }
                    nodoActual.establecerValoresPosibles(valores);

                } else if (palabra.equalsIgnoreCase("PARENTS")) {
                    // Solo informativo. Los padres ya se definieron en la estructura.
                    continue;

                } else if (palabra.equalsIgnoreCase("PROB")) {
                    if (nodoActual == null) {
                        throw new IllegalStateException("Se encontró PROB antes de NODO");
                    }
                    leyendoProbabilidades = true;

                } else {
                    // Líneas con datos de probabilidad.
                    if (!leyendoProbabilidades || nodoActual == null) {
                        throw new IllegalStateException(
                            "Línea inesperada en archivo de probabilidades: " + linea
                        );
                    }

                    int numeroPadres = nodoActual.getPadres().size();

                    if (numeroPadres == 0) {
                        // Nodo sin padres: valor prob
                        if (partes.length != 2) {
                            throw new IllegalArgumentException(
                                "Línea de probabilidad inválida (sin padres): " + linea
                            );
                        }
                        String valorNodo = partes[0];
                        double prob = Double.parseDouble(partes[1]);
                        nodoActual.agregarProbabilidad("SIN_PADRES", valorNodo, prob);

                    } else {
                        // Nodo con padres: valPadre1 ... valPadreK valorNodo prob
                        if (partes.length != numeroPadres + 2) {
                            throw new IllegalArgumentException(
                                "Línea de probabilidad inválida (con padres): " + linea
                            );
                        }

                        // Construimos la clave de padres según el orden de la lista de padres.
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < numeroPadres; i++) {
                            NodoBayesiano padre = nodoActual.getPadres().get(i);
                            String valorPadre = partes[i];
                            sb.append(padre.getNombre()).append("=").append(valorPadre);
                            if (i < numeroPadres - 1) {
                                sb.append("|");
                            }
                        }
                        String clavePadres = sb.toString();

                        String valorNodo = partes[numeroPadres];
                        double prob = Double.parseDouble(partes[numeroPadres + 1]);

                        nodoActual.agregarProbabilidad(clavePadres, valorNodo, prob);
                    }
                }
            }
        }
    }

    /**
     * Imprime la estructura de la red: para cada nodo, sus padres e hijos.
     */
    public void imprimirEstructura() {
        System.out.println("=== Estructura de la Red Bayesiana ===");
        for (NodoBayesiano nodo : ordenTopologico) {
            System.out.print("Nodo: " + nodo.getNombre() + " | Padres: ");
            if (nodo.getPadres().isEmpty()) {
                System.out.print("ninguno");
            } else {
                for (int i = 0; i < nodo.getPadres().size(); i++) {
                    System.out.print(nodo.getPadres().get(i).getNombre());
                    if (i < nodo.getPadres().size() - 1) {
                        System.out.print(", ");
                    }
                }
            }

            System.out.print(" | Hijos: ");
            if (nodo.getHijos().isEmpty()) {
                System.out.print("ninguno");
            } else {
                for (int i = 0; i < nodo.getHijos().size(); i++) {
                    System.out.print(nodo.getHijos().get(i).getNombre());
                    if (i < nodo.getHijos().size() - 1) {
                        System.out.print(", ");
                    }
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    /**
     * Imprime las tablas de probabilidad de todos los nodos.
     */
    public void imprimirTablasProbabilidad() {
        for (NodoBayesiano nodo : ordenTopologico) {
            nodo.imprimirTablaProbabilidades();
        }
    }
}
