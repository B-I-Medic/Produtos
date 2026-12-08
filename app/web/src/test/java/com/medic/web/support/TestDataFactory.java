package com.medic.web.support;

import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoResponseDTO;
import com.medic.web.dto.municipio.MunicipioResponseDTO;
import com.medic.web.dto.usuario.UsuarioResponseDTO;
import com.medic.web.model.auth.PasswordResetCodeModel;
import com.medic.web.model.municipio.MunicipioModel;
import com.medic.web.model.empresa.Viman;
import com.medic.web.model.config.estoque.EstoqueSegregadoCatalogoModel;
import com.medic.web.model.usuario.Role;
import com.medic.web.model.usuario.UsuarioModel;

import java.time.Instant;
import java.util.UUID;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static UsuarioModel usuarioModel() {

        var model = new UsuarioModel();
        model.setId(UUID.randomUUID());
        model.setNome("Teste");
        model.setEmail("teste@medic.com");
        model.setSenha("hash");
        model.setRole(Role.ADMIN);
        model.setAtivo(true);
        model.setPrimeiroAcesso(true);
        return model;
    }

    public static UsuarioResponseDTO usuarioResponseDTO() {

        var user = usuarioModel();
        return new UsuarioResponseDTO(user.getId(), user.getNome(), user.getEmail(), user.getRole(), user.getAtivo());
    }

    public static EstoqueSegregadoCatalogoModel estoqueSegregadoModel() {

        var model = new EstoqueSegregadoCatalogoModel();
        model.setId(UUID.randomUUID());
        model.setIdEmpresa(UUID.randomUUID());
        model.setCodSegregado(10);
        model.setCodIBGE("123");
        return model;
    }

    public static EstoqueSegregadoResponseDTO estoqueSegregadoResponseDTO() {

        var model = estoqueSegregadoModel();
        var empresa = new EstoqueSegregadoResponseDTO.Empresa(
                UUID.randomUUID(), "Empresa", Viman.UFX, "001");
        var municipio = new MunicipioResponseDTO(UUID.randomUUID(), "Cidade", "123", "SP");
        return new EstoqueSegregadoResponseDTO(
                model.getId(),
                model.getCodSegregado(),
                "Motivo",
                true,
                empresa,
                municipio, true, EstoqueSegregadoResponseDTO.Situacao.VINCULADO
        );
    }

    public static MunicipioModel municipioModel() {

        var model = new MunicipioModel();
        model.setId(UUID.randomUUID());
        model.setDescricao("Cidade");
        model.setCodIbge("123");
        model.setEstado("SP");
        return model;
    }

    public static MunicipioResponseDTO municipioResponseDTO() {

        var model = municipioModel();
        return new MunicipioResponseDTO(model.getId(), model.getDescricao(), model.getCodIbge(), model.getEstado());
    }

    public static PasswordResetCodeModel passwordResetCodeModel() {

        var model = new PasswordResetCodeModel();
        model.setId(UUID.randomUUID());
        model.setEmail("teste@medic.com");
        model.setCodigo("hash-code");
        model.setExpiraEm(Instant.now().plusSeconds(60));
        model.setUsado(false);
        return model;
    }
}
