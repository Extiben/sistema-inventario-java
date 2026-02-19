import java.util.HashMap;
import java.util.Map;

public class Producto {

    private Map<String, String> atributos = new HashMap<>();

    public void set(String clave, String valor) {
        atributos.put(clave, valor);
    }

    public String get(String clave) {
        return atributos.getOrDefault(clave, "");
    }

    public Map<String, String> getAtributos() {
        return atributos;
    }
}
