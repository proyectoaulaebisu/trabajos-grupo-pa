package com.example.demo.Config;

import com.github.javafaker.Faker;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Model.EstadoVentaEnum;
import com.example.demo.Model.UsuarioModel;
import com.example.demo.Model.VentaModel;
import com.example.demo.Repository.CarritoProductoRepository;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Repository.ProductoRepository;
import com.example.demo.Repository.UsuarioRepository;
import com.example.demo.Repository.VentaRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;


@Configuration
public class DataLoader {

    @Autowired
    ClientesRepository clienterepo;

    @Autowired
    VentaRepository ventaRepo;

    @Bean
    CommandLineRunner seedDB(
            ProductoRepository productoRepo,
            ClientesRepository clienteRepo,
            CarritoRepository carritoRepo,
            CarritoProductoRepository carritoProductoRepo,
            UsuarioRepository usuarioRepo,
            PasswordEncoder passwordEncoder) {
        
        List <String> estados = new ArrayList<>() {{
                    add("PENDIENTE");
                    add("ENVIADO");
                    add("ENTREGADO");
                    add("DEVUELTO");
                    add("CANCELADO");
                }};
                

        

        return args -> {
            Faker faker = new Faker(new Locale("es", "ES"));
            Random random = new Random();
            
            // GENERAR VENTAS EN EL REPO
            for(int i = 0; i < 100; i++){
                try{
                VentaModel venta = new VentaModel();

                //COLOCAR UN ESTADO A LA VENTA
                EstadoVentaEnum estado = EstadoVentaEnum.valueOf(estados.get(random.nextInt(5)));
                venta.setEstado(estado);

                //COLOCAR FECHAS A LA VENTA DEPENDIENDO DE SU ESTADO 
                if (estado.equals(EstadoVentaEnum.ENTREGADO) || estado.equals(EstadoVentaEnum.DEVUELTO)) {
                    LocalDateTime fecha_creacion = generador();
                    venta.setFechaCreacion(fecha_creacion);

                    LocalDateTime fecha_envio = fecha_creacion.plusDays(random.nextInt(2));
                    venta.setFechaEnvio(fecha_envio);
                
                    LocalDateTime fecha_estimada = fecha_envio.plusDays(2);
                    venta.setFechaEntregaEstimada(fecha_estimada);
                
                    LocalDateTime fecha_entrega = fecha_estimada.plusDays(random.nextInt(2));
                    venta.setFechaEntregaReal(fecha_entrega);

                } else if (estado.equals(EstadoVentaEnum.CANCELADO)){
                    LocalDateTime fecha_creacion = generador();
                    venta.setFechaCreacion(fecha_creacion);

                    LocalDateTime fecha_envio = fecha_creacion.plusDays(random.nextInt(2));
                    venta.setFechaEnvio(fecha_envio);

                } else if (estado.equals(EstadoVentaEnum.ENVIADO)){
                    LocalDateTime fecha_creacion = generador();
                    venta.setFechaCreacion(fecha_creacion);

                    LocalDateTime fecha_envio = fecha_creacion.plusDays(random.nextInt(2));
                    venta.setFechaEnvio(fecha_envio);
                
                    LocalDateTime fecha_estimada = fecha_envio.plusDays(2);
                    venta.setFechaEntregaEstimada(fecha_estimada);
                    }
                else if (estado.equals(EstadoVentaEnum.PENDIENTE)){
                    LocalDateTime fecha_creacion = generador();
                    venta.setFechaCreacion(fecha_creacion);
                }

            //COLOCANDO UN TOTAL
            venta.setTotal(Double.valueOf((random.nextInt(450000))));

            //COLOCANDOLE UN CLIENTE
            ClientesModel cliente = null;
            while (cliente == null) {
                long id = random.nextLong(100) + 1;
                cliente = clienterepo.findById(id).orElse(null);
            }

            venta.setCliente(cliente);

            ventaRepo.save(venta);
            } catch (Exception e){
                System.out.println("ESTE ES EL ERROR: " + e);
            }
            }
            // 🔹 Generar CLIENTES
            for (int i = 1; i <= 10; i++) {
                ClientesModel cliente = new ClientesModel();

                cliente.setNombre(faker.name().fullName());
                cliente.setFecha_nac(Date.valueOf(
                        LocalDate.of(1970 + random.nextInt(30),
                                1 + random.nextInt(12),
                                1 + random.nextInt(28))));
                cliente.setDocumento(faker.number().digits(10));
                cliente.setTelefono(faker.phoneNumber().phoneNumber());
                cliente.setEmail(faker.internet().emailAddress());
                cliente.setDireccion(faker.address().fullAddress());
                cliente.setRol("Cliente");
                cliente.setDocumento(String.valueOf(i));

                String clave = "Cliente" + i;
                cliente.setContrasena(clave);
                cliente.setContrasena_enc(passwordEncoder.encode(clave));
                cliente.setSaldo(30000 + (3000000 - 30000) * random.nextDouble());

                // Crear carrito vacío para el cliente
                CarritoModel carrito = new CarritoModel();
                carrito.setCostoCarrito(0.0f);
                carritoRepo.save(carrito);

                clienteRepo.save(cliente);
            }

            // 🔹 Generar USUARIOS ADMINISTRADORES
            for (int i = 1; i <= 5; i++) {
                UsuarioModel admin = new UsuarioModel();
                admin.setId(100 + i);
                admin.setNombre("Administrador " + i);
                admin.setFecha_nac(Date.valueOf(
                        LocalDate.of(1980 + random.nextInt(20),
                                1 + random.nextInt(12),
                                1 + random.nextInt(28))));
                admin.setTelefono(faker.phoneNumber().phoneNumber());
                admin.setEmail("admin" + i + "@empresa.com");
                admin.setUsrTipo("Administrador");
                String password = "admin" + i;
                admin.setContrasena(password);
                admin.setContrasena_enc(passwordEncoder.encode(password));
                usuarioRepo.save(admin);
            }

            // 🔹 Generar USUARIOS ASESORES
            for (int i = 1; i <= 5; i++) {
                UsuarioModel asesor = new UsuarioModel();
                asesor.setId(200 + i);
                asesor.setNombre("Asesor " + i);
                asesor.setFecha_nac(Date.valueOf(
                        LocalDate.of(1980 + random.nextInt(20),
                                1 + random.nextInt(12),
                                1 + random.nextInt(28))));
                asesor.setTelefono(faker.phoneNumber().phoneNumber());
                asesor.setEmail("asesor" + i + "@empresa.com");
                asesor.setUsrTipo("Asesor");
                String password = "asesor" + i;
                asesor.setContrasena(password);
                asesor.setContrasena_enc(passwordEncoder.encode(password));
                usuarioRepo.save(asesor);
            }

            System.out.println("✅ Datos generados correctamente: Clientes, Administradores y Asesores.");
        };
    }
    private LocalDateTime generador(){
                Random random = new Random();
                LocalDateTime generado = LocalDateTime.of(
                        LocalDate.of(2025, random.nextInt(12), random.nextInt(28)),
                        LocalTime.of(random.nextInt(24), random.nextInt(59), random.nextInt(59)));
                    return generado;
            }
}
