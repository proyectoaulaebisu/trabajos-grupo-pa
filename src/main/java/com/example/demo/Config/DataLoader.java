package com.example.demo.Config;

import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.CarritoProductoModel;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.UsuarioModel;
import com.example.demo.Model.CategoriaEnum;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Model.TipoUsuario;
import com.example.demo.Repository.CarritoProductoRepository;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Repository.ProductoRepository;
import com.example.demo.Repository.UsuarioRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner seedDB(ProductoRepository productoRepo,
            ClientesRepository clienteRepo,
            CarritoRepository carritoRepo,
            CarritoProductoRepository carritoProductoRepo,
            UsuarioRepository usuarioRepo) {
        return args -> {
            Faker faker = new Faker(new Locale("es", "ES"));
            Random random = new Random();


            for (int i = 1; i <= 50; i++) {
                UsuarioModel u = new UsuarioModel();
                u.setId(i);
                u.setNombre(faker.name().fullName());
                u.setFecha_nac(Date.valueOf(
                        LocalDate.of(1980 + random.nextInt(20), 1 + random.nextInt(12), 1 + random.nextInt(28))));
                u.setEmail(faker.internet().emailAddress());
                u.setContrasena("admin123");
                u.setUsrTipo(i % 2 == 0 ? TipoUsuario.Administrador : TipoUsuario.Asesor);
                usuarioRepo.save(u);
            }

            for (int i = 1; i <= 50; i++) {
                ClientesModel c = new ClientesModel();
                c.setId(i); // manual
                c.setNombre(faker.name().fullName());
                c.setFecha_nac(Date.valueOf(
                        LocalDate.of(1970 + random.nextInt(30), 1 + random.nextInt(12), 1 + random.nextInt(28))));
                c.setTelefono(faker.phoneNumber().phoneNumber());
                c.setEmail(faker.internet().emailAddress());
                String clave = UUID.randomUUID().toString();
                c.setContrasena(clave);
                c.setDireccion(faker.address().fullAddress());
                c.setSaldo(Math.round((20000 + random.nextDouble() * 900) * 100.0) / 100.0);
                c.setRol("cliente");

                CarritoModel carrito = new CarritoModel();
                carrito.setCostoCarrito(0.0f);
                carritoRepo.save(carrito);

                c.setCarrito(carrito);
                clienteRepo.save(c);

            }

            System.out.println("Vaina dificil");
        };
    }
}