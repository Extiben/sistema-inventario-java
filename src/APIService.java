import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

public class APIService {

    private List<Producto> listaProductos = new ArrayList<>();
    private String rutaJSON = "inventario.json";

    public List<Producto> getProductos() {
        return listaProductos;
    }

    public void agregarProducto(Producto p) {
        listaProductos.add(p);
        guardarAutomaticamente();
    }

    public void eliminarProducto(int index) {
        if (index >= 0 && index < listaProductos.size()) {
            listaProductos.remove(index);
            guardarAutomaticamente();
        }
    }

    public void editarProducto(int index, Producto nuevo) {
        if (index >= 0 && index < listaProductos.size()) {
            listaProductos.set(index, nuevo);
            guardarAutomaticamente();
        }
    }

    public void guardarAutomaticamente() {
        try (Writer writer = new FileWriter(rutaJSON)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(listaProductos, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void cargarDesdeJSON() {
        try (Reader reader = new FileReader(rutaJSON)) {
            Gson gson = new Gson();
            Producto[] productos = gson.fromJson(reader, Producto[].class);
            listaProductos.clear();
            if (productos != null) {
                for (Producto p : productos) {
                    listaProductos.add(p);
                }
            }
        } catch (IOException e) {
            System.out.println("No existe archivo JSON aún.");
        }
    }
}
