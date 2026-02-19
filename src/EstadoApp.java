import java.util.List;
import java.util.Map;

public class EstadoApp {

    public Map<String, List<Producto>> inventarios;
    public Map<String, List<String>> columnasPorInventario;
    public String inventarioActivo;

    public EstadoApp(Map<String, List<Producto>> inventarios,
                     Map<String, List<String>> columnasPorInventario,
                     String inventarioActivo) {

        this.inventarios = inventarios;
        this.columnasPorInventario = columnasPorInventario;
        this.inventarioActivo = inventarioActivo;
    }
}
