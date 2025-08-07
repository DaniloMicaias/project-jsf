package com.danilo.entity;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import java.util.logging.Level;
import java.util.logging.Logger;

import javax.persistence.*;

@Entity
@Table(name = "pessoa")
public class Pessoa {
	
	private static final Logger LOGGER = Logger.getLogger(Pessoa.class.getName());

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pessoa")
    private Integer id;

    @Column(name = "nome")
    private String nome;
    
    @Column(name = "cidade")
    private String cidade;
    
    @Column(name = "email")
    private String email;
    
    @Column(name = "cep")
    private String cep;
    
    @Column(name = "endereco")
    private String endereco;
    
    @Column(name = "pais")
    private String pais;
    
    @Column(name = "usuario")
    private String usuario;
    
    @Column(name = "senha", nullable = false)
    private String senha;
    
    @Column(name = "telefone")
    private String telefone;
    
    @Column(name = "data_nascimento")
    private String dataNascimento;
    
    @ManyToOne
    @JoinColumn(name = "cargo_id", referencedColumnName = "id_cargo")
    private Cargo cargo;

    public Pessoa() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    
    public void setSenha(String senhaPlana) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(senhaPlana.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            this.senha = sb.toString();
        } catch (NoSuchAlgorithmException e) {
            LOGGER.log(Level.SEVERE, "Algoritmo de hash não encontrado", e);
            throw new RuntimeException("Erro ao gerar hash de senha", e);
        }
    }
    
    public boolean verificarSenha(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(senha.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return this.senha.equals(sb.toString());
        } catch (NoSuchAlgorithmException e) {
            LOGGER.log(Level.SEVERE, "Algoritmo de hash não encontrado", e);
            return false;
        }
    }
    
    public String getSenha() {
        return senha;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(String dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public void setCargo(Cargo cargo) {
        this.cargo = cargo;
    }
}