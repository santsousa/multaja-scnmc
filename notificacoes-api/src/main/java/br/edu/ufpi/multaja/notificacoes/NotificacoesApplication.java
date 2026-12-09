package br.edu.ufpi.multaja.notificacoes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class NotificacoesApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificacoesApplication.class, args);
    }
}
