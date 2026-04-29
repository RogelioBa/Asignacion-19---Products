/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package app;

import config.MongoClientProvider;
import dao.IProductoDAO;
import dao.ProductoDAO;
import entities.Producto;
import entities.Proveedor;
import exception.DaoException;
import exception.EntityNotFoundException;
import java.util.Arrays;
import java.util.List;

/**
 *
 * @author Roger Jr
 */
public class Asig19 
{
    public static void main(String[] args) 
    {

        try 
        {
            MongoClientProvider.INSTANCE.init();
        } 
        catch (Exception e) 
        {
            System.err.println("Error grave al inicializar MongoDB: " + e.getMessage());
            return; 
        }

        try {
            IProductoDAO dao = new ProductoDAO();
            
            Producto monitor = new Producto();
            monitor.setNombre("Monitor Gaming IPS 240Hz 24 pulgadas");
            monitor.setPrecio(6500.50);
            monitor.setStock(15);
            monitor.setCategorias(Arrays.asList("Monitor", "Periféricos", "Gaming"));
            
            Proveedor proveedor = new Proveedor("Tech Obregon Imports", "ventas@techobregon.mx", "Mexico");
            monitor.setProveedor(proveedor);
            
            dao.create(monitor);

            System.out.println("Leer por _id");
            Producto productoLeido = dao.findById(monitor.getId());
            System.out.println("Producto encontrado en BD: " + productoLeido.toString());
            System.out.println("Proveedor: " + productoLeido.getProveedor().getNombre());

            System.out.println("Actualizar");
            productoLeido.setPrecio(5999.00);
            productoLeido.setStock(14);
            dao.update(productoLeido);


            System.out.println("Listar todos");
            List<Producto> inventario = dao.findAll();
            for (Producto p : inventario) 
            {
                System.out.println(" -> " + p.toString());
            }

            System.out.println("Eliminar por _id.");
            dao.deleteById(monitor.getId());

        } 
        catch (EntityNotFoundException e) 
        {
            System.err.println(e.getMessage());
        } 
        catch (DaoException e) 
        {
            System.err.println(e.getMessage());
        } 
        catch (Exception e) 
        {
            System.err.println(e.getMessage());
        }
    
    }
}
