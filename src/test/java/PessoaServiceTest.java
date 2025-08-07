import com.danilo.entity.Pessoa;
import com.danilo.jsf.PessoaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PessoaServiceTest {

	@Mock
    private EntityManager entityManager;

    @Mock
    private EntityManagerFactory entityManagerFactory;

    @InjectMocks
    private PessoaService pessoaService;

    private Pessoa pessoaComId;
    private Pessoa pessoaSemId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        when(entityManagerFactory.createEntityManager()).thenReturn(entityManager);

        EntityTransaction transaction = mock(EntityTransaction.class);
        when(entityManager.getTransaction()).thenReturn(transaction);
        doNothing().when(transaction).begin();
        doNothing().when(transaction).commit();

        pessoaComId = new Pessoa();
        pessoaComId.setId(1);
        pessoaComId.setNome("Danilo");
        pessoaComId.setUsuario("danilo");
        pessoaComId.setSenha("senha123");
        
        pessoaSemId = new Pessoa();
        pessoaSemId.setNome("Maria");
        pessoaSemId.setUsuario("maria");
        pessoaSemId.setSenha("senha456");
    }

    @Test
    void testInserirPessoa() {
        pessoaService.inserirPessoa(pessoaSemId);
        verify(entityManagerFactory, times(1)).createEntityManager();
        verify(entityManager, times(1)).persist(pessoaSemId);
        verify(entityManager.getTransaction(), times(1)).begin();
        verify(entityManager.getTransaction(), times(1)).commit();
    }
    
    @Test
    void testAutenticarPessoa_ComSucesso() {
        TypedQuery<Pessoa> typedQuery = mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), eq(Pessoa.class))).thenReturn(typedQuery);
        when(typedQuery.setParameter("nomeUsuario", "danilo")).thenReturn(typedQuery);
        when(typedQuery.getSingleResult()).thenReturn(pessoaComId);

        Pessoa pessoaAutenticada = pessoaService.autenticarPessoa("danilo", "senha123");

        assertNotNull(pessoaAutenticada);
        assertEquals(pessoaComId.getUsuario(), pessoaAutenticada.getUsuario());
    }

    @Test
    void testAutenticarPessoa_SenhaIncorreta() {
        TypedQuery<Pessoa> typedQuery = mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), eq(Pessoa.class))).thenReturn(typedQuery);
        when(typedQuery.setParameter("nomeUsuario", "danilo")).thenReturn(typedQuery);
        when(typedQuery.getSingleResult()).thenReturn(pessoaComId);

        Pessoa pessoaAutenticada = pessoaService.autenticarPessoa("danilo", "senhaErrada");

        assertNull(pessoaAutenticada);
    }

    @Test
    void testAutenticarPessoa_UsuarioNaoEncontrado() {
        TypedQuery<Pessoa> typedQuery = mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), eq(Pessoa.class))).thenReturn(typedQuery);
        when(typedQuery.setParameter("nomeUsuario", "usuario_inexistente")).thenReturn(typedQuery);
        when(typedQuery.getSingleResult()).thenThrow(NoResultException.class);

        Pessoa pessoaAutenticada = pessoaService.autenticarPessoa("usuario_inexistente", "qualquer_senha");

        assertNull(pessoaAutenticada);
    }
}