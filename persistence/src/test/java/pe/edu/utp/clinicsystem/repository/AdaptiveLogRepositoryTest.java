package pe.edu.utp.clinicsystem.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Cita;
import pe.edu.utp.clinicsystem.model.Medico;
import pe.edu.utp.clinicsystem.model.Paciente;
import pe.edu.utp.clinicsystem.model.RegistroAdaptativo;

/** Pruebas CRUD contra una base SQLite temporal (no toca data/clinicsystem.db). */
class AdaptiveLogRepositoryTest {

    private static Path archivo;

    @BeforeAll
    static void prepararBaseTemporal() throws Exception {
        archivo = Files.createTempFile("clinic-test", ".db");
        System.setProperty("clinic.db.url", "jdbc:sqlite:" + archivo.toAbsolutePath());
        ConexionDB.inicializarBD();
    }

    @AfterAll
    static void limpiar() throws Exception {
        System.clearProperty("clinic.db.url");
        Files.deleteIfExists(archivo);
    }

    private static RegistroAdaptativo registro(String id) {
        return new RegistroAdaptativo(0, "2030-06-01T10:00:00", id, "pkg." + id, "Java",
                "CARGA_ALTA", "carga 200 > 50", 200, 0.0, false, 1.5, true, false, "ok");
    }

    @Test
    void crudDelRegistroAdaptativo() throws Exception {
        AdaptiveLogRepository repo = new AdaptiveLogRepository();

        int id = repo.guardar(registro("fast"));
        assertTrue(id > 0);

        RegistroAdaptativo leido = repo.buscarPorId(id);
        assertNotNull(leido);
        assertEquals("fast", leido.getStrategyId());
        assertEquals(200, leido.getCarga());
        assertFalse(leido.isFallback());

        assertTrue(repo.actualizarMensaje(id, "revisado"));
        assertEquals("revisado", repo.buscarPorId(id).getMensaje());

        assertTrue(repo.listarUltimos(10).stream().anyMatch(r -> r.getId() == id));

        assertTrue(repo.eliminar(id));
        assertNull(repo.buscarPorId(id));
    }

    @Test
    void listarUltimosRespetaLimiteYOrden() throws Exception {
        AdaptiveLogRepository repo = new AdaptiveLogRepository();
        int a = repo.guardar(registro("a"));
        int b = repo.guardar(registro("b"));

        List<RegistroAdaptativo> ultimos = repo.listarUltimos(2);

        assertEquals(2, ultimos.size());
        assertEquals(b, ultimos.get(0).getId());
        assertEquals(a, ultimos.get(1).getId());
    }

    @Test
    void esquemaCreaLasTablasDelNegocioYPermiteCrudDeCitas() throws Exception {
        Paciente p = new Paciente(0, "12345678", "Ana", "Pérez", "1990-01-01", "999", "a@b.c", "Lima");
        assertTrue(new PacienteRepository().guardar(p));
        Paciente guardado = new PacienteRepository().buscarPorDni("12345678");
        assertNotNull(guardado);

        MedicoRepository medicos = new MedicoRepository();
        assertTrue(medicos.guardar(new Medico(0, "87654321", "Luis", "Gómez", "Cardiología", "988", "l@g.c")));
        int medicoId = medicos.listarTodos().get(0).getId();
        Cita cita = new Cita(0, guardado.getId(), medicoId, "2030-06-01", "09:00", "Control", "Pendiente");
        new CitaRepository().guardar(cita);
        assertEquals(1, new CitaRepository().listarTodos().size());
    }
}
