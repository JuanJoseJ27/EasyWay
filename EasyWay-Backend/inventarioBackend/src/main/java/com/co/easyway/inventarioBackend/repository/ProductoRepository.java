package com.co.easyway.inventarioBackend.repository;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.co.easyway.inventarioBackend.model.Producto;
import com.co.easyway.inventarioBackend.repository.BPlusTree.BPlusTree;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Repository
public class ProductoRepository implements IProductoRepository {

    private List<Producto> productos = new ArrayList<>();
    private final ObjectMapper mapper = new ObjectMapper();

    private BPlusTree<Integer, Integer> indexById;
    private final int ORDER = 32;

    private final File jsonFile = new File("productos.json");
    private final File indexFile = new File("index_id.json");

    @PostConstruct
    public void load() throws Exception {
        if (jsonFile.exists()) {
            productos = Arrays.asList(mapper.readValue(jsonFile, Producto[].class));
            productos = new ArrayList<>(productos); // mutable
        }

        indexById = BPlusTree.load(
                indexFile.toPath(),
                Integer.class,
                Integer.class,
                ORDER
        );

        // Si el índice está vacío, reconstruir
        if (indexById.search(productos.size()) == null) {
            rebuildIndex();
        }
    }

    private void rebuildIndex() throws Exception {
        indexById = new BPlusTree<>(ORDER);
        for (int i = 0; i < productos.size(); i++) {
            indexById.insert(productos.get(i).getId().intValue(), i);
        }
        indexById.save(indexFile.toPath());
    }

    @PreDestroy
    public void persist() throws Exception {
        mapper.writeValue(jsonFile, productos);
        indexById.save(indexFile.toPath());
    }

    // ---------------------------------------------------------
    // IMPLEMENTACIÓN DE LA INTERFAZ IProductoRepository
    // ---------------------------------------------------------

    @Override
    public Producto guardar(Producto producto) {
        try {
            Integer pos = indexById.search(producto.getId().intValue());

            if (pos != null) {
                productos.set(pos, producto);
            } else {
                productos.add(producto);
                int newPos = productos.size() - 1;
                indexById.insert(producto.getId().intValue(), newPos);
            }

            mapper.writeValue(jsonFile, productos);
            indexById.save(indexFile.toPath());

        } catch (Exception e) {
            throw new RuntimeException("Error guardando producto", e);
        }

        return producto;
    }

    @Override
    public List<Producto> obtenerTodos() {
        return productos;
    }

    @Override
    public Optional<Producto> obtenerPorId(Long id) {
        Integer pos = indexById.search(id.intValue());
        if (pos == null || pos < 0 || pos >= productos.size()) {
            return Optional.empty();
        }
        return Optional.of(productos.get(pos));
    }

    @Override
    public void eliminarPorId(Long id) {
        Integer pos = indexById.search(id.intValue());
        if (pos == null) return;

        productos.remove((int) pos);
        indexById.delete(Integer.valueOf(id.intValue()));
        try {
            rebuildIndex();
            mapper.writeValue(jsonFile, productos);
        } catch (Exception e) {
            throw new RuntimeException("Error eliminando producto", e);
        }
    }

    @Override
    public List<Producto> obtenerPorNombre(String nombre) {
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : productos) {
            if (p.getNombre() != null && p.getNombre().equalsIgnoreCase(nombre)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    @Override
    public List<Producto> obtenerPorSeccion(String seccion) {
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : productos) {
            if (p.getSeccion() != null && p.getSeccion().equalsIgnoreCase(seccion)) {
                resultado.add(p);
            }
        }
        return resultado;
    }
}
