package utng.gtid232.adla.modelo;

/**
 * Clase de utilidad para gestionar la sesión del usuario actual en el sistema ADLA,
 * almacenando de forma estática su identificador y rol.
 * 
 * <<fue hecha por Daniel Delgado Torres>>
 */
public class SesionUsuario {

    /* Almacena el rol correspondiente al usuario que ha iniciado sesión actualmente */
    public static String rolActual;
    
    /* Almacena el nombre o identificador del usuario que se encuentra activo en el sistema */
    private static String usuarioActual;

    /* Obtiene o establece el nombre del usuario actualmente autenticado en la sesión */
    public static String getUsuarioActual() {
        return usuarioActual;
    }

    public static void setUsuarioActual(String usuario) {
        usuarioActual = usuario;
    }
}