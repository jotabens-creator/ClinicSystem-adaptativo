-- ClinicSystem - esquema de base de datos (SQLite).
-- Fuente única: ConexionDB.inicializarBD() ejecuta este archivo desde el classpath.
-- Cada sentencia termina en punto y coma al final de la línea.

CREATE TABLE IF NOT EXISTS especialidades (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL UNIQUE,
    descripcion TEXT,
    fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS medicos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    dni TEXT NOT NULL UNIQUE,
    nombres TEXT NOT NULL,
    apellidos TEXT NOT NULL,
    especialidad TEXT NOT NULL,
    telefono TEXT,
    correo TEXT,
    fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pacientes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    dni TEXT NOT NULL UNIQUE,
    nombres TEXT NOT NULL,
    apellidos TEXT NOT NULL,
    fecha_nacimiento TEXT,
    telefono TEXT,
    correo TEXT,
    direccion TEXT,
    fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS citas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    paciente_id INTEGER NOT NULL,
    medico_id INTEGER NOT NULL,
    fecha TEXT NOT NULL,
    hora TEXT NOT NULL,
    motivo TEXT,
    estado TEXT NOT NULL DEFAULT 'Pendiente',
    fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (paciente_id) REFERENCES pacientes(id),
    FOREIGN KEY (medico_id) REFERENCES medicos(id)
);

CREATE TABLE IF NOT EXISTS consultas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cita_id INTEGER NOT NULL UNIQUE,
    motivo_consulta TEXT NOT NULL,
    sintomas TEXT,
    diagnostico TEXT NOT NULL,
    observaciones TEXT,
    fecha_consulta TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cita_id) REFERENCES citas(id)
);

CREATE TABLE IF NOT EXISTS medicamentos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL UNIQUE,
    presentacion TEXT NOT NULL,
    descripcion TEXT,
    fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tratamientos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    consulta_id INTEGER NOT NULL,
    medicamento_id INTEGER NOT NULL,
    dosis TEXT NOT NULL,
    frecuencia TEXT NOT NULL,
    duracion TEXT NOT NULL,
    indicaciones TEXT,
    fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (consulta_id) REFERENCES consultas(id),
    FOREIGN KEY (medicamento_id) REFERENCES medicamentos(id)
);

CREATE TABLE IF NOT EXISTS pagos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cita_id INTEGER NOT NULL,
    monto REAL NOT NULL,
    metodo_pago TEXT NOT NULL,
    estado TEXT NOT NULL DEFAULT 'Pagado',
    referencia TEXT,
    fecha_pago TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cita_id) REFERENCES citas(id)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    nombres TEXT NOT NULL,
    apellidos TEXT NOT NULL,
    rol TEXT NOT NULL,
    activo INTEGER NOT NULL DEFAULT 1,
    fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP
);

-- Registro del sistema adaptativo: qué plugin se usó y por qué.
CREATE TABLE IF NOT EXISTS adaptive_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    fecha TEXT NOT NULL,
    strategy_id TEXT NOT NULL,
    clase TEXT NOT NULL,
    lenguaje TEXT NOT NULL,
    regla TEXT NOT NULL,
    motivo TEXT NOT NULL,
    carga INTEGER NOT NULL,
    tasa_error REAL NOT NULL,
    modo_precision INTEGER NOT NULL DEFAULT 0,
    tiempo_ms REAL NOT NULL,
    exito INTEGER NOT NULL DEFAULT 1,
    fallback INTEGER NOT NULL DEFAULT 0,
    mensaje TEXT
);
