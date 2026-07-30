package com.generation.farmacia.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.generation.farmacia.model.Usuario;
import com.generation.farmacia.repository.UsuarioRepository;
import com.generation.farmacia.service.UsuarioService;
import com.generation.farmacia.util.JwtHelper;
import com.generation.farmacia.util.TestBuilder;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate //Habilitar o RestTemplate
@TestInstance(TestInstance.Lifecycle.PER_CLASS) 
@TestMethodOrder(MethodOrderer.DisplayName.class) 
public class UsuarioControllerTest {

	//Injeções de dependências
	@Autowired
	private TestRestTemplate testRestTemplate;
	
	@Autowired
	private UsuarioService usuarioService;
	
	@Autowired
	private UsuarioRepository usuarioRepository;
	
	private static final String BASE_URL = "/usuarios";
	private static final String USUARIO = "root@root.com";
	private static final String SENHA = "rootroot";
	private static final String CPF = "000.111.222-33";

	
	@BeforeAll 
	void inicio() {
		usuarioRepository.deleteAll();
		usuarioService.cadastrarUsuario(TestBuilder.criarUsuario(null, "Root", USUARIO, SENHA, CPF));
	}
	
	//TESTE 1: CADASTRAR
	@Test
	@DisplayName("01 - Deve cadastrar um novo usuário com sucesso")
	void deveCadastrarUsuario() {
		// GIVEN - prepare the test scenario
		Usuario usuario = TestBuilder.criarUsuario(null, "Maria Ap", "maria@gmail.com.br", "maria1234", "111.222.333-44");
		
				
		// WHEN - execute the principal action
		HttpEntity<Usuario> corpoRequisicao = new HttpEntity<Usuario>(usuario);
		
		//Send the requisition
		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(BASE_URL + "/cadastrar", HttpMethod.POST, corpoRequisicao, Usuario.class);
		
		
		//THEN - check the results
		assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
		assertNotNull(resposta.getBody()); 
	}
	
		
	
	//TESTE 2: NÃO-CADASTRAR
	@Test
	@DisplayName("02 - Não deve cadastrar usuário duplicado")
	void naoDeveCadastrarUsuarioDuplicado() {
		// GIVEN
		Usuario usuario = TestBuilder.criarUsuario(null, "Manuella Oliveira", "manu@gmail.com.br", "manu1234", "111.222.333-44");
				
		usuarioService.cadastrarUsuario(usuario);
						
		// WHEN
		HttpEntity<Usuario> corpoRequisicao = new HttpEntity<>(usuario);
				
		ResponseEntity<String> resposta = testRestTemplate.exchange(BASE_URL + "/cadastrar", HttpMethod.POST, corpoRequisicao, String.class);
				
		//THEN
		assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode()); //400
		assertNotNull(resposta.getBody()); 
		}
	
	
	
	//TESTE 3: LISTAR TUDO
	@Test
	@DisplayName("03 - Deve listar todos os usuários")
	void deveListarTodosUsuarios() {
		// GIVEN
		usuarioService.cadastrarUsuario(TestBuilder.criarUsuario(null, "Joao P", "joao@gmail.com.br", "joao1234", "111.222.333-44"));
		usuarioService.cadastrarUsuario(TestBuilder.criarUsuario(null, "Rafael", "rafa@gmail.com.br", "rafa1234", "111.222.333-44"));
	
		
		// WHEN
		String token = JwtHelper.obterToken(testRestTemplate, USUARIO, SENHA);
			
		//Heather requisition
		HttpEntity<Void> cabeçalhoRequisicao = JwtHelper.criarRequisicaoComToken(token);
				
		//Send the requisition
		ResponseEntity<Usuario[]> resposta = testRestTemplate.exchange(BASE_URL + "/all", HttpMethod.GET, cabeçalhoRequisicao, Usuario[].class);
				
			
		//THEN
		assertEquals(HttpStatus.OK, resposta.getStatusCode()); //200
		assertNotNull(resposta.getBody()); 
		}
	
	
	//TESTE 4: ATUALIZAR DADOS
	@Test
	@DisplayName("04 - Deve atualizar os dados do usuário com sucesso")
	void deveAtualizarUsuario() {
		// GIVEN
		Usuario usuario = TestBuilder.criarUsuario(null, "Luana", "luana@gmail.com.br", "luana1234", "111.222.333-44");
		
		//Fiz o cadastro e guardei os dados em usuarioCadastrado
		Optional<Usuario> usuarioCadastrado = usuarioService.cadastrarUsuario(usuario);
		
		//Preparar objeto com atualização dos dados:
		Usuario usuarioUpdate = TestBuilder.criarUsuario(usuarioCadastrado.get().getId(), "Luana F", "luanaf@gmail.com.br", "lu123456", "555.222.333-44");
					
		
		// WHEN
		String token = JwtHelper.obterToken(testRestTemplate, USUARIO, SENHA);
					
		//Heather requisition
		HttpEntity<Usuario> cabeçalhoRequisicao = JwtHelper.criarRequisicaoComToken(usuarioUpdate, token); //Vai devolver um objeto da classe usuário
						
		//Send requisition
		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(BASE_URL + "/atualizar", HttpMethod.PUT, cabeçalhoRequisicao, Usuario.class);
			
			
		//THEN
		assertEquals(HttpStatus.OK, resposta.getStatusCode());
		assertNotNull(resposta.getBody());
		}
	
	
	//TESTE 5: LISTAR POR ID
	@Test
	@DisplayName("05 - Deve listar usuário por ID")
	void deveListarUsuarioPorId() {
		// GIVEN
		//Criar objeto para fazer o cadastro
		Usuario usuario = TestBuilder.criarUsuario(null, "Rafael", "rafael@gmail.com.br", "rafa1234", "111.222.333-44");
	
		//Fiz o cadastro e guardei os dados em usuarioCriado
		Optional<Usuario> usuarioCriado = usuarioService.cadastrarUsuario(usuario);

		
		// WHEN
		String token = JwtHelper.obterToken(testRestTemplate, USUARIO, SENHA);
			
		//Heather requisition
		HttpEntity<Void> cabeçalhoRequisicao = JwtHelper.criarRequisicaoComToken(token); //Void pois é uma consulta
				
		//Send the requisition
		ResponseEntity<Usuario> resposta = testRestTemplate.exchange(BASE_URL + "/" + usuarioCriado.get().getId(), HttpMethod.GET, cabeçalhoRequisicao, Usuario.class); //Peguei o id e coloquei na URL, após a /
				
			
		//THEN
		assertEquals(HttpStatus.OK, resposta.getStatusCode()); //200
		assertNotNull(resposta.getBody()); 
		}
	
}
