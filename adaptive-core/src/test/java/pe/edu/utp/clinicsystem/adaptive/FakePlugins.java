package pe.edu.utp.clinicsystem.adaptive;

import java.util.List;

import pe.edu.utp.clinicsystem.plugin.AbstractStrategy;
import pe.edu.utp.clinicsystem.plugin.Context;
import pe.edu.utp.clinicsystem.plugin.Result;
import pe.edu.utp.clinicsystem.plugin.Strategy;
import pe.edu.utp.clinicsystem.plugin.StrategyPlugin;

/** Plugins de prueba: el núcleo se prueba sin depender de plugins reales. */
public final class FakePlugins {

    private FakePlugins() {
    }

    @StrategyPlugin(id = "eco", description = "Antepone eco:")
    public static class Eco extends AbstractStrategy<String, String> {
        public Eco() {
            super("eco");
        }

        @Override
        public boolean supports(Context c) {
            return true;
        }

        @Override
        protected String doExecute(String input, List<String> avisos) {
            return "eco:" + input;
        }
    }

    @StrategyPlugin(id = "rompe")
    public static class Rompe extends AbstractStrategy<String, String> {
        public Rompe() {
            super("rompe");
        }

        @Override
        public boolean supports(Context c) {
            return true;
        }

        @Override
        protected String doExecute(String input, List<String> avisos) {
            throw new IllegalStateException("fallo simulado");
        }
    }

    @StrategyPlugin(id = "rechaza")
    public static class NoSoporta extends AbstractStrategy<String, String> {
        public NoSoporta() {
            super("rechaza");
        }

        @Override
        public boolean supports(Context c) {
            return false;
        }

        @Override
        protected String doExecute(String input, List<String> avisos) {
            return "nunca";
        }
    }

    public abstract static class Abstracto implements Strategy<String, String> {
    }

    @StrategyPlugin(id = "privado")
    public static class SinCtorPublico implements Strategy<String, String> {
        SinCtorPublico() {
        }

        @Override
        public String id() {
            return "privado";
        }

        @Override
        public boolean supports(Context c) {
            return true;
        }

        @Override
        public Result<String> execute(String input) {
            return Result.ok(input, "privado", 0, "", List.of());
        }
    }

    public static class SinAnotacion extends Eco {
    }

    @StrategyPlugin(id = "otro")
    public static class IdDistinto extends Eco {
    }
}
