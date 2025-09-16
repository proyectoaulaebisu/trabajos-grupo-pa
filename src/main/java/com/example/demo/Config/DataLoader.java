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
            Faker faker = new Faker(Locale.of("es", "ES"));
            Random random = new Random();

            for (int i = 0; i < 500; i++) {
                ProductoModel p = new ProductoModel();
                p.setNombre(faker.commerce().productName());
                p.setCantidad(random.nextInt(100) + 1);
                p.setPrecio(Math.round((10 + random.nextDouble() * 400) * 100.0) / 100.0);
                p.setTalla(TallaEnum.values()[random.nextInt(TallaEnum.values().length)]);
                p.setCategoria(CategoriaEnum.values()[random.nextInt(CategoriaEnum.values().length)]);
                p.setImagenUrl("https://picsum.photos/200?" + i);
                productoRepo.save(p);
            }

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

            var allProducts = productoRepo.findAll();

            for (int i = 1; i <= 5000; i++) {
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
                c.setSaldo(Math.round((100 + random.nextDouble() * 900) * 100.0) / 100.0);
                c.setRol("USER");

                CarritoModel carrito = new CarritoModel();
                carrito.setCostoCarrito(0.0f);
                carritoRepo.save(carrito);

                c.setCarrito(carrito);
                clienteRepo.save(c);

                for (int j = 0; j < 4; j++) {
                    var producto = allProducts.get(random.nextInt(allProducts.size()));
                    CarritoProductoModel cp = new CarritoProductoModel();
                    cp.setCarrito(carrito);
                    cp.setProducto(producto);
                    cp.setCantidad(random.nextInt(3) + 1);
                    carritoProductoRepo.save(cp);
                }
            }

            System.out.println("Vaina dificil");
        };
    }
}