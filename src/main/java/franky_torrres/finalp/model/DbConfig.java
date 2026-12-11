package franky_torrres.finalp.model;

public class DbConfig {
    private final String endpoint;
    private final String puerto;
    private final String usuario;
    private final String contraseña;
    private final String baseDatos;

    public DbConfig(String endpoint, String puerto, String usuario, String contraseña, String baseDatos) {
        this.endpoint = endpoint.trim();
        this.puerto = puerto.trim().isEmpty() ? "3306" : puerto.trim();
        this.usuario = usuario.trim();
        this.contraseña = contraseña;
        this.baseDatos = baseDatos.trim();
    }

    public String getJdbcUrl() {
        return "jdbc:mysql://" + endpoint + ":" + puerto + "/" + baseDatos + "?useSSL=false&serverTimezone=UTC";
    }

    public String getEndpoint() { return endpoint; }
    public String getPuerto() { return puerto; }
    public String getUsuario() { return usuario; }
    public String getContraseña() { return contraseña; }
    public String getBaseDatos() { return baseDatos; }
}