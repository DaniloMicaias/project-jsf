package com.danilo.jsf;

import com.danilo.entity.Cargo;
import com.danilo.entity.Pessoa;
import com.danilo.entity.PessoaSalario;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;

import java.io.Serializable;

public class PessoaService implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(PessoaService.class.getName());
    private static final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final EntityManagerFactory emf;

    // Construtor padrão para o ambiente de execução
    public PessoaService() {
        this.emf = Persistence.createEntityManagerFactory("desafio-jpa");
    }

    // Construtor para injeção (usado nos testes)
    public PessoaService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    private EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public Future<Void> recalcularSalariosAsync() {
        return executorService.submit(() -> {
            EntityManager em = getEntityManager();
            em.getTransaction().begin();
            try {
                em.createNativeQuery("DELETE FROM pessoa_salario_consolidado").executeUpdate();

                String sqlInsert = "INSERT INTO pessoa_salario_consolidado (pessoa_id, nome_pessoa, nome_cargo, salario) " +
                                   "SELECT " +
                                   "    p.id_pessoa, " +
                                   "    p.nome, " +
                                   "    c.nome, " +
                                   "    SUM(CASE WHEN v.tipo = 'CREDITO' THEN v.valor ELSE 0 END) - " +
                                   "    SUM(CASE WHEN v.tipo = 'DEBITO' THEN v.valor ELSE 0 END) AS salario " +
                                   "FROM " +
                                   "    pessoa p " +
                                   "JOIN " +
                                   "    cargo c ON p.cargo_id = c.id_cargo " +
                                   "JOIN " +
                                   "    cargo_vencimentos cv ON c.id_cargo = cv.cargo_id " +
                                   "JOIN " +
                                   "    vencimentos v ON cv.vencimento_id = v.id_vencimento " +
                                   "GROUP BY " +
                                   "    p.id_pessoa, p.nome, c.nome";

                em.createNativeQuery(sqlInsert).executeUpdate();
                
                em.getTransaction().commit();

                LOGGER.info("Cálculo de salários concluído com sucesso.");

            } catch (Exception e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                LOGGER.log(Level.SEVERE, "Erro durante o recalculo de salários.", e);
                throw new RuntimeException("Erro ao recalcular salários", e);
            } finally {
                em.close();
            }
            return null;
        });
    }

    public void shutdownExecutor() {
        executorService.shutdown();
        emf.close();
    }
    
    // Método para buscar pessoas com salário consolidado
    public List<PessoaSalario> buscarPessoasComSalario() {
        EntityManager em = getEntityManager();
        try {
            // Query nativa para buscar os dados consolidados da tabela
            String sql = "SELECT pessoa_id, nome_pessoa, nome_cargo, salario FROM pessoa_salario_consolidado";
            
            Query query = em.createNativeQuery(sql);
            
            @SuppressWarnings("unchecked")
            List<Object[]> resultados = query.getResultList();
            
            List<PessoaSalario> pessoas = new ArrayList<>();
            
            for (Object[] resultado : resultados) {
                PessoaSalario ps = new PessoaSalario();
                ps.setPessoaId((Integer) resultado[0]);
                ps.setNomePessoa((String) resultado[1]);
                ps.setNomeCargo((String) resultado[2]);
                
                if (resultado[3] instanceof BigDecimal) {
                    ps.setSalario(((BigDecimal) resultado[3]).doubleValue());
                } else if (resultado[3] instanceof Double) {
                    ps.setSalario((Double) resultado[3]);
                }
                
                pessoas.add(ps);
            }
            
            return pessoas;
        } finally {
            em.close();
        }
    }
    
    public List<Cargo> buscarCargos() {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<Cargo> query = em.createQuery("SELECT c FROM Cargo c", Cargo.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    public Pessoa buscarPessoaPorId(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Pessoa.class, id);
        } finally {
            em.close();
        }
    }

    public Cargo buscarCargoPorId(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Cargo.class, id);
        } finally {
            em.close();
        }
    }

    public void inserirPessoa(Pessoa pessoa) {
        EntityManager em = getEntityManager();
        em.getTransaction().begin();
        try {
            em.persist(pessoa);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            LOGGER.log(Level.SEVERE, "Erro ao inserir pessoa.", e);
        } finally {
            em.close();
        }
    }

    public void atualizarPessoa(Pessoa pessoa) {
        EntityManager em = getEntityManager();
        em.getTransaction().begin();
        try {
            em.merge(pessoa);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            LOGGER.log(Level.SEVERE, "Erro ao atualizar pessoa.", e);
        } finally {
            em.close();
        }
    }

    public void excluirPessoa(int id) {
        EntityManager em = getEntityManager();
        em.getTransaction().begin();
        try {
            Pessoa pessoa = em.find(Pessoa.class, id);
            if (pessoa != null) {
                em.remove(pessoa);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            LOGGER.log(Level.SEVERE, "Erro ao excluir pessoa.", e);
        } finally {
            em.close();
        }
    }
    
    public Pessoa autenticarPessoa(String nomeUsuario, String senha) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<Pessoa> query = em.createQuery(
                "SELECT p FROM Pessoa p WHERE p.usuario = :nomeUsuario", Pessoa.class);
            query.setParameter("nomeUsuario", nomeUsuario);
            
            Pessoa pessoa = query.getSingleResult();
            
            if (pessoa.verificarSenha(senha)) {
                return pessoa;
            }
            
        } catch (javax.persistence.NoResultException e) {
            return null;
        } finally {
            em.close();
        }
        
        return null;
    }
    
    /**
     * Retorna a contagem total de pessoas.
     * Usada para paginação.
     * @return O número total de pessoas no banco de dados.
     */
    public long getTotalPessoasCount() {
        EntityManager em = emf.createEntityManager();
        try {
            Query query = em.createQuery("SELECT COUNT(p) FROM Pessoa p");
            return (Long) query.getSingleResult();
        } finally {
            em.close();
        }
    }
    
    /**
     * Busca a lista de pessoas com salário de forma paginada.
     * @param firstResult O índice do primeiro registro a ser retornado (offset).
     * @param maxResults O número máximo de registros a serem retornados (limit).
     * @return Uma lista de objetos PessoaSalario.
     */
    public List<PessoaSalario> buscarPessoasComSalarioPaginado(int firstResult, int maxResults) {
        EntityManager em = emf.createEntityManager();
        try {
            String sql = "SELECT pessoa_id, nome_pessoa, nome_cargo, salario FROM pessoa_salario_consolidado";
            
            Query query = em.createNativeQuery(sql);
            
            // Configura a paginação
            query.setFirstResult(firstResult);
            query.setMaxResults(maxResults);

            @SuppressWarnings("unchecked")
            List<Object[]> resultados = query.getResultList();
            
            List<PessoaSalario> pessoas = new ArrayList<>();
            
            for (Object[] resultado : resultados) {
                PessoaSalario ps = new PessoaSalario();
                ps.setPessoaId((Integer) resultado[0]);
                ps.setNomePessoa((String) resultado[1]);
                ps.setNomeCargo((String) resultado[2]);
                
                if (resultado[3] instanceof BigDecimal) {
                    ps.setSalario(((BigDecimal) resultado[3]).doubleValue());
                } else if (resultado[3] instanceof Double) {
                    ps.setSalario((Double) resultado[3]);
                }
                
                pessoas.add(ps);
            }
            
            return pessoas;
        } finally {
            em.close();
        }
    }
}
