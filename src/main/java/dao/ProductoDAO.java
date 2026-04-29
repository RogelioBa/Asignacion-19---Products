/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import config.MongoClientProvider;
import entities.Producto;
import exception.DaoException;
import exception.EntityNotFoundException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

/**
 *
 * @author Roger Jr
 */
public class ProductoDAO implements IProductoDAO {

    private final MongoCollection<Producto> coleccion;

    public ProductoDAO() 
    {
        this.coleccion = MongoClientProvider.INSTANCE.getCollection("productos", Producto.class);
    }

    @Override
    public void create(Producto producto) 
    {
        try 
        {
            if (producto.getId() == null) 
            {
                producto.setId(new ObjectId());
            }
            Date ahora = new Date();
            producto.setCreatedAt(ahora);
            producto.setUpdatedAt(ahora);
            
            coleccion.insertOne(producto);
        } 
        catch (MongoException e) 
        {
            throw new DaoException("Error al insertar el producto en la base de datos", e);
        }
    }

    @Override
    public Producto findById(ObjectId id) 
    {
        try 
        {
            Producto producto = coleccion.find(Filters.eq("_id", id)).first();
            if (producto == null) 
            {
                throw new EntityNotFoundException("No se encontro el producto con ID: " + id);
            }
            return producto;
        } 
        catch (MongoException e) 
        {
            throw new DaoException("Error al buscar el producto por ID", e);
        }
    }

    @Override
    public List<Producto> findAll() 
    {
        try 
        {
            return coleccion.find().into(new ArrayList<>());
        } 
        catch (MongoException e) 
        {
            throw new DaoException("Error al obtener la lista de productos", e);
        }
    }

    @Override
    public void update(Producto producto)
    {
        try 
        {
            if (producto.getId() == null) 
            {
                throw new IllegalArgumentException("El producto debe tener un ID para ser actualizado");
            }
            
            producto.setUpdatedAt(new Date());
            
            Bson filtro = Filters.eq("_id", producto.getId());
            Producto actualizado = coleccion.findOneAndReplace(filtro, producto);
            
            if (actualizado == null) 
            {
                throw new EntityNotFoundException("No se pudo actualizar producto no encontrado con ID: " + producto.getId());
            }
        } 
        catch (MongoException e) 
        {
            throw new DaoException("Error al actualizar el producto", e);
        }
    }

    @Override
    public void deleteById(ObjectId id) 
    {
        try 
        {
            Bson filtro = Filters.eq("_id", id);
            Producto eliminado = coleccion.findOneAndDelete(filtro);
            
            if (eliminado == null) 
            {
                throw new EntityNotFoundException("No se pudo eliminar producto no encontrado con ID: " + id);
            }
        } 
        catch (MongoException e) 
        {
            throw new DaoException("Error al eliminar el producto", e);
        }
    }

    @Override
    public void deleteAll() 
    {
        try 
        {
            coleccion.deleteMany(Filters.empty());
        } 
        catch (MongoException e) 
        {
            throw new DaoException("Error al eliminar todos los productos", e);
        }
    }

    @Override
    public List<Producto> findByNombre(String nombre) 
    {
        try 
        {
            Bson filtro = Filters.regex("nombre", ".*" + nombre + ".*", "i");
            return coleccion.find(filtro).into(new ArrayList<>());
        } 
        catch (MongoException e) 
        {
            throw new DaoException("Error al buscar productos por nombre.", e);
        }
    }

    @Override
    public List<Producto> findByCategoria(String categoria) 
    {
        try 
        {
            Bson filtro = Filters.in("categorias", categoria);
            return coleccion.find(filtro).into(new ArrayList<>());
        }
        catch (MongoException e) 
        {
            throw new DaoException("Error al buscar productos por categoria", e);
        }
    }
}
