// /webapps/infoEmpleo-GA7-220501096-AA2-EV02/ControlEmpleados/src/main/java/web/ServletControlador.java
package web;

import datos.EmpleadoDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;
import modelo.Empleado;

/**
 *
 * @author Erik Lemus
 */
@WebServlet(name = "ServletControlador", urlPatterns = {"/ServletControlador"})
public class ServletControlador extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = Optional.ofNullable(request.getParameter("accion")).orElse("listar");
        
        switch (accion) {
            case "editar" -> this.editarEmpleado(request, response);
            case "eliminar" -> this.eliminarEmpleado(request, response);
            default -> this.listarEmpleados(request, response); // "listar" es la acción por defecto
        }
    }

    private void listarEmpleados(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Empleado> empleados = new EmpleadoDAO().listar();
        System.out.println("empleados: " + empleados);
        
        HttpSession sesion = request.getSession();
        sesion.setAttribute("empleados", empleados);
        sesion.setAttribute("totalEmpleados", empleados.size());
        sesion.setAttribute("salarioTotal", this.calcularSalarioTotal(empleados));
        
        // Esta línea es importante para la acción GET.
        // En lugar de redirigir, hacemos un forward para no perder los objetos request y response.
        request.getRequestDispatcher("empleados.jsp").forward(request, response);
    }

    private double calcularSalarioTotal(List<Empleado> empleados) {
        return empleados.stream().mapToDouble(Empleado::getSalario).sum();
    }

    private void editarEmpleado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int idEmpleado = Integer.parseInt(request.getParameter("idEmpleado"));
        Empleado empleado = new EmpleadoDAO().encontrarEmpleado(new Empleado(idEmpleado));
        request.setAttribute("empleado", empleado);
        String jspEditar = "/WEB-INF/paginas/empleado/editarEmpleado.jsp";
        request.getRequestDispatcher(jspEditar).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = Optional.ofNullable(request.getParameter("accion")).orElse("listar");
        
        switch (accion) {
            case "insertar" -> this.insertarEmpleado(request, response);
            case "modificar" -> this.modificarEmpleado(request, response);
            default -> this.listarEmpleados(request, response);
        }
    }

    private void insertarEmpleado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nombre = request.getParameter("nombre");
        String empresa = request.getParameter("empresa");
        String descripcion = request.getParameter("descripcion");
        double salario = 0;
        String salarioStr = request.getParameter("salario");
        if (salarioStr != null && !salarioStr.isEmpty()) {
            salario = Double.parseDouble(salarioStr);
        }

        Empleado empleado = new Empleado(nombre, empresa, descripcion, salario);
        new EmpleadoDAO().insertar(empleado);
        
        // **CAMBIO CLAVE:** Redirigimos en lugar de hacer forward.
        // Esto hace que el navegador solicite la página de nuevo con una petición GET,
        // refrescando todos los datos (lista y totales).
        response.sendRedirect("ServletControlador");
    }

    private void modificarEmpleado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int idEmpleado = Integer.parseInt(request.getParameter("idEmpleado"));
        String nombre = request.getParameter("nombre");
        String empresa = request.getParameter("empresa");
        String descripcion = request.getParameter("descripcion");
        double salario = 0;
        String salarioStr = request.getParameter("salario");
        if (salarioStr != null && !salarioStr.isEmpty()) {
            salario = Double.parseDouble(salarioStr);
        }

        Empleado empleado = new Empleado(idEmpleado, nombre, empresa, descripcion, salario);
        new EmpleadoDAO().actualizar(empleado);
        
        // **CAMBIO CLAVE:** Redirigimos para actualizar la vista.
        response.sendRedirect("ServletControlador");
    }
    
    private void eliminarEmpleado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int idEmpleado = Integer.parseInt(request.getParameter("idEmpleado"));
        Empleado empleado = new Empleado(idEmpleado);
        new EmpleadoDAO().eliminar(empleado);
        
        // **CAMBIO CLAVE:** También redirigimos aquí.
        response.sendRedirect("ServletControlador");
    }
}