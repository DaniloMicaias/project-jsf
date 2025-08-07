package com.danilo.jsf;

import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.danilo.entity.Pessoa;

@Named
@SessionScoped
public class LoginBean implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(LoginBean.class.getName());

    @Inject
    private PessoaService pessoaService;

    private String usuario;
    private String senha;
    private Pessoa pessoaLogada;

    public String login() {
        try {
            pessoaLogada = pessoaService.autenticarPessoa(usuario, senha);
            
            if (pessoaLogada != null) {
                FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("pessoaLogada", pessoaLogada);
                return "/listaPessoas?faces-redirect=true";
            } else {
                FacesContext.getCurrentInstance().addMessage(null, 
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Usuário ou senha inválidos", null));
                return null;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erro durante a autenticação", e);
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_FATAL, "Ocorreu um erro inesperado", null));
            return null;
        }
    }
    
    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login?faces-redirect=true";
    }

    // Getters e setters
    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Pessoa getPessoaLogada() {
        return pessoaLogada;
    }
}