package utng.gtid232.adla.modelo;

/**
 * Clase modelo que representa a un usuario dentro del sistema ADLA,
 * almacenando sus datos personales, credenciales, rol y estado.
 * 
 * <<fue hecha por Daniel Delgado Torres>>
 */
public class Usuario {
    /* Variable estática para llevar el control o contexto del rol activo en la sesión actual */
    public static String rolActual;
    private int id;
    private String nombre;
    private String apellidos; 
    private String usuario;
    private String correo;
    private String contrasena;
    private String rol;
    private String estado;
    
    /* Constructor vacio por defecto para inicializar la clase sin valores preasignados */
    public Usuario() {}
    
    /* Constructor sobrecargado para inicializar un nuevo usuario con sus datos principales */
    public Usuario(String nombre, String apellidos, String usuario, String correo, String contrasena, String rol, String estado) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.correo = correo;
        this.contrasena = contrasena;
        this.rol = rol;
        this.estado = estado;
    }
    
    /* Obtiene o establece el identificador único del usuario */
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    /* Obtiene o establece el nombre del usuario */
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
   
    /* Obtiene o establece los apellidos del usuario */
    public String getApellidos() { return apellidos; } 
    public void setApellidos(String apellidos) { this.apellidos = apellidos; } 

    /* Obtiene o establece el nombre de usuario para el inicio de sesión */
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    /* Obtiene o establece el correo del usuario */
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    /* Obtiene o establece la contraseña del usuario */
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    /* Obtiene o establece el rol del usuario con sus permisos */
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    /* Obtiene o establece el estado actual del usuario */
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}