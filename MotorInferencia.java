import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Motor de inferencia por enumeración para Redes Bayesianas.
 *
 * Implementa:
 *   P(VariableConsulta | Evidencia)
 * usando el algoritmo de enumeración (sumar sobre variables ocultas).
 */
public class MotorInferencia {

    private RedBayesiana red;

    public MotorInferencia(RedBayesiana red) {
        this.red = red;
    }

    /**
     * Consulta principal:
     *  - Calcula P(nombreVariableConsulta | evidencia).
     *
     * @param nombreVariableConsulta nombre de la variable de consulta.
     * @param evidencia mapa variable -> valor observado.
     * @param mostrarTraza si es true, imprime los pasos.
     *
     * @return mapa valor -> probabilidad normalizada.
     */
    public Map<String, Double> consultar(String nombreVariableConsulta,
                                         Map<String, String> evidencia,
                                         boolean mostrarTraza) {

        NodoBayesiano nodoConsulta = red.obtenerNodo(nombreVariableConsulta);
        List<NodoBayesiano> listaNodos = red.getOrdenTopologico();

        Map<String, Double> distribucion = new HashMap<>();

        if (mostrarTraza) {
            System.out.println("=== INFERENCIA POR ENUMERACIÓN ===");
            System.out.println("Variable de consulta: " + nombreVariableConsulta);
            System.out.println("Evidencia inicial: " + evidencia);
            System.out.println();
        }

        // Para cada posible valor de la variable de consulta:
        for (String valor : nodoConsulta.getValoresPosibles()) {
            Map<String, String> evidenciaExtendida = new HashMap<>(evidencia);
            evidenciaExtendida.put(nombreVariableConsulta, valor);

            if (mostrarTraza) {
                System.out.println(">> Calculando probabilidad relativa de "
                                   + nombreVariableConsulta + "=" + valor);
            }

            double probNoNormalizada = enumerarTodo(listaNodos, evidenciaExtendida,
                                                    0, mostrarTraza, 1);

            distribucion.put(valor, probNoNormalizada);

            if (mostrarTraza) {
                System.out.println("Resultado NO normalizado para "
                                   + nombreVariableConsulta + "=" + valor + ": "
                                   + probNoNormalizada);
                System.out.println();
            }
        }

        // Normalizamos para que sumen 1.
        normalizar(distribucion);

        if (mostrarTraza) {
            System.out.println("Distribución FINAL para " + nombreVariableConsulta + ":");
            for (String valor : distribucion.keySet()) {
                System.out.println("P(" + nombreVariableConsulta + "=" + valor
                                   + " | evidencia) = " + distribucion.get(valor));
            }
            System.out.println();
        }

        return distribucion;
    }

    /**
     * Función recursiva que implementa la enumeración sobre todas las variables.
     */
    private double enumerarTodo(List<NodoBayesiano> listaNodos,
                                Map<String, String> evidencia,
                                int indice,
                                boolean mostrarTraza,
                                int nivelIdentacion) {

        // CASO BASE: ya no hay más nodos.
        if (indice >= listaNodos.size()) {
            if (mostrarTraza) {
                imprimirIdentacion(nivelIdentacion);
                System.out.println("No hay más nodos. Retornar 1.0");
            }
            return 1.0;
        }

        NodoBayesiano nodoActual = listaNodos.get(indice);
        String nombreNodo = nodoActual.getNombre();

        // Si el nodo ya tiene valor (evidencia u obligado por la consulta):
        if (evidencia.containsKey(nombreNodo)) {
            String valorFijado = evidencia.get(nombreNodo);
            double prob = nodoActual.obtenerProbabilidad(valorFijado, evidencia);
            double resto = enumerarTodo(listaNodos, evidencia,
                                        indice + 1, mostrarTraza, nivelIdentacion + 1);

            double resultado = prob * resto;

            if (mostrarTraza) {
                imprimirIdentacion(nivelIdentacion);
                System.out.println("Nodo " + nombreNodo + " fijado en " + valorFijado
                                   + " -> P=" + prob + " * resto=" + resto
                                   + " = " + resultado);
            }

            return resultado;

        } else {
            // Nodo oculto: sumamos sobre todos sus valores posibles.
            if (mostrarTraza) {
                imprimirIdentacion(nivelIdentacion);
                System.out.println("Nodo " + nombreNodo
                                   + " no está en evidencia. Sumamos sobre sus valores.");
            }

            double suma = 0.0;

            for (String valorPosible : nodoActual.getValoresPosibles()) {
                Map<String, String> evidenciaExtendida = new HashMap<>(evidencia);
                evidenciaExtendida.put(nombreNodo, valorPosible);

                double prob = nodoActual.obtenerProbabilidad(valorPosible, evidenciaExtendida);
                double resto = enumerarTodo(listaNodos, evidenciaExtendida,
                                            indice + 1, mostrarTraza, nivelIdentacion + 1);

                double termino = prob * resto;
                suma += termino;

                if (mostrarTraza) {
                    imprimirIdentacion(nivelIdentacion);
                    System.out.println("  Valor " + nombreNodo + "=" + valorPosible
                                       + " -> P=" + prob + " * resto=" + resto
                                       + " = " + termino);
                }
            }

            if (mostrarTraza) {
                imprimirIdentacion(nivelIdentacion);
                System.out.println("Suma total para " + nombreNodo + " = " + suma);
            }

            return suma;
        }
    }

    /**
     * Normaliza una distribución para que la suma sea 1.
     */
    private void normalizar(Map<String, Double> distribucion) {
        double suma = 0.0;
        for (double v : distribucion.values()) {
            suma += v;
        }
        if (suma == 0) {
            return; // Evitamos división por cero.
        }
        for (String clave : distribucion.keySet()) {
            distribucion.put(clave, distribucion.get(clave) / suma);
        }
    }

    /**
     * Imprime espacios para que la traza se vea identada.
     */
    private void imprimirIdentacion(int nivel) {
        for (int i = 0; i < nivel; i++) {
            System.out.print("  ");
        }
    }
}
