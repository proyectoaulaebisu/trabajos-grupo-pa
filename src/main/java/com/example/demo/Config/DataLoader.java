package com.example.demo.Config;

import com.example.demo.Model.*;
import com.example.demo.Repository.*;
import com.github.javafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    private final ClientesRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CarritoRepository carritoRepository;
    private final CarritoProductoRepository carritoProductoRepository;
    private final PasswordEncoder passwordEncoder;

    private final Faker faker = new Faker(new Locale.Builder().setLanguage("es").setRegion("CO").build());
    private final Random random = new Random();

    public DataLoader(ClientesRepository clienteRepository, ProductoRepository productoRepository,
            VentaRepository ventaRepository, UsuarioRepository usuarioRepository, CarritoRepository carritoRepository,
            CarritoProductoRepository carritoProductoRepository, PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
        this.carritoRepository = carritoRepository;
        this.carritoProductoRepository = carritoProductoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {

        if (clienteRepository.count() == 0) {
            logger.info("Base de datos vacía. Poblando con datos de prueba...");

            // Generar 50 productos de prueba (antes era 0 - BUG CRÍTICO)
            List<ProductoModel> productosGuardados = generarProductos(50);

            // Generar 10 clientes con carritos
            List<ClientesModel> clientesGuardados = generarClientesYCarritos(10);

            generarCarritosConProductos(clientesGuardados, productosGuardados);
            generarVentasYDetalles(5, clientesGuardados, productosGuardados);
            generarUsuarios(10);

            logger.info("¡Población de datos finalizada!");
            System.out.println("✓ Base de datos poblada con datos de prueba");
        } else {
            logger.info("La base de datos ya contiene datos. No se requiere población.");
            System.out.println("✓ Base de datos ya existe - omitiendo carga de datos");
        }
    }

    private List<ProductoModel> generarProductos(int cantidad) {
        List<ProductoModel> productos = new ArrayList<>();
        String[] colores = { "Rojo", "Azul", "Verde", "Negro", "Blanco", "Gris", "Rosa" };
        String[] caracteristicas = { "con Estampado Floral", "con Volantes", "Bordado", "de Corte Clásico" };

        for (int i = 0; i < cantidad; i++) {
            ProductoModel producto = new ProductoModel();
            CategoriaEnum categoria = CategoriaEnum.values()[random.nextInt(CategoriaEnum.values().length)];
            producto.setCategoria(categoria);

            String nombreBase = "";
            switch (categoria) {
                case Vestidos:
                    nombreBase = "Vestido";
                    break;
                case Blusas:
                    nombreBase = "Blusa";
                    break;
                case Faldas:
                    nombreBase = "Falda";
                    break;
                case Pantalones:
                    nombreBase = "Pantalón";
                    break;
                case Calzado:
                    nombreBase = "Zapatillas";
                    break;
            }

            producto.setNombre(String.format("%s %s %s", nombreBase, colores[random.nextInt(colores.length)],
                    caracteristicas[random.nextInt(caracteristicas.length)]));
            producto.setPrecio((double) faker.number().numberBetween(50000, 400000));
            producto.setImagenUrl("https://example.com/images/prod_" + i + ".jpg");

            ProductoModel productoGuardado = productoRepository.save(producto);

            if (categoria == CategoriaEnum.Calzado) {
                for (int tallaCalzado : new int[] { 35, 36, 37, 38, 39, 40, 41, 42 }) {
                    productoGuardado.agregarTallaCalzado(tallaCalzado, random.nextInt(100));
                }
            } else {
                for (TallaEnum tallaRopa : new TallaEnum[] { TallaEnum.XS, TallaEnum.S, TallaEnum.M, TallaEnum.L,
                        TallaEnum.XL }) {
                    productoGuardado.agregarTallaCantidad(tallaRopa, random.nextInt(100));
                }
            }
            productos.add(productoRepository.save(productoGuardado));
        }
        logger.info("{} productos generados exitosamente", cantidad);
        return productos;
    }

    private List<ClientesModel> generarClientesYCarritos(int cantidad) {
        List<ClientesModel> clientes = new ArrayList<>();
        LocalDate fechaRegistro = LocalDate.of(2023, 1, 1);

        for (int i = 0; i < cantidad; i++) {
            if (i % 50 == 0 && i > 0) {
                fechaRegistro = fechaRegistro.plusDays(1);
            }

            ClientesModel cliente = new ClientesModel();
            cliente.setNombre(faker.name().fullName());
            cliente.setEmail(faker.internet().emailAddress());
            cliente.setDireccion(faker.address().fullAddress());
            cliente.setTelefono(faker.phoneNumber().cellPhone());
            cliente.setDocumento(faker.idNumber().ssnValid());
            cliente.setContrasena_enc(passwordEncoder.encode("cliente123"));
            cliente.setRol("Cliente");
            cliente.setSaldo(faker.number().randomDouble(2, 0, 300000));

            java.util.Date fechaNacUtil = faker.date().birthday(18, 75);
            cliente.setFecha_nac(new java.sql.Date(fechaNacUtil.getTime()));

            CarritoModel carrito = new CarritoModel();
            carrito.setCostoCarrito(0.0f);
            cliente.setCarrito(carrito);

            clientes.add(cliente);
        }
        List<ClientesModel> clientesGuardados = clienteRepository.saveAll(clientes);
        System.out.println(cantidad + " clientes y carritos generados.");
        return clientesGuardados;
    }

    private void generarCarritosConProductos(List<ClientesModel> clientes, List<ProductoModel> productos) {
        List<CarritoProductoModel> itemsCarrito = new ArrayList<>();
        List<CarritoModel> carritosAActualizar = new ArrayList<>();

        int cantidadAPoblar = (int) (clientes.size() * 0.7);

        for (int i = 0; i < cantidadAPoblar; i++) {
            ClientesModel cliente = clientes.get(i);
            CarritoModel carrito = cliente.getCarrito();
            float costoTotal = 0.0f;

            int numItems = random.nextInt(4) + 1;
            for (int j = 0; j < numItems; j++) {
                ProductoModel producto = productos.get(random.nextInt(productos.size()));
                ProductoTallaModel tallaInfo = new ArrayList<>(producto.getTallasCantidades()).get(0);

                CarritoProductoModel item = new CarritoProductoModel();
                item.setCarrito(carrito);
                item.setProducto(producto);
                item.setCantidad(random.nextInt(2) + 1);

                if (producto.getCategoria() == CategoriaEnum.Calzado) {
                    item.setTalla(TallaEnum.Na);
                    item.setTallaCalzado(tallaInfo.getTallaCalzado());
                } else {
                    item.setTalla(tallaInfo.getTalla());
                    item.setTallaCalzado(0);
                }

                costoTotal += item.getCantidad() * producto.getPrecio();
                itemsCarrito.add(item);
            }
            carrito.setCostoCarrito(costoTotal);
            carritosAActualizar.add(carrito);
        }

        carritoProductoRepository.saveAll(itemsCarrito);
        carritoRepository.saveAll(carritosAActualizar);
        System.out.println(itemsCarrito.size() + " productos añadidos a carritos.");
    }

    private void generarVentasYDetalles(int cantidad, List<ClientesModel> clientes, List<ProductoModel> productos) {
        List<VentaModel> ventas = new ArrayList<>();
        LocalDate fechaBaseVenta = LocalDate.of(2023, 6, 1);

        for (int i = 0; i < cantidad; i++) {
            VentaModel venta = new VentaModel();
            ClientesModel cliente = clientes.get(random.nextInt(clientes.size()));

            LocalDateTime fechaCreacion = fechaBaseVenta.plusDays(i / 100).atTime(random.nextInt(14) + 8,
                    random.nextInt(60));
            venta.setFechaCreacion(fechaCreacion);

            EstadoVentaEnum estado = EstadoVentaEnum.values()[random.nextInt(EstadoVentaEnum.values().length)];
            venta.setEstado(estado);
            venta.setCliente(cliente);

            if (estado != EstadoVentaEnum.PENDIENTE && estado != EstadoVentaEnum.CANCELADO) {
                venta.setFechaEnvio(fechaCreacion.plusHours(random.nextInt(48) + 1));
                if (estado == EstadoVentaEnum.ENTREGADO) {
                    venta.setFechaEntregaReal(venta.getFechaEnvio().plusDays(random.nextInt(5) + 1));
                }
            }

            double totalVenta = 0.0;
            List<DetalleVentaModel> detalles = new ArrayList<>();
            int numItems = random.nextInt(5) + 1;
            for (int j = 0; j < numItems; j++) {
                DetalleVentaModel detalle = new DetalleVentaModel();
                ProductoModel producto = productos.get(random.nextInt(productos.size()));
                ProductoTallaModel tallaInfo = new ArrayList<>(producto.getTallasCantidades()).get(0);

                detalle.setProducto(producto);
                detalle.setCantidad(random.nextInt(3) + 1);
                detalle.setSubtotal(detalle.getCantidad() * producto.getPrecio());

                if (producto.getCategoria() == CategoriaEnum.Calzado) {
                    detalle.setTalla(TallaEnum.Na);
                    detalle.setTallaCalzado(tallaInfo.getTallaCalzado());
                } else {
                    detalle.setTalla(tallaInfo.getTalla());
                    detalle.setTallaCalzado(0);
                }

                totalVenta += detalle.getSubtotal();
                detalle.setVenta(venta);
                detalles.add(detalle);
            }

            venta.setTotal(totalVenta);
            venta.setDetalles(detalles);
            ventas.add(venta);
        }

        ventaRepository.saveAll(ventas);
        System.out.println(cantidad + " ventas generadas.");
    }

    private void generarUsuarios(int cantidad) {
        List<UsuarioModel> usuarios = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            UsuarioModel usuario = new UsuarioModel();
            usuario.setId(faker.number().randomNumber(8, true));
            usuario.setNombre(faker.name().fullName());
            usuario.setEmail(faker.internet().emailAddress());
            usuario.setTelefono(faker.phoneNumber().cellPhone());

            String rol = i % 2 == 0 ? "Administrador" : "Asesor";
            String contraseña = rol.equals("Administrador") ? "admin123" : "asesor123";
            usuario.setContrasena_enc(passwordEncoder.encode(contraseña));
            usuario.setUsrTipo(rol);

            java.util.Date fechaNacUtil = faker.date().birthday(20, 60);
            usuario.setFecha_nac(new java.sql.Date(fechaNacUtil.getTime()));
            usuarios.add(usuario);
        }
        usuarioRepository.saveAll(usuarios);
        System.out.println(cantidad + " usuarios del sistema generados.");
    }
}

// ...