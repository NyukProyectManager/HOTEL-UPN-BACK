package gestion.com.hotel.services;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class IntentDetectionService {

    private static final List<String> RESERVAR_KEYWORDS = Arrays.asList(
            "reservar", "reserva", "booking", "reservación", "reservacion",
            "habitación", "habitacion", "cuarto", "alojamiento", "estadía", "estadia",
            "disponibilidad", "fechas", "disponible", "quiero reservar",
            "reservar habitacion", "reservar cuarto", "reservar alojamiento",
            "quiero una habitacion", "necesito habitacion", "habitaciones disponibles",
            "check in", "checkin", "check-in", "reservar ahora", "hacer reserva"
    );

    private static final List<String> CONTACTO_KEYWORDS = Arrays.asList(
            "contacto", "contactar", "teléfono", "telefono", "llamar", "llamada",
            "whatsapp", "wsp", "ubicación", "ubicacion", "dirección", "direccion",
            "email", "correo", "redes sociales", "instagram", "facebook", "donde están",
            "donde estan", "numero", "telefono del hotel", "llamar al hotel",
            "como llegar", "ubicacion hotel", "direccion hotel"
    );

    private static final List<String> INFO_KEYWORDS = Arrays.asList(
            "información", "informacion", "saber", "conocer", "detalles", "más", "mas",
            "servicios", "amenidades", "precios", "tarifas", "costos", "habitaciones",
            "categorias", "ubicación", "ubicacion", "políticas", "politicas", "reglas",
            "descripción", "descripcion", "qué ofrecen", "que ofrecen", "hablame más", "hablame mas",
            "restaurant", "restaurante", "piscina", "gimnasio", "gym", "estacionamiento",
            "parking", "desayuno", "wifi", "internet", "promociones", "ofertas",
            "horarios", "horario", "check out", "checkout", "check-out",
            "que incluye", "que tienen", "instalaciones", "comodidades"
    );

    public String detectIntent(String mensaje) {
        if (mensaje == null || mensaje.trim().isEmpty()) {
            return "SALUDO";
        }

        String mensajeLower = mensaje.toLowerCase().trim();

        // Soporte de opciones numéricas directas del menú
        if ("1".equals(mensajeLower)) {
            return "RESERVAR";
        }
        if ("2".equals(mensajeLower)) {
            return "CONTACTO";
        }
        if ("3".equals(mensajeLower)) {
            return "INFO_GENERAL";
        }

        if (esSaludo(mensajeLower)) {
            return "SALUDO";
        }

        if (contienePalabraClave(mensajeLower, RESERVAR_KEYWORDS)) {
            return "RESERVAR";
        }

        if (contienePalabraClave(mensajeLower, CONTACTO_KEYWORDS)) {
            return "CONTACTO";
        }

        if (contienePalabraClave(mensajeLower, INFO_KEYWORDS)) {
            return "INFO_GENERAL";
        }

        return "INFO_GENERAL";
    }

    private boolean esSaludo(String mensaje) {
        List<String> saludos = Arrays.asList(
                "hola", "buenos días", "buen dia", "buenas tardes", "buenas noches",
                "hi", "hello", "hey", "buenas", "saludos"
        );
        
        return saludos.stream().anyMatch(saludo -> 
                mensaje.startsWith(saludo) || mensaje.equals(saludo));
    }

    private boolean contienePalabraClave(String mensaje, List<String> keywords) {
        return keywords.stream().anyMatch(keyword -> mensaje.contains(keyword.toLowerCase()));
    }

    public String getWelcomeMessage() {
        return "¡Hola! Soy Sofía, tu asistente virtual de HotelesUPN. 🏨\n\n" +
                "Estamos aquí para brindarte una experiencia única de hospedaje con " +
                "comodidad, seguridad y el mejor servicio.\n\n" +
                "¿En qué puedo ayudarte hoy?\n\n" +
                "1. 🏠 Reservar - Realiza tu reserva de manera rápida y sencilla\n" +
                "2. 📞 Contacto - Encuentra nuestros datos de contacto y redes sociales\n" +
                "3. 💬 Háblame más - Descubre más sobre nuestros servicios, habitaciones y precios\n\n" +
                "Escribe el número o la opción de tu preferencia.";
    }
}
