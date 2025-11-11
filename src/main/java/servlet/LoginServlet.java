package servlet;
/*
Descripción: Servlet que maneja el login de usuarios, creación de Cookies y la visualización de productos.
Si el usuario ya ha visitado antes, se muestra el precio de los productos.
Si es la primera vez que visita, no se muestra el precio y se crea una cookie para
indicar que ha visitado.
Autor: Dilan Salazar
Fecha: 2025-10-11
 */

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import models.Producto;
import service.ProductoService;
import service.ProductoServiceImplement;

@WebServlet({"/login", "/login.html"})
public class LoginServlet extends HttpServlet {

    // Credenciales de ejemplo
    final static String USERNAME = "DASHMP";
    final static String PASSWORD = "12345";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Establece el tipo de contenido para la respuesta (HTML con UTF-8)
        resp.setContentType("text/html;charset=UTF-8");
        // Recupera las cookies de la petición; si es null, usa un array vacío para evitar NPE
        Cookie[] cookies = req.getCookies() != null ? req.getCookies() : new Cookie[0];
        // Busca una cookie llamada "username" y obtiene su valor si existe
        Optional<String> cookieOptional = Arrays.stream(cookies)
                .filter(c -> "username".equals(c.getName()))
                .map(Cookie::getValue)
                .findAny();

        // Si la cookie username existe, se muestra una página HTML de bienvenida y un enlace a productos
        if (cookieOptional.isPresent()) {
            try (PrintWriter out = resp.getWriter()) {
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head><meta charset='utf-8'>");
                out.println("<title>Login</title></head>");
                out.println("<style>");
                out.println("body { font-family: Arial, sans-serif; background: #f0f4f7; margin: 0; padding: 30px; }");
                out.println("h1 { color: #2c3e50; text-align: center; }");
                out.println(".username { color: #0078ff; font-weight: bold; }");
                out.println("a { display: block; width: fit-content; margin: 20px auto; text-decoration: none; background-color: #3498db; color: white; padding: 10px 20px; border-radius: 5px; transition: background 0.3s; }");
                out.println("a:hover { background-color: #2980b9; }");
                out.println("</style>");
                out.println("<body>");
                // Mensaje de bienvenida con el nombre resaltado
                out.println("<h1>Bienvenido de nuevo, <span class='username'>" + cookieOptional.get() + "</span>!</h1>");
                out.println("<a href='productos.html'>Ir a productos</a>");
                out.println("</body></html>");

            }
        } else {
            // Si no existe la cookie, reenvía la petición al JSP de login para mostrar el formulario
            getServletContext().getRequestDispatcher("/Login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Inicializa el servicio de productos y obtiene la lista a mostrar
        ProductoService service = new ProductoServiceImplement();
        List<Producto> productos = service.listar();

        // Lee los parámetros del formulario (usuario y contraseña)
        String username = req.getParameter("user");
        String password = req.getParameter("password");

        // Valida credenciales contra valores estáticos definidos como ejemplo
        if (USERNAME.equals(username) && PASSWORD.equals(password)) {

            // Comprueba si el usuario ya visitó antes buscando la cookie 'visited'
            boolean visitedBefore = false;
            Cookie[] cookies = req.getCookies();
            if (cookies != null) {
                for (Cookie c : cookies) {
                    if (c.getName().equals("visited")) {
                        visitedBefore = true;
                        break;
                    }
                }
            }

            // Crea la cookie 'username' con el nombre de usuario
            Cookie cookieUser = new Cookie("username", username);
            resp.addCookie(cookieUser);

            // Si es la primera visita (no existe 'visited'), crea la cookie 'visited'
            if (!visitedBefore) {
                Cookie visitCookie = new Cookie("visited", "true");
                resp.addCookie(visitCookie);
            }

            // Prepara la respuesta HTML mostrando la lista de productos
            // Si el usuario ya visitó antes, se incluye la columna y valores de precio
            resp.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head><meta charset='utf-8'>");
                out.println("<title>Productos</title></head>");
                out.println("<style>");
                out.println("/* Estilo general del cuerpo y fuente */");
                out.println("body { font-family: Arial, sans-serif; background: #f0f4f7; margin: 0; padding: 30px; }");
                out.println("h1 { color: #2c3e50; text-align: center; }");
                out.println("h2 { text-align: center; color: #34495e; }");
                out.println("table { width: 80%; margin: 30px auto; border-collapse: collapse; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
                out.println("th, td { padding: 12px 15px; border: 1px solid #ccc; text-align: center; }");
                out.println("th { background-color: #3498db; color: white; }");
                out.println("tr:nth-child(even) { background-color: #ecf0f1; }");
                out.println("a { display: block; width: fit-content; margin: 20px auto; text-decoration: none; background-color: #3498db; color: white; padding: 10px 20px; border-radius: 5px; transition: background 0.3s; }");
                out.println("a:hover { background-color: #2980b9; }");
                out.println("</style>");
                out.println("<body>");
                out.println("<h1>Bienvenido <span style='color:#0078ff; font-weight:bold;'>" + username + "</span></h1>");
                out.println("<h2>Listado de productos</h2>");
                out.println("<table border='1'>");
                out.println("<tr>");
                out.println("<th>ID</th>");
                out.println("<th>Nombre</th>");
                out.println("<th>Tipo</th>");
                // Agrega el encabezado de precio solo si ya ha visitado antes
                if (visitedBefore) {
                    out.println("<th>Precio</th>");
                }
                out.println("</tr>");

                // Recorre la lista de productos y genera filas HTML
                for (Producto p : productos) {
                    out.println("<tr>");
                    out.println("<td>" + p.getId() + "</td>");
                    out.println("<td>" + p.getNombre() + "</td>");
                    out.println("<td>" + p.getTipo() + "</td>");
                    // Muestra el precio solo si la cookie 'visited' estaba presente
                    if (visitedBefore) {
                        out.println("<td>$" + p.getPrecio() + "</td>");
                    }
                    out.println("</tr>");
                }
                out.println("</table>");
                // Enlace para volver a la página de inicio de la aplicación
                out.println("<br><a href='" + req.getContextPath() + "/index.html'>Volver al inicio</a>");
                out.println("</body></html>");
            }
        } else {
            // Responde con 401 Unauthorized si las credenciales no coinciden
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                    "Lo sentimos, no tiene acceso o revise sus credenciales");
        }
    }
}
