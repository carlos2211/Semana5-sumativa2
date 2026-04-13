package com.duoc.recetas.recetas.config;

import com.duoc.recetas.recetas.model.Receta;
import com.duoc.recetas.recetas.repository.RecetaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;


@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RecetaRepository recetaRepo;

    @Override
    public void run(String... args) {
        if (recetaRepo.count() > 0) return; // Ya tiene datos, no insertar

        insertar("Pasta Carbonara", "Italiana", "Italia", "Media", 25,
            "Clásica pasta italiana cremosa con huevo, queso pecorino romano y guanciale.",
            "https://images.unsplash.com/photo-1612874742237-6526221588e3?w=600&q=80", true, "admin");

        insertar("Ceviche Peruano", "Peruana", "Perú", "Fácil", 30,
            "Refrescante ceviche con pescado fresco marinado en limón, cebolla morada y ají limo.",
            "https://images.unsplash.com/photo-1535399831218-d5bd36d1a6b3?q=80&w=600", true, "chef");

        insertar("Empanadas Chilenas", "Chilena", "Chile", "Media", 90,
            "Tradicionales empanadas chilenas de horno rellenas con pino de carne.",
            "https://images.unsplash.com/photo-1624128082323-beb6b8b508db?q=80&w=600", false, "maria");

        insertar("Sushi Salmon Roll", "Japonesa", "Japón", "Difícil", 60,
            "Delicioso rollo de sushi con salmón fresco, palta y queso crema.",
            "https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=600&q=80", true, "chef");

        insertar("Tacos al Pastor", "Mexicana", "México", "Media", 40,
            "Auténticos tacos al pastor con cerdo marinado en achiote, piña y cilantro.",
            "https://images.unsplash.com/photo-1565299585323-38d6b0865b47?w=600&q=80", false, "admin");

        insertar("Crème Brûlée", "Francesa", "Francia", "Difícil", 70,
            "Elegante postre francés con crema de vainilla y costra de caramelo.",
            "https://images.unsplash.com/photo-1676300184943-09b2a08319a3?q=80&w=600", true, "maria");

        insertar("Asado Argentino", "Argentina", "Argentina", "Media", 180,
            "Tradicional asado con cortes de vacuno y chorizos en parrilla de carbón.",
            "https://images.unsplash.com/photo-1544025162-d76694265947?q=80&w=600", true, "chef");

        insertar("Pad Thai", "Tailandesa", "Tailandia", "Media", 25,
            "Salteado tailandés de fideos de arroz con camarones, tofu y cacahuates.",
            "https://images.unsplash.com/photo-1559314809-0d155014e29e?q=80&w=600", false, "admin");

        System.out.println("✅ Datos iniciales de recetas insertados correctamente.");
    }

    private void insertar(String nombre, String tipo, String pais, String dificultad,
                          int tiempo, String desc, String imagen, boolean popular, String autor) {
        Receta r = new Receta();
        r.setNombre(nombre);
        r.setTipoCocina(tipo);
        r.setPaisOrigen(pais);
        r.setDificultad(dificultad);
        r.setTiempoCoccion(tiempo);
        r.setDescripcion(desc);
        r.setImagen(imagen);
        r.setPopular(popular);
        r.setCreadoPor(autor);
        recetaRepo.save(r);
    }
}
