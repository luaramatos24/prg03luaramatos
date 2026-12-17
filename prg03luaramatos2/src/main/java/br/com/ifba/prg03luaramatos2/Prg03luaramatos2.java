package br.com.ifba.prg03luaramatos2;

import org.flywaydb.core.Flyway;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Prg03luaramatos2 {

    public static void main(String[] args) {

        Flyway flyway = Flyway.configure()
                .dataSource(
                        System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/gestao_financeira_teste"),
                        System.getenv().getOrDefault("DB_USER", "root"),
                        System.getenv("DB_PASSWORD")
                )
                .load();

        flyway.migrate();

        log.info("Migrations executadas com sucesso!");
    }
}