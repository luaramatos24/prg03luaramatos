package br.com.ifba.usuario.controller;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class UsuarioControllerFactory {

    private static final ApplicationContext CONTEXT =
            new AnnotationConfigApplicationContext(
                    br.com.ifba.prg03luaramatos2.SpringConfig.class
            );

    public static IUsuarioController criar() {
        return CONTEXT.getBean(UsuarioController.class);
    }
}