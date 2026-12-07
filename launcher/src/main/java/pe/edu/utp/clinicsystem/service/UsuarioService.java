package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Usuario;
import pe.edu.utp.clinicsystem.repository.UsuarioRepository;
import pe.edu.utp.clinicsystem.util.PasswordUtil;

import java.util.List;

public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService() {
        this.usuarioRepository = new UsuarioRepository();
    }

    // REGISTRAR USUARIO
    public void registrar(Usuario usuario) {
        validar(usuario, true);

        String username = usuario.getUsername().trim();

        if (usuarioRepository.buscarPorUsername(username) != null) {
            throw new IllegalArgumentException(
                "El nombre de usuario ya existe."
            );
        }

        usuario.setUsername(username);

        // Proteger contraseña antes de guardarla
        usuario.setPassword(
            PasswordUtil.generarHash(usuario.getPassword())
        );

        usuarioRepository.guardar(usuario);
    }

    // LISTAR USUARIOS
    public List<Usuario> listar() {
        return usuarioRepository.listarTodos();
    }

    // BUSCAR POR ID
    public Usuario buscarPorId(int id) {
        return usuarioRepository.buscarPorId(id);
    }

    // ACTUALIZAR USUARIO
    public void actualizar(Usuario usuario) {
        validar(usuario, false);

        Usuario existente = usuarioRepository.buscarPorId(
            usuario.getId()
        );

        if (existente == null) {
            throw new IllegalArgumentException(
                "El usuario no existe."
            );
        }

        String username = usuario.getUsername().trim();

        Usuario otro = usuarioRepository.buscarPorUsername(username);

        if (otro != null && otro.getId() != usuario.getId()) {
            throw new IllegalArgumentException(
                "Ese nombre de usuario ya está registrado."
            );
        }

        usuario.setUsername(username);

        // Si no se escribe una contraseña nueva,
        // se conserva la contraseña protegida anterior.
        if (usuario.getPassword() == null
                || usuario.getPassword().isBlank()) {

            usuario.setPassword(existente.getPassword());

        } else {
            usuario.setPassword(
                PasswordUtil.generarHash(usuario.getPassword())
            );
        }

        usuarioRepository.actualizar(usuario);
    }

    // ELIMINAR USUARIO
    public void eliminar(int id) {
        if (usuarioRepository.buscarPorId(id) == null) {
            throw new IllegalArgumentException(
                "El usuario no existe."
            );
        }

        usuarioRepository.eliminar(id);
    }

    // VALIDAR DATOS
    private void validar(Usuario usuario, boolean exigirPassword) {
        if (usuario == null) {
            throw new IllegalArgumentException(
                "El usuario no puede estar vacío."
            );
        }

        if (usuario.getUsername() == null
                || usuario.getUsername().isBlank()) {
            throw new IllegalArgumentException(
                "Ingrese un nombre de usuario."
            );
        }

        if (exigirPassword
                && (usuario.getPassword() == null
                || usuario.getPassword().isBlank())) {
            throw new IllegalArgumentException(
                "Ingrese una contraseña."
            );
        }

        if (usuario.getNombres() == null
                || usuario.getNombres().isBlank()) {
            throw new IllegalArgumentException(
                "Ingrese los nombres."
            );
        }

        if (usuario.getApellidos() == null
                || usuario.getApellidos().isBlank()) {
            throw new IllegalArgumentException(
                "Ingrese los apellidos."
            );
        }

        if (usuario.getRol() == null
                || !List.of(
                    "Administrador",
                    "Medico",
                    "Recepcionista"
                ).contains(usuario.getRol())) {
            throw new IllegalArgumentException(
                "Seleccione un rol válido."
            );
        }

        if (usuario.getActivo() != 0
                && usuario.getActivo() != 1) {
            throw new IllegalArgumentException(
                "El estado del usuario no es válido."
            );
        }
    }
}
