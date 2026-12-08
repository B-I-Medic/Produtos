package com.medic.etl.service.forecast;

import java.util.UUID;

public record DisparoCarga(String tipo, UUID usuario, UUID solicitacao) {
    private static final ThreadLocal<DisparoCarga> CONTEXTO = new ThreadLocal<>();
    static DisparoCarga atual() { return CONTEXTO.get(); }
    public static void definir(String tipo, UUID usuario, UUID solicitacao) { CONTEXTO.set(new DisparoCarga(tipo, usuario, solicitacao)); }
    public static void limpar() { CONTEXTO.remove(); }
}
