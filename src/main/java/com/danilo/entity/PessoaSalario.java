package com.danilo.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class PessoaSalario implements Serializable {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "pessoa_id")
    private int pessoaId;
	
	@Column(name = "nome_pessoa")
    private String nomePessoa;
	
	@Column(name = "nome_cargo")
    private String nomeCargo;
	
	@Column(name = "salario")
    private Double salario;

    public PessoaSalario() {
    }

    public PessoaSalario(int pessoaId, String nomePessoa, String nomeCargo, Double salario) {
        this.pessoaId = pessoaId;
        this.nomePessoa = nomePessoa;
        this.nomeCargo = nomeCargo;
        this.salario = salario;
    }

    // Getters e Setters
    public int getPessoaId() {
        return pessoaId;
    }

    public void setPessoaId(int pessoaId) {
        this.pessoaId = pessoaId;
    }

    public String getNomePessoa() {
        return nomePessoa;
    }

    public void setNomePessoa(String nomePessoa) {
        this.nomePessoa = nomePessoa;
    }

    public String getNomeCargo() {
        return nomeCargo;
    }

    public void setNomeCargo(String nomeCargo) {
        this.nomeCargo = nomeCargo;
    }

    public Double getSalario() {
        return salario;
    }

    public void setSalario(Double salario) {
        this.salario = salario;
    }
}