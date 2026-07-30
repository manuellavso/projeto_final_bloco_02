package com.generation.farmacia.util;

import com.generation.farmacia.model.Usuario;
import com.generation.farmacia.model.UsuarioLogin;

public class TestBuilder {
	public static Usuario criarUsuario(Long id, String nome, String email, String senha, String cpf) {
		Usuario novoUsuario = new Usuario(); //Criar usuario para teste
		novoUsuario.setId(id);
		novoUsuario.setNome(nome);
		novoUsuario.setEmail(email);
		novoUsuario.setSenha(senha);
		novoUsuario.setFoto("-");
		novoUsuario.setCpf(cpf);
		return novoUsuario;
	}

	public static UsuarioLogin criarUsuarioLogin(String usuario, String senha) {
		UsuarioLogin usuarioLogin = new UsuarioLogin(); //Criar usuarioLogin para teste
		usuarioLogin.setEmail(usuario);
		usuarioLogin.setSenha(senha);
		return usuarioLogin;
	}
}