package br.com.ifba.prg03luaramatos2;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@ComponentScan(basePackages = {
    "br.com.ifba",
    "infrastructure"
})
@EnableJpaRepositories(basePackages = {
    "br.com.ifba.usuario.repository",
    "br.com.ifba.transacao.repository"
})
public class SpringConfig {
}