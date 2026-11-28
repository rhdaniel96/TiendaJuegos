package cl.duoc.tiendajuegos;

public class SesionUsuario {

    // USUARIO QUE INICIO SESION

    private static String usuarioActual = null;


    // GUARDAR USUARIO AUTENTICADO

    public static void iniciarSesion(String usuario) {

        usuarioActual = usuario;
    }


    // VERIFICAR SI ES ADMINISTRADOR

    public static boolean esAdmin() {

        return "ADMIN".equals(usuarioActual);
    }


    // CERRAR SESION

    public static void cerrarSesion() {

        usuarioActual = null;
    }
}
