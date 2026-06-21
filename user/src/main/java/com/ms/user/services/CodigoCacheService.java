package com.ms.user.services;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CodigoCacheService {

    // Armazena email -> [codigo, momento de criacao]
    private final Map<String, CodigoEntry> cache = new ConcurrentHashMap<>();

    private static final long EXPIRACAO_MINUTOS = 5;

    public void armazenar(String email, String codigo) {
        cache.put(email, new CodigoEntry(codigo, LocalDateTime.now()));
    }

    public boolean validar(String email, String codigo) {
        CodigoEntry entry = cache.get(email);
        if (entry == null) return false;
        if (entry.criadoEm().isBefore(LocalDateTime.now().minusMinutes(EXPIRACAO_MINUTOS))) {
            cache.remove(email);
            return false;
        }
        return entry.codigo().equals(codigo);
    }

    public void remover(String email) {
        cache.remove(email);
    }

    // Limpa entradas expiradas a cada 5 minutos
    @Scheduled(fixedDelay = 300000)
    public void limparExpirados() {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(EXPIRACAO_MINUTOS);
        cache.entrySet().removeIf(e -> e.getValue().criadoEm().isBefore(limite));
    }

    private record CodigoEntry(String codigo, LocalDateTime criadoEm) {}
}
