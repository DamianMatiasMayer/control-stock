package ar.edu.davinci.controlstock.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import ar.edu.davinci.controlstock.repository.CategoriaRepository;

@Component
public class CargadorDatosDemo implements ApplicationRunner {

    private final CategoriaRepository categoriaRepository;
    private final DataSource dataSource;
    private final boolean cargarDatosDemo;

    public CargadorDatosDemo(CategoriaRepository categoriaRepository,
                             DataSource dataSource,
                             @Value("${controlstock.datos-demo:true}") boolean cargarDatosDemo) {
        this.categoriaRepository = categoriaRepository;
        this.dataSource = dataSource;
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
    }
}