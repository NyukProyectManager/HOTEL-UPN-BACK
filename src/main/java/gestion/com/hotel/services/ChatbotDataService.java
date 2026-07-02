package gestion.com.hotel.services;

import gestion.com.hotel.entitys.Categoria;
import gestion.com.hotel.entitys.Habitacion;
import gestion.com.hotel.entitys.Hotel;
import gestion.com.hotel.entitys.Servicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChatbotDataService {

    @Autowired
    private HotelService hotelService;

    @Autowired
    private HabitacionService habitacionService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private ServicioService servicioService;

    public Map<String, Object> getHotelInfo() {
        Map<String, Object> info = new HashMap<>();
        List<Hotel> hoteles = hotelService.findAll();
        
        if (!hoteles.isEmpty()) {
            Hotel hotel = hoteles.get(0);
            info.put("nombre", hotel.getNombre());
            info.put("descripcion", hotel.getDescripcion());
            info.put("descripcionBreve", hotel.getDescripcionBreve());
            info.put("direccion", hotel.getDireccion());
            info.put("ciudad", hotel.getCiudad());
            info.put("telefono", hotel.getTelefono());
            info.put("correo", hotel.getCorreo());
            info.put("activo", hotel.getActivo());
        }
        
        info.put("totalHoteles", hoteles.size());
        return info;
    }

    public Map<String, String> getContactInfo() {
        Map<String, String> contact = new HashMap<>();
        List<Hotel> hoteles = hotelService.findAll();
        
        if (!hoteles.isEmpty()) {
            Hotel hotel = hoteles.get(0);
            contact.put("telefono", hotel.getTelefono());
            contact.put("correo", hotel.getCorreo());
            contact.put("direccion", hotel.getDireccion() + ", " + hotel.getCiudad());
        }
        
        contact.put("whatsapp", "https://wa.me/" + (hoteles.isEmpty() ? "" : hoteles.get(0).getTelefono()));
        contact.put("facebook", "https://facebook.com/hotelesupn");
        contact.put("instagram", "https://instagram.com/hotelesupn");
        
        return contact;
    }

    public Map<String, Object> getHabitacionesInfo() {
        Map<String, Object> info = new HashMap<>();
        try {
            List<Habitacion> habitaciones = habitacionService.findAll();
        
            List<Habitacion> disponibles = habitaciones.stream()
                    .filter(h -> h != null && "DISPONIBLE".equalsIgnoreCase(h.getEstado()))
                    .collect(Collectors.toList());
            
            info.put("totalHabitaciones", habitaciones.size());
            info.put("habitacionesDisponibles", disponibles.size());
            
            Map<String, Long> porCategoria = disponibles.stream()
                    .filter(h -> h.getCategoria() != null)
                    .collect(Collectors.groupingBy(
                            h -> h.getCategoria().getNombre(),
                            Collectors.counting()
                    ));
            info.put("habitacionesPorCategoria", porCategoria);
            
        } catch (Exception e) {
            System.err.println("Error al obtener información de habitaciones: " + e.getMessage());
            info.put("totalHabitaciones", 0);
            info.put("habitacionesDisponibles", 0);
            info.put("habitacionesPorCategoria", new HashMap<>());
        }
        
        return info;
    }

    public List<Map<String, Object>> getCategoriasInfo() {
        try {
            return categoriaService.findAll().stream()
                    .filter(cat -> cat != null && cat.getActivo())
                    .map(cat -> {
                        Map<String, Object> catInfo = new HashMap<>();
                        catInfo.put("nombre", cat.getNombre());
                        catInfo.put("descripcion", cat.getDescripcion());
                        catInfo.put("tarifaBase", cat.getTarifaBase());
                        catInfo.put("capacidad", cat.getCapacidad());
                        return catInfo;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("Error al obtener información de categorías: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Map<String, Object>> getServiciosInfo() {
        return servicioService.findAll().stream()
                .filter(Servicio::getActivo)
                .map(serv -> {
                    Map<String, Object> servInfo = new HashMap<>();
                    servInfo.put("nombre", serv.getNombre());
                    servInfo.put("descripcion", serv.getDescripcion());
                    return servInfo;
                })
                .collect(Collectors.toList());
    }

    public String buildContextForIntent(String intent) {
        StringBuilder context = new StringBuilder();
        
        switch (intent.toLowerCase()) {
            case "reservar":
                context.append("INFORMACIÓN DE RESERVAS:\n");
                Map<String, Object> habInfo = getHabitacionesInfo();
                context.append("- Habitaciones disponibles: ").append(habInfo.get("habitacionesDisponibles")).append(" de ").append(habInfo.get("totalHabitaciones")).append("\n");
                context.append("- Disponibilidad por categoría: ").append(habInfo.get("habitacionesPorCategoria")).append("\n");
                context.append("\nCategorías y precios:\n");
                getCategoriasInfo().forEach(cat -> {
                    context.append(String.format("- %s: $%.2f (capacidad: %d personas)\n", 
                        cat.get("nombre"), cat.get("tarifaBase"), cat.get("capacidad")));
                });
                break;
                
            case "contacto":
                context.append("INFORMACIÓN DE CONTACTO:\n");
                Map<String, String> contact = getContactInfo();
                context.append("- Teléfono: ").append(contact.get("telefono")).append("\n");
                context.append("- Correo: ").append(contact.get("correo")).append("\n");
                context.append("- Dirección: ").append(contact.get("direccion")).append("\n");
                context.append("- WhatsApp: ").append(contact.get("whatsapp")).append("\n");
                context.append("- Facebook: ").append(contact.get("facebook")).append("\n");
                context.append("- Instagram: ").append(contact.get("instagram")).append("\n");
                break;
                
            case "hablame_mas":
            default:
                context.append("INFORMACIÓN GENERAL DEL HOTEL:\n");
                Map<String, Object> hotelInfo = getHotelInfo();
                context.append("- Nombre: ").append(hotelInfo.get("nombre")).append("\n");
                context.append("- Descripción breve: ").append(hotelInfo.get("descripcionBreve")).append("\n");
                context.append("- Descripción: ").append(hotelInfo.get("descripcion")).append("\n");
                context.append("- Dirección: ").append(hotelInfo.get("direccion")).append("\n");
                context.append("- Ciudad: ").append(hotelInfo.get("ciudad")).append("\n");
                context.append("\nSERVICIOS DISPONIBLES:\n");
                getServiciosInfo().forEach(serv -> {
                    context.append("- ").append(serv.get("nombre")).append(": ").append(serv.get("descripcion")).append("\n");
                });
                context.append("\nCATEGORÍAS DE HABITACIONES:\n");
                getCategoriasInfo().forEach(cat -> {
                    context.append(String.format("- %s: $%.2f, capacidad %d personas\n", 
                        cat.get("nombre"), cat.get("tarifaBase"), cat.get("capacidad")));
                });
                break;
        }
        
        return context.toString();
    }
}
