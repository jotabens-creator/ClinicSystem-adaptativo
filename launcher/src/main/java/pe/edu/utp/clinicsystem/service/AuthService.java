package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Usuario;
import pe.edu.utp.clinicsystem.repository.UsuarioRepository;
import pe.edu.utp.clinicsystem.util.PasswordUtil;

public class AuthService {

    private final UsuarioRepository usuarioRepository;

    public AuthService() {
        this.usuarioRepository = new UsuarioRepository();
    }

    public Usuario autenticar(String username, String password) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        Usuario usuario = usuarioRepository.buscarPorUsername(
            username.trim()
        );

        if (usuario == null || usuario.getActivo() != 1) {
            return null;
        }

        boolean passwordCorrecta = PasswordUtil.verificarPassword(
            password,
            usuario.getPassword()
        );

        return passwordCorrecta ? usuario : null;
    }
}
