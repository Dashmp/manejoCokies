package servlet;

/*
Descripción: Servlet que genera un listado de productos en diferentes formatos:
HTML, Excel (XLS) y JSON.
Autor: Dilan Salazar
Fecha: 2025-10-11
 */
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.ProductoService;
import service.ProductoServiceImplement;
import models.Producto;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;


@WebServlet({"/productos.xls","/productos.html","/producto.json"})
public class ProductosXlsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        ProductoService service = new ProductoServiceImplement();
        List<Producto> productos = service.listar();


        resp.setContentType("text/html;charset=UTF-8");
        //Obtener el path del servlet para determinar el formato de salida
        String servletPath = req.getServletPath();
        boolean esXls = servletPath.endsWith("xls");
        boolean esJson = servletPath.endsWith("json");//Nuevo: bandera para JSON

        if (esXls) {
            resp.setContentType("application/vnd.ms-excel");
            resp.setHeader("Content-Disposition", "attachment; filename=productos.xls");
        } else if (esJson) {//Nuevo: configuracion para JSON
            resp.setContentType("application/vnd.ms-json");
        } else {
            resp.setContentType("text/html;charset=UTF-8");
        }
        try (PrintWriter out = resp.getWriter()) {
            if (esJson) {
                //Construimos la respuesta Json manualmente (se puede mejorar con una libreria como JSON)
                StringBuilder json = new StringBuilder();
                json.append("[\n");
                for (int i = 0; i < productos.size(); i++) {
                    Producto p = productos.get(i);
                    json.append("{\n");
                    json.append("    \"id\": ").append(p.getId()).append(",\n");
                    json.append("    \"nombre\": \"").append(p.getNombre()).append("\",\n");
                    json.append("    \"tipo\": \"").append(p.getTipo()).append("\",\n");
                    json.append("    \"precio\": ").append(p.getPrecio()).append("\n");
                    json.append("  }");
                    if (i < productos.size() - 1) {
                        json.append(",\n");
                    }
                }
                json.append("\n]");
                out.println(json.toString());
            } else {//logica para html o xls (que comparte la estructura de la tabla)


                if (!esXls) {
                    //creo la plantilla html
                    out.println("<!DOCTYPE html>");
                    out.println("<html>");
                    out.println("<head>");
                    out.println("<meta charset='utf-8'>");
                    out.println("<title>Listado de productos</title>");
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
                    out.println("</head>");
                    out.println("<body>");
                    out.println("<h1>Listado de productos</h1>");
                    out.println("<p><a href=\"" + req.getContextPath() + "/productos.xls" + "\">Exportar a excel</a></p>");
                    out.println("<p><a href=\"" + req.getContextPath() + "/producto.json" + "\">Mostrar JSON</a></p>");
                }
                out.println("<table>");
                out.println("<tr>");
                out.println("<th>ID</th>");
                out.println("<th>Nombre</th>");
                out.println("<th>Tipo</th>");
                out.println("<th>Precio</th>");
                out.println("</tr>");
                productos.forEach(p -> {
                    out.println("<tr>");
                    out.println("<td>" + p.getId() + "</td>");
                    out.println("<td>" + p.getNombre() + "</td>");
                    out.println("<td>" + p.getTipo() + "</td>");
                    out.println("<td>" + p.getPrecio() + "</td>");
                    out.println("</tr>");
                });
                out.println("</table>");
                if (!esXls) {
                    out.println("<br>");
                    out.println("<a href='index.html'>Regresar</a>");
                    out.println("</body>");
                    out.println("</html>");
                }

            }
        }
    }
}
