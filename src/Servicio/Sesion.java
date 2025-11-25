package Servicio;

import Datos.UsuarioDao;
import Dominio.Usuario;
import java.io.IOException;
import servidorasincrono.ServidorMulti.ServidorMulti;
import servidorasincrono.ServidorMulti.UnCliente;

public class Sesion {

    private final UnCliente cliente;
    private final UsuarioDao ud = new UsuarioDao();
    private boolean sesionInvitado = true;
    private int mensajesPrueba = 3;
    private boolean menuInicio = true;
    private boolean jugandoGato = false;
    private ServicioGrupo sGrupo;
    private int cantidadPruebas = 1;
    private String comandos = """
                              /@ {usuario(s)} -> enviar mensaje privado a uno o varios usuarios
                              /agregar {usuario} -> enviar invitación de amistad
                              /eliminar {usuario} -> enviar eliminar a un amigo
                              /listaramigos -> listar usuarios que sean tus amigos
                              /bloquear {usuario} -> enviar bloquear a un usuario
                              /desbloquear {usuario} -> enviar desbloquear a un usuario
                              /listarbloqueados -> listar usuarios bloqueados
                              /grupo {nombre} -> mandar mensajes en un grupo
                              /grupos -> listar todos los grupos
                              /misgrupos -> listar todos los grupos a los que perteneces
                              /creargrupo {nombre} -> crear un grupo
                              /eliminargrupo {nombre} -> eliminas un grupo que hayas creado
                              /nombregrupo {grupo} {nuevonombre} -> cambiar el nombre de un grupo
                              /entrargrupo {nombre} -> formar parte de un grupo
                              /salirgrupo {nombre} -> dejar de formar parte del grupo
                              /invitargato {usuario} -> enviar invitaciónn de juego
                              /aceptargato {usuario} -> empezar partida de gato
                              /gatoranking -> listar ranking de jugadores
                              /comparargato {usuario} -> comparar estadisticas con otro jugador
                              /salir -> cerrar sesión
                              """;
    public Sesion(UnCliente cliente) {
        this.cliente = cliente;
        sGrupo = new ServicioGrupo(cliente);
    }

    public Sesion() {
        this.cliente = null;
    }

    public String getComandos() {
        return comandos;
    }

    public void mostrarMenu() throws IOException {
        while (menuInicio) {
            cliente.salida().writeUTF("""
                === Aplicacion de Mensajes ===
                1. Iniciar Sesión
                2. Registrarse
                3. Modo Invitado
                """);

            String opcion = cliente.entrada().readUTF();
            switch (opcion) {
                case "1":
                    String mensajito = iniciarSesion();
                    cliente.salida().writeUTF(mensajito);
                    if (mensajito.equals("sesion iniciada.")) {
                        cliente.salida().writeUTF("/help -> para mostrar lista de comandos.\n");
                        cliente.salida().writeUTF("==== " + "[" + cliente.getGrupo() + "]" + cliente.getId() + " ====");
                        sesionInvitado = false;
                        menuInicio = false;
                    }
                    break;
                case "2":
                    mensajito = registrarse();
                    cliente.salida().writeUTF(mensajito + "\n");
                    if (mensajito.equals("registro exitoso.")) {
                        cliente.salida().writeUTF("/help -> para mostrar lista de comandos.\n");
                        sesionInvitado = false;
                        menuInicio = false;
                    }
                    break;
                case "3":
                    if (cantidadPruebas<=0) {
                        cliente.salida().writeUTF("prueba agotada");
                        break;
                    }
                    cantidadPruebas--;
                    sesionInvitado = true;
                    cliente.salida().writeUTF("entraste en modo invitado.");
                    menuInicio = false;
                    break;
                default:
                    cliente.salida().writeUTF("opcion no válida.");
            }
        }
    }

    private boolean yaLogueado(String usuario) {
        for (UnCliente c : ServidorMulti.clientes.values()) {
            if (c.getId().equals(usuario)) {
                return true;
            }
        }
        return false;
    }

    private String iniciarSesion() throws IOException {
        String cred[] = pedirCredenciales().split(" ");
        if (validarCredenciales(cred[0], cred[1])) {
            if (!yaLogueado(cred[0])) {
                if (ud.iniciarSesion(new Usuario(cred[0], cred[1]))) {
                    ServidorMulti.cambiarIdCliente(cliente.getId(), cred[0]);
                    cliente.setGrupos(sGrupo.listarMisGrupos());
                    return "sesion iniciada.";
                }return "usuario o contraseña incorrectos.";
            }return "usuario ya logueado";
        }
        return "longitud usuario debe ser >= 3 y contraseña >= 5 (no caracteres especiales).";
    }

    private String registrarse() throws IOException {
        String cred[] = pedirCredenciales().split(" ");
        if (validarCredenciales(cred[0], cred[1])) {
            if (ud.registrarUsuario(new Usuario(cred[0], cred[1]))) {
                cliente.setGrupos(sGrupo.listarMisGrupos());
                ServidorMulti.cambiarIdCliente(cliente.getId(), cred[0]);
                return "registro exitoso.";
            }
            return "usuario ya registrado.";
        }
        return "longitud usuario debe ser >= 3 y contraseña >= 5 (no caracteres especiales).";

    }

    public void cerrarSesion() throws IOException {
        cliente.salida().writeUTF("cerró sesión: " + cliente.getId() + "\n");
        ServidorMulti.clientes.remove(cliente.getId());
        menuInicio = true;
    }

    private boolean validarCredenciales(String usr, String psw) {
        return usr.length() >= 3 && psw.length() >= 5 && usr.matches("^[a-zA-Z0-9_]+$") && psw.matches("^[a-zA-Z0-9_]+$");
    }

    private String pedirCredenciales() throws IOException {
        cliente.salida().writeUTF("usuario: ");
        String usr = cliente.entrada().readUTF();
        cliente.salida().writeUTF("contraseña: ");
        String psw = cliente.entrada().readUTF();
        if (usr.startsWith(" ") || psw.startsWith(" ") || usr.isBlank() || psw.isBlank()) {//empieza con espacio o esta vacio
            return "vacio vacio";
        }
        return usr + " " + psw;
    }

    public boolean estaJugandoGato() {
        return this.jugandoGato;
    }

    public void asignarJugandoGato(boolean jugandoGato) {
        this.jugandoGato = jugandoGato;
    }

    public boolean esInvitado() {
        return this.sesionInvitado;
    }

    public void setInvitado(boolean invitado) {
        this.sesionInvitado = invitado;
    }

    public int getMensajesRestantes() {
        return this.mensajesPrueba;
    }

    public void consumirMensaje() {
        this.mensajesPrueba--;
    }

    public void setMenuInicio(boolean menuInicio) {
        this.menuInicio = menuInicio;
    }

}
