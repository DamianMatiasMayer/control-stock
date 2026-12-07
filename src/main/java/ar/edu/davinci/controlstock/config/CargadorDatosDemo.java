package ar.edu.davinci.controlstock.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import ar.edu.davinci.controlstock.entity.Rol;
import ar.edu.davinci.controlstock.entity.Usuario;
import ar.edu.davinci.controlstock.repository.CategoriaRepository;
import ar.edu.davinci.controlstock.repository.UsuarioRepository;

@Component
public class CargadorDatosDemo implements ApplicationRunner {

    private final CategoriaRepository categoriaRepository;
    private final DataSource dataSource;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean cargarDatosDemo;

    public CargadorDatosDemo(CategoriaRepository categoriaRepository,
                             DataSource dataSource,
                             UsuarioRepository usuarioRepository,
                             PasswordEncoder passwordEncoder,
                             @Value("${controlstock.datos-demo:true}") boolean cargarDatosDemo) {
        this.categoriaRepository = categoriaRepository;
        this.dataSource = dataSource;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.cargarDatosDemo = cargarDatosDemo;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Los datos de demostración se cargan solo si la base está vacía (la primera vez)
        if (cargarDatosDemo && categoriaRepository.count() == 0) {
            ResourceDatabasePopulator script = new ResourceDatabasePopulator(new ClassPathResource("datos-demo.sql"));
            script.setSqlScriptEncoding("UTF-8");
            script.execute(dataSource);
        }
        // Usuarios de demostración: la contraseña se guarda como hash BCrypt
        if (cargarDatosDemo && usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("admin", passwordEncoder.encode("admin123"), Rol.ADMIN));
            usuarioRepository.save(new Usuario("operador", passwordEncoder.encode("operador123"), Rol.OPERADOR));
        }
    }
}