import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;

public class Persistencia {

    private static final String RUTA = "data/inventarios.json";

    public static void guardar(EstadoApp estado) {

        try {
            File carpeta = new File("data");
            if (!carpeta.exists()) carpeta.mkdir();

            Gson gson = new GsonBuilder().setPrettyPrinting().create();

            try (FileWriter writer = new FileWriter(RUTA)) {
                gson.toJson(estado, writer);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static EstadoApp cargar() {

        try {
            File archivo = new File(RUTA);
            if (!archivo.exists()) return null;

            Gson gson = new Gson();

            try (FileReader reader = new FileReader(archivo)) {
                return gson.fromJson(reader, EstadoApp.class);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
