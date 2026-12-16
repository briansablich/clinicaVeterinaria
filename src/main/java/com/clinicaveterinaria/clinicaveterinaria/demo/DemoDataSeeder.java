package com.clinicaveterinaria.clinicaveterinaria.demo;

import com.clinicaveterinaria.clinicaveterinaria.model.Duenio;
import com.clinicaveterinaria.clinicaveterinaria.model.Mascota;
import com.clinicaveterinaria.clinicaveterinaria.repository.IDuenioRepository;
import com.clinicaveterinaria.clinicaveterinaria.repository.IMascotaRepository;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga los datos ficticios de la demo al iniciar y los restablece periódicamente,
 * así cualquier cambio que hagan los visitantes se limpia solo.
 * Todos los datos son inventados: los teléfonos usan el prefijo ficticio 5555.
 */
@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final IDuenioRepository duenioRepo;
    private final IMascotaRepository mascotaRepo;

    public DemoDataSeeder(IDuenioRepository duenioRepo, IMascotaRepository mascotaRepo) {
        this.duenioRepo = duenioRepo;
        this.mascotaRepo = mascotaRepo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        reset();
    }

    @Scheduled(cron = "${app.demo.reset-cron}")
    @Transactional
    public void reset() {
        mascotaRepo.deleteAllInBatch();
        duenioRepo.deleteAllInBatch();
        seed();
        log.info("Datos de la demo restablecidos: {} dueños, {} mascotas", duenioRepo.count(), mascotaRepo.count());
    }

    private void seed() {
        List<Mascota> mascotas = new ArrayList<>();
        Duenio d1 = duenioRepo.save(new Duenio("31458207", "Lucía", "Fernández", "11 5555-0107"));
        mascotas.add(new Mascota("Luna", "Perro", "Golden Retriever", "Dorado", d1));
        mascotas.add(new Mascota("Michi", "Gato", "Europeo de pelo corto", "Atigrado gris", d1));
        Duenio d2 = duenioRepo.save(new Duenio("28903614", "Martín", "Gómez", "11 5555-0114"));
        mascotas.add(new Mascota("Rocco", "Perro", "Bulldog Francés", "Atigrado", d2));
        Duenio d3 = duenioRepo.save(new Duenio("35120489", "Valentina", "Rodríguez", "11 5555-0121"));
        mascotas.add(new Mascota("Simón", "Gato", "Siamés", "Crema con puntas marrones", d3));
        mascotas.add(new Mascota("Olivia", "Gato", "Persa", "Blanco", d3));
        mascotas.add(new Mascota("Copito", "Conejo", "Cabeza de León", "Blanco", d3));
        Duenio d4 = duenioRepo.save(new Duenio("26774031", "Diego", "Pereyra", "11 5555-0128"));
        mascotas.add(new Mascota("Toby", "Perro", "Beagle", "Tricolor", d4));
        Duenio d5 = duenioRepo.save(new Duenio("38652917", "Camila", "Sosa", "11 5555-0135"));
        mascotas.add(new Mascota("Mora", "Perro", "Mestizo", "Negro con pecho blanco", d5));
        mascotas.add(new Mascota("Pipa", "Ave", "Cotorra Argentina", "Verde", d5));
        Duenio d6 = duenioRepo.save(new Duenio("30217845", "Federico", "Álvarez", "11 5555-0142"));
        mascotas.add(new Mascota("Thor", "Perro", "Ovejero Alemán", "Negro y fuego", d6));
        Duenio d7 = duenioRepo.save(new Duenio("33809156", "Florencia", "Romero", "11 5555-0149"));
        mascotas.add(new Mascota("Nala", "Gato", "Maine Coon", "Marrón atigrado", d7));
        mascotas.add(new Mascota("Milo", "Perro", "Caniche Toy", "Damasco", d7));
        Duenio d8 = duenioRepo.save(new Duenio("24561398", "Jorge", "Benítez", "11 5555-0156"));
        mascotas.add(new Mascota("Negro", "Perro", "Labrador Retriever", "Negro", d8));
        Duenio d9 = duenioRepo.save(new Duenio("40135672", "Sofía", "Medina", "11 5555-0163"));
        mascotas.add(new Mascota("Kiwi", "Ave", "Agapornis", "Verde y naranja", d9));
        mascotas.add(new Mascota("Lola", "Gato", "Europeo de pelo corto", "Calicó", d9));
        Duenio d10 = duenioRepo.save(new Duenio("29478320", "Pablo", "Herrera", "11 5555-0170"));
        mascotas.add(new Mascota("Bruno", "Perro", "Boxer", "Atigrado", d10));
        mascotas.add(new Mascota("Canela", "Perro", "Mestizo", "Marrón claro", d10));
        Duenio d11 = duenioRepo.save(new Duenio("36294018", "Agustina", "Castro", "11 5555-0177"));
        mascotas.add(new Mascota("Frida", "Gato", "Bengalí", "Dorado moteado", d11));
        Duenio d12 = duenioRepo.save(new Duenio("27185943", "Ricardo", "Suárez", "11 5555-0184"));
        mascotas.add(new Mascota("Pancho", "Perro", "Dachshund", "Marrón", d12));
        mascotas.add(new Mascota("Chispa", "Hámster", "Sirio", "Dorado", d12));
        Duenio d13 = duenioRepo.save(new Duenio("39560271", "Micaela", "Ruiz", "11 5555-0191"));
        mascotas.add(new Mascota("Coco", "Perro", "Shih Tzu", "Blanco y marrón", d13));
        mascotas.add(new Mascota("Oreo", "Conejo", "Holland Lop", "Blanco y negro", d13));
        Duenio d14 = duenioRepo.save(new Duenio("32047586", "Gonzalo", "Acosta", "11 5555-0198"));
        mascotas.add(new Mascota("Rayo", "Perro", "Border Collie", "Negro y blanco", d14));
        mascotas.add(new Mascota("Tom", "Gato", "Europeo de pelo corto", "Naranja", d14));
        Duenio d15 = duenioRepo.save(new Duenio("25903187", "Silvia", "Navarro", "11 5555-0205"));
        mascotas.add(new Mascota("Manchita", "Gato", "Mestizo", "Blanco y negro", d15));
        mascotas.add(new Mascota("Pepe", "Ave", "Canario", "Amarillo", d15));
        mascotas.add(new Mascota("Duque", "Perro", "Cocker Spaniel", "Dorado", d15));
        mascotaRepo.saveAll(mascotas);
    }
}
