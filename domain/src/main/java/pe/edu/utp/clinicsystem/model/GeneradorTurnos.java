package pe.edu.utp.clinicsystem.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Genera colas sintéticas reproducibles (semilla fija) para los tres
 * escenarios de demostración y para las pruebas.
 */
public final class GeneradorTurnos {

    private static final String[] MOTIVOS = {
        "Control general", "Dolor de cabeza", "Fiebre alta", "Dolor de pecho",
        "Chequeo anual", "Dificultad para respirar", "Revisión de resultados",
        "Dolor de espalda", "Vacunación", "Sangrado leve"
    };

    private GeneradorTurnos() {
    }

    /**
     * @param cantidad       cantidad de turnos
     * @param porcentajeMalo porcentaje (0-100) de turnos con datos inválidos
     * @param semilla        semilla del generador aleatorio
     * @return lista mutable de turnos
     */
    public static List<TurnoPaciente> generar(int cantidad, int porcentajeMalo, long semilla) {
        Random azar = new Random(semilla);
        List<TurnoPaciente> lista = new ArrayList<>(cantidad);
        for (int i = 1; i <= cantidad; i++) {
            boolean malo = azar.nextInt(100) < porcentajeMalo;
            int dia = 1 + azar.nextInt(28);
            int hora = 8 + azar.nextInt(10);
            int minuto = azar.nextInt(4) * 15;
            String fecha = String.format("2030-06-%02d", dia);
            String horaTxt = String.format("%02d:%02d", hora, minuto);
            int edad = azar.nextInt(90);
            String motivo = MOTIVOS[azar.nextInt(MOTIVOS.length)];
            String estado = azar.nextBoolean() ? "Pendiente" : "Confirmada";
            if (malo) {
                lista.add(new TurnoPaciente(i, "", edad, "31/02/2030", "25:99", motivo, estado));
            } else {
                lista.add(new TurnoPaciente(i, "Paciente " + i, edad, fecha, horaTxt, motivo, estado));
            }
        }
        return lista;
    }
}
