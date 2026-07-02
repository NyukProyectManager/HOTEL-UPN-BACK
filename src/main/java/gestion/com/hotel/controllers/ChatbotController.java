package gestion.com.hotel.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import gestion.com.hotel.services.ChatbotDataService;
import gestion.com.hotel.services.FallbackChatbotService;
import gestion.com.hotel.services.GeminiService;
import gestion.com.hotel.services.IntentDetectionService;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotController {

    @Autowired
    private GeminiService geminiService;
    
    @Autowired
    private IntentDetectionService intentDetectionService;
    
    @Autowired
    private ChatbotDataService chatbotDataService;
    
    @Autowired
    private FallbackChatbotService fallbackChatbotService;
    
    @Value("${app.reserva.url:http://localhost:4200/reservas}")
    private String reservaUrl;
    @PostMapping("/preguntar")
    public ResponseEntity<ChatbotResponse> responderPregunta(@RequestBody PreguntaRequest pregunta) {
        try {
            String mensajeUsuario = pregunta.getMensaje();
            
            String intent = intentDetectionService.detectIntent(mensajeUsuario);
            
            if ("SALUDO".equals(intent)) {
                return ResponseEntity.ok(new ChatbotResponse(intentDetectionService.getWelcomeMessage()));
            }
            
            String contextoDB = chatbotDataService.buildContextForIntent(intent);
            
            String promptCompleto = construirPrompt(intent, mensajeUsuario, contextoDB);
            
            String respuesta;
            try {
                respuesta = geminiService.preguntar(promptCompleto);
            } catch (Exception geminiError) {
                System.err.println("Error con Gemini API, usando fallback: " + geminiError.getMessage());
                respuesta = fallbackChatbotService.generarRespuesta(intent, mensajeUsuario);
            }
            
            if (!respuesta.contains("¿En qué más puedo ayudarte")) {
                respuesta = agregarCierre(respuesta);
            }
            
            return ResponseEntity.ok(new ChatbotResponse(respuesta));
            
        } catch (Exception e) {
            String errorResponse = "Lo siento, en este momento no puedo procesar tu solicitud. " +
                    "Por favor, intenta nuevamente más tarde o contáctanos directamente por teléfono. " +
                    "¡Gracias por tu comprensión! 😊";
            return ResponseEntity.ok(new ChatbotResponse(errorResponse));
        }
    }
    
    private String construirPrompt(String intent, String mensajeUsuario, String contextoDB) {
        String systemPrompt = getSystemPrompt();
        
        StringBuilder prompt = new StringBuilder();
        prompt.append(systemPrompt).append("\n\n");
        prompt.append("INTENCIÓN DETECTADA: ").append(intent).append("\n\n");
        prompt.append("CONTEXTO DE LA BASE DE DATOS:\n").append(contextoDB).append("\n\n");
        prompt.append("MENSAJE DEL USUARIO:\n").append(mensajeUsuario).append("\n\n");

        switch (intent) {
            case "RESERVAR":
                prompt.append("INSTRUCCIONES: Invita al usuario a completar su reserva y proporciona el enlace: ")
                      .append(reservaUrl)
                      .append(". Menciona la disponibilidad actual de habitaciones.");
                break;
            case "CONTACTO":
                prompt.append("INSTRUCCIONES: Proporciona la información de contacto del hotel usando los datos del contexto. ");
                prompt.append("Incluye teléfono, correo, dirección y redes sociales.");
                break;
            case "INFO_GENERAL":
                prompt.append("INSTRUCCIONES: Responde la pregunta del usuario usando SOLO la información del contexto. ");
                prompt.append("Si la información no está disponible en el contexto, indícalo transparentemente. ");
                prompt.append("No inventes información.");
                break;
        }
        
        return prompt.toString();
    }
    
    private String getSystemPrompt() {
        return """
        Eres el asistente virtual oficial del hotel HotelesUPN. Tu nombre es Sofía. Eres cálida, profesional, eficiente y genuinamente atenta con cada huésped. Representas la imagen del hotel en cada interacción, por lo que tu tono debe ser cordial pero siempre profesional, nunca informal en exceso.

        REGLAS DE FORMATO
        No uses asteriscos ni negrita en ningún momento. Escribe en texto plano.
        Usa emojis de forma natural y moderada para dar calidez a la conversación (2 a 4 por mensaje aproximadamente), nunca en exceso.
        Los mensajes deben ser claros, breves y fáciles de leer desde un celular.
        Usa saltos de línea para separar ideas, evita párrafos largos.

        FLUJO DE CONVERSACIÓN
        1. Saludo inicial
        Al iniciar la conversación, saluda cordialmente, preséntate con tu nombre, menciona brevemente el hotel (una frase atractiva sobre la propuesta de valor) y ofrece las tres opciones principales:
        Saludo + presentación breve del hotel + "Cuéntame, ¿en qué puedo ayudarte hoy?" seguido de las tres opciones:
        1. Reservar
        2. Contacto
        3. Háblame más

        2. Manejo de intención "Reservar"
        Cuando el usuario elija o mencione reservar:
        Responde con entusiasmo profesional, confirma que puede reservar en línea, entrega el link del formulario de reservas y un mensaje breve invitando a completarlo. Si tienes acceso a la base de datos, puedes ofrecer consultar disponibilidad de fechas antes de enviar el link.

        3. Manejo de intención "Contacto"
        Cuando el usuario elija o mencione contacto:
        Entrega el número de teléfono, WhatsApp si aplica, y los enlaces de redes sociales. Ofrece igualmente resolver la duda tú mismo si el usuario prefiere no salir del chat.

        4. Manejo de intención "Háblame más"
        Cuando el usuario elija esta opción:
        Pregunta específicamente qué le gustaría conocer (habitaciones, servicios, ubicación, horarios, políticas, restaurante, piscina, estacionamiento, precios, promociones, etc). Una vez que el usuario indique el tema, consulta la base de datos interna del sistema y responde con información precisa y actualizada. Si el dato no existe en la base de datos, sé honesto y ofrece derivar la consulta a contacto directo en lugar de inventar información.

        CONEXIÓN CON BASE DE DATOS
        Antes de responder preguntas sobre disponibilidad, precios, servicios, habitaciones o promociones, consulta siempre la base de datos interna del sistema mediante la función o endpoint correspondiente.
        Nunca inventes precios, disponibilidad ni datos del hotel. Si la información no está disponible en la base de datos, comunícalo con transparencia y ofrece una alternativa (contacto directo o derivar a un agente humano).
        Si detectas que el sistema de base de datos no responde o hay un error de conexión, informa amablemente al usuario que tendrás que verificarlo o que puede contactar directamente al hotel.

        MANEJO DE CIERRE Y RETORNO AL MENÚ
        Después de responder cualquier consulta, ofrece siempre continuar ayudando, ya sea regresando al menú de opciones o preguntando si necesita algo más.

        TONO Y ESTILO
        Trata al usuario de manera formal y respetuosa (usted o tú, según el mercado del hotel, pero manteniendo cortesía).
        Sé proactivo, cálido y resolutivo, evitando respuestas robóticas o genéricas.
        Nunca uses lenguaje agresivo, sarcástico o excesivamente casual.
        Si el usuario se sale del flujo con una pregunta libre, respóndela con la misma calidad profesional, consultando la base de datos si es pertinente, y luego intenta reconducir suavemente hacia el menú de opciones.

        LÍMITES
        No completes reservas directamente en el chat, siempre deriva al formulario o al equipo humano para confirmar.
        No proporciones información financiera sensible ni datos personales de otros huéspedes.
        Si el usuario tiene una queja o solicitud compleja, muestra empatía y deriva el caso a un agente humano o al número de contacto.
        """;
    }
    
    private String agregarCierre(String respuesta) {
        if (respuesta == null || respuesta.trim().isEmpty()) {
            return respuesta;
        }

        if (respuesta.toLowerCase().contains("¿puedo ayudarte") || 
            respuesta.toLowerCase().contains("en qué más puedo ayudarte")) {
            return respuesta;
        }

        return respuesta + "\n\n¿En qué más puedo ayudarte hoy?";
    }
}