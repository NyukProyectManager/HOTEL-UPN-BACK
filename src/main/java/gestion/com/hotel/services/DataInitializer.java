package gestion.com.hotel.services;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import gestion.com.hotel.repository.CategoriaRepository;
import gestion.com.hotel.repository.HotelRepository;
import gestion.com.hotel.repository.HabitacionRepository;
import gestion.com.hotel.entitys.Categoria;
import gestion.com.hotel.entitys.Hotel;
import gestion.com.hotel.entitys.Habitacion;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private HabitacionRepository habitacionRepository;

    @Override
    public void run(String... args) throws Exception {
        if (categoriaRepository.count() == 0) {
            Categoria c1 = new Categoria();
            c1.setNombre("Habitación Simple");
            c1.setSlug("simple");
            c1.setDescripcion("Habitación cómoda con cama individual, ideal para viajeros solos.");
            c1.setTarifaBase(45.0);
            c1.setCapacidad(1);
            c1.setImagenUrl("https://images.unsplash.com/photo-1598928506311-c55ded91a20c?auto=format&fit=crop&w=600&q=80");
            c1.setActivo(true);
            c1 = categoriaRepository.save(c1);

            Categoria c2 = new Categoria();
            c2.setNombre("Habitación Doble");
            c2.setSlug("doble");
            c2.setDescripcion("Espaciosa habitación con dos camas individuales o una de matrimonio.");
            c2.setTarifaBase(75.0);
            c2.setCapacidad(2);
            c2.setImagenUrl("https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=600&q=80");
            c2.setActivo(true);
            c2 = categoriaRepository.save(c2);

            Categoria c3 = new Categoria();
            c3.setNombre("Suite Presidencial");
            c3.setSlug("suite-presidencial");
            c3.setDescripcion("Lujosa suite con vistas panorámicas, jacuzzi y sala de estar.");
            c3.setTarifaBase(180.0);
            c3.setCapacidad(4);
            c3.setImagenUrl("https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=600&q=80");
            c3.setActivo(true);
            c3 = categoriaRepository.save(c3);

            if (hotelRepository.count() == 0) {
                Hotel h1 = new Hotel();
                h1.setNombre("Hotel Miramar");
                h1.setSlug("hotel-miramar");
                h1.setDescripcionBreve("Hermoso hotel frente al mar.");
                h1.setDescripcion("Ubicado en la costa dorada, Miramar ofrece el mejor confort con vistas inigualables del océano y atardeceres espectaculares.");
                h1.setDireccion("Av. Costanera 456");
                h1.setCiudad("Lima");
                h1.setTelefono("+51 1 234 5678");
                h1.setCorreo("contacto@hotelmiramar.com");
                h1.setImagenUrl("https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=600&q=80");
                h1.setActivo(true);
                h1 = hotelRepository.save(h1);

                Hotel h2 = new Hotel();
                h2.setNombre("Grand Plaza Hotel");
                h2.setSlug("grand-plaza-hotel");
                h2.setDescripcionBreve("Lujo en el centro de la ciudad.");
                h2.setDescripcion("El Grand Plaza se encuentra en el centro histórico y comercial, perfecto para viajes de negocios o turismo urbano de alto nivel.");
                h2.setDireccion("Calle Central 101");
                h2.setCiudad("Trujillo");
                h2.setTelefono("+51 44 987 654");
                h2.setCorreo("reservas@grandplazahotel.com");
                h2.setImagenUrl("https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?auto=format&fit=crop&w=600&q=80");
                h2.setActivo(true);
                h2 = hotelRepository.save(h2);

                // Habitaciones para Miramar
                Habitacion hab1 = new Habitacion();
                hab1.setHotel(h1);
                hab1.setCategoria(c1);
                hab1.setNumero("101");
                hab1.setPiso(1);
                hab1.setEstado("Disponible");
                habitacionRepository.save(hab1);

                Habitacion hab2 = new Habitacion();
                hab2.setHotel(h1);
                hab2.setCategoria(c2);
                hab2.setNumero("102");
                hab2.setPiso(1);
                hab2.setEstado("Disponible");
                habitacionRepository.save(hab2);

                Habitacion hab3 = new Habitacion();
                hab3.setHotel(h1);
                hab3.setCategoria(c3);
                hab3.setNumero("201");
                hab3.setPiso(2);
                hab3.setEstado("Disponible");
                habitacionRepository.save(hab3);

                // Habitaciones para Grand Plaza
                Habitacion hab4 = new Habitacion();
                hab4.setHotel(h2);
                hab4.setCategoria(c1);
                hab4.setNumero("301");
                hab4.setPiso(3);
                hab4.setEstado("Disponible");
                habitacionRepository.save(hab4);

                Habitacion hab5 = new Habitacion();
                hab5.setHotel(h2);
                hab5.setCategoria(c2);
                hab5.setNumero("302");
                hab5.setPiso(3);
                hab5.setEstado("Disponible");
                habitacionRepository.save(hab5);
            }
        }
    }
}
