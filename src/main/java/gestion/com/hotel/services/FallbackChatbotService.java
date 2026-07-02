package gestion.com.hotel.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FallbackChatbotService {

    @Autowired
    private ChatbotDataService chatbotDataService;

    @Value("${app.reserva.url:http://localhost:4200/reservas}")
    private String reservaUrl;

    public String generarRespuesta(String intent, String mensajeUsuario) {
        try {
            switch (intent) {
                case "RESERVAR":
                    return generarRespuestaReservar();
                case "CONTACTO":
                    return generarRespuestaContacto();
                case "INFO_GENERAL":
                    return generarRespuestaInfoGeneral(mensajeUsuario);
                default:
                    return generarRespuestaDefault();
            }
        } catch (Exception e) {
            return generarRespuestaError();
        }
    }

    private String generarRespuestaReservar() {
        try {
            Map<String, Object> habInfo = chatbotDataService.getHabitacionesInfo();
            long disponibles = ((Number) habInfo.get("habitacionesDisponibles")).longValue();
            long total = ((Number) habInfo.get("totalHabitaciones")).longValue();

            StringBuilder respuesta = new StringBuilder();
            respuesta.append("¡Excelente elección! Me encantaría ayudarte a realizar tu reserva. 🏨\n\n");
            respuesta.append("Actualmente tenemos ").append(disponibles).append(" habitaciones disponibles de ")
                    .append(total).append(" en total para ofrecerte la mejor experiencia.\n\n");

            try {
                chatbotDataService.getCategoriasInfo().forEach(cat -> {
                    respuesta.append(String.format("- %s: $%.2f por noche (capacidad: %d personas)\n",
                            cat.get("nombre"), cat.get("tarifaBase"), cat.get("capacidad")));
                });
            } catch (Exception e) {
                System.err.println("Error al obtener categorías en fallback: " + e.getMessage());
                respuesta.append("Contáctanos para conocer nuestras tarifas disponibles y promociones especiales.\n");
            }

            respuesta.append("\nPara completar tu reserva de manera segura y rápida, por favor visita: ").append(reservaUrl);
            respuesta.append("\n\n¿En qué más puedo ayudarte hoy?");
            
            return respuesta.toString();
        } catch (Exception e) {
            System.err.println("Error en generarRespuestaReservar: " + e.getMessage());
            return "¡Excelente elección! Me encantaría ayudarte a realizar tu reserva. 🏨\n\n" +
                   "Para completar tu reserva de manera segura y rápida, por favor visita: " + reservaUrl + "\n\n" +
                   "¿En qué más puedo ayudarte hoy?";
        }
    }

    private String generarRespuestaContacto() {
        Map<String, String> contact = chatbotDataService.getContactInfo();

        StringBuilder respuesta = new StringBuilder();
        respuesta.append("¡Claro que sí! Aquí tienes nuestra información de contacto para atenderte: 📞\n\n");
        respuesta.append("Teléfono: ").append(contact.get("telefono")).append("\n");
        respuesta.append("Correo electrónico: ").append(contact.get("correo")).append("\n");
        respuesta.append("Dirección: ").append(contact.get("direccion")).append("\n");
        respuesta.append("WhatsApp: ").append(contact.get("whatsapp")).append("\n");
        respuesta.append("Facebook: ").append(contact.get("facebook")).append("\n");
        respuesta.append("Instagram: ").append(contact.get("instagram")).append("\n");
        respuesta.append("\nNuestro equipo está disponible las 24 horas para asistirte. ¡Esperamos verte pronto!");
        respuesta.append("\n\n¿En qué más puedo ayudarte hoy?");
        
        return respuesta.toString();
    }

    private String generarRespuestaInfoGeneral(String mensajeUsuario) {
        Map<String, Object> hotelInfo = chatbotDataService.getHotelInfo();
        String mensajeLower = mensajeUsuario.toLowerCase();

        StringBuilder respuesta = new StringBuilder();

        if (mensajeLower.contains("servicio") || mensajeLower.contains("amenidades")) {
            respuesta.append("Nuestros servicios están diseñados para brindarte la mejor experiencia: ✨\n\n");
            chatbotDataService.getServiciosInfo().forEach(serv -> {
                respuesta.append("- ").append(serv.get("nombre")).append(": ")
                        .append(serv.get("descripcion")).append("\n");
            });
        } else if (mensajeLower.contains("precio") || mensajeLower.contains("tarifa") || mensajeLower.contains("costo")) {
            respuesta.append("Aquí tienes nuestras tarifas actualizadas: 💰\n\n");
            chatbotDataService.getCategoriasInfo().forEach(cat -> {
                respuesta.append(String.format("- %s: $%.2f por noche\n",
                        cat.get("nombre"), cat.get("tarifaBase")));
            });
            respuesta.append("\nLos precios pueden variar según la temporada. Contáctanos para promociones especiales.");
        } else if (mensajeLower.contains("habitación") || mensajeLower.contains("cuarto")) {
            respuesta.append("Información sobre nuestras habitaciones: 🏠\n\n");
            Map<String, Object> habInfo = chatbotDataService.getHabitacionesInfo();
            respuesta.append(String.format("Contamos con %d habitaciones disponibles de %d en total.\n\n",
                    habInfo.get("habitacionesDisponibles"), habInfo.get("totalHabitaciones")));
            chatbotDataService.getCategoriasInfo().forEach(cat -> {
                respuesta.append(String.format("- %s: Capacidad para %d personas\n",
                        cat.get("nombre"), cat.get("capacidad")));
            });
        } else if (mensajeLower.contains("ubicación") || mensajeLower.contains("donde") || mensajeLower.contains("dirección")) {
            respuesta.append("Nuestra ubicación privilegiada: 📍\n\n");
            respuesta.append("Dirección: ").append(hotelInfo.get("direccion")).append("\n");
            respuesta.append("Ciudad: ").append(hotelInfo.get("ciudad")).append("\n");
            respuesta.append("\nEstamos ubicados en una zona estratégica cerca de los principales puntos de interés.");
        } else {
            respuesta.append("Sobre ").append(hotelInfo.get("nombre")).append(": 🏨\n\n");
            respuesta.append(hotelInfo.get("descripcionBreve")).append("\n\n");
            respuesta.append("Descripción: ").append(hotelInfo.get("descripcion")).append("\n\n");
            respuesta.append("¿Te gustaría saber más sobre nuestros servicios, precios o habitaciones específicas?");
        }

        respuesta.append("\n\n¿En qué más puedo ayudarte hoy?");
        return respuesta.toString();
    }

    private String generarRespuestaDefault() {
        return "Lo siento, no entendí tu solicitud. Por favor, elige una de las siguientes opciones:\n\n" +
                "1. 🏠 Reservar - Realiza tu reserva\n" +
                "2. 📞 Contacto - Información de contacto\n" +
                "3. 💬 Háblame más - Información sobre el hotel\n\n" +
                "¿En qué más puedo ayudarte hoy?";
    }

    private String generarRespuestaError() {
        return "Lo siento, en este momento no puedo procesar tu solicitud debido a un error técnico. " +
                "Por favor, intenta nuevamente más tarde o contáctanos directamente por teléfono. " +
                "¡Gracias por tu comprensión! 😊";
    }
}
