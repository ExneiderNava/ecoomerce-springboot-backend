package campusland.ecommerce.services;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class pruebaService {
    public Map<String,String> traerBienvenida(){
        Map<String,String> map = new HashMap<>();
        map.put("message", "Endpoints configurados correctamente");
        return map;
    }
}
