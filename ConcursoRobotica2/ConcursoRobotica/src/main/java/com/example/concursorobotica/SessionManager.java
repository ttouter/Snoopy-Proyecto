package com.example.concursorobotica;

public class SessionManager {
    private static String nombreUsuario;
    private static String emailUsuario;
    private static String tipoUsuario;
    private static int idUsuario;

    // Variables de control de estado
    private static String categoriaEvaluacion;
    // Nueva variable para forzar el modo de vista actual
    private static String rolVisualizacionActual;

    public static void setUsuarioActual(String nombre, String email, String tipo, int id) {
        nombreUsuario = nombre;
        emailUsuario = email;
        tipoUsuario = tipo;
        idUsuario = id;
        // Por defecto, la visualización es su rol principal
        rolVisualizacionActual = tipo;
    }

    public static String getNombreUsuario() { return nombreUsuario; }
    public static String getTipoUsuario() { return tipoUsuario; }
    public static int getIdUsuario() { return idUsuario; }

    // --- LÓGICA DEL ROL HÍBRIDO ---

    // ¿Es un usuario con doble rol?
    public static boolean esRolHibrido() {
        return "COACH_JUEZ".equals(tipoUsuario);
    }

    // Permisos: ¿Puede actuar como Juez? (Juez puro o Híbrido)
    public static boolean puedeAccederComoJuez() {
        return "JUEZ".equals(tipoUsuario) || "COACH_JUEZ".equals(tipoUsuario);
    }

    // Permisos: ¿Puede actuar como Coach? (Coach puro o Híbrido)
    public static boolean puedeAccederComoCoach() {
        return "COACH".equals(tipoUsuario) || "COACH_JUEZ".equals(tipoUsuario);
    }

    // Para saber qué dashboard mostrar o decir "Bienvenido Juez/Coach"
    public static void setRolVisualizacion(String rol) {
        rolVisualizacionActual = rol;
    }

    public static String getRolVisualizacion() {
        if ("COACH_JUEZ".equals(tipoUsuario)) {
            return rolVisualizacionActual != null ? rolVisualizacionActual : "Usuario Híbrido";
        }
        return tipoUsuario;
    }

    // Variables de evaluación
    public static void setCategoriaEvaluacion(String categoria) { categoriaEvaluacion = categoria; }
    public static String getCategoriaEvaluacion() { return categoriaEvaluacion; }
    public static void limpiarCategoriaEvaluacion() { categoriaEvaluacion = null; }

    public static void cerrarSesion() {
        nombreUsuario = null;
        emailUsuario = null;
        tipoUsuario = null;
        idUsuario = 0;
        rolVisualizacionActual = null;
        limpiarCategoriaEvaluacion();
    }
}