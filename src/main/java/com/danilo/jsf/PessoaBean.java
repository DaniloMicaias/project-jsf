package com.danilo.jsf;

import com.danilo.entity.Cargo;
import com.danilo.entity.Pessoa;
import com.danilo.entity.PessoaSalario;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named
@SessionScoped
public class PessoaBean implements Serializable {

	private static final Logger LOGGER = Logger.getLogger(PessoaBean.class.getName());

    private List<PessoaSalario> listaPessoas;
    private List<Cargo> listaCargos;
    
    private Future<Void> calculoFuturo;
    private boolean calculando = false;
    
    private Pessoa pessoa;

    @Inject
    private PessoaService pessoaService;

    @PostConstruct
    public void init() {
        carregarPessoas();
        carregarCargos();
    }

    public void carregarPessoas() {
        this.listaPessoas = pessoaService.buscarPessoasComSalario();
    }

    public String iniciarRecalculo() {
        this.calculoFuturo = pessoaService.recalcularSalariosAsync();
        this.calculando = true;
        return null;
    }

    public void verificarCalculo() {
        if (calculoFuturo != null && calculoFuturo.isDone()) {
            try {
                calculoFuturo.get();
                carregarPessoas();
                this.calculando = false;
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Erro durante a finalização do cálculo assíncrono.", e);
                this.calculando = false;
            } finally {
                this.calculoFuturo = null;
            }
        }
    }
    
    public void gerarRelatorioPDF() throws IOException {
        try {
            List<PessoaSalario> listaParaRelatorio = pessoaService.buscarPessoasComSalario();
            InputStream reportStream = getClass().getClassLoader()
                    .getResourceAsStream("reports/relatorioPessoas.jrxml");
            if (reportStream == null) {
                throw new JRException("Arquivo JRXML não encontrado: reports/relatorioPessoas.jrxml");
            }
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(listaParaRelatorio);
            Map<String, Object> parameters = new HashMap<>();
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

            FacesContext facesContext = FacesContext.getCurrentInstance();
            ExternalContext externalContext = facesContext.getExternalContext();
            externalContext.responseReset();
            externalContext.setResponseContentType("application/pdf");
            externalContext.setResponseHeader("Content-Disposition", "attachment; filename=\"relatorio_pessoas.pdf\"");

            OutputStream outputStream = externalContext.getResponseOutputStream();
            JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
            facesContext.responseComplete();

        } catch (JRException e) {
            LOGGER.log(Level.SEVERE, "Erro ao gerar relatório PDF.", e);
        }
    }
    
    public String novoPessoa() {
        this.pessoa = new Pessoa();
        this.pessoa.setCargo(new Cargo()); 
        return "cadastroPessoa?faces-redirect=true";
    }

    public String editarPessoa(Integer pessoaId) {
        this.pessoa = pessoaService.buscarPessoaPorId(pessoaId);
        return "cadastroPessoa?faces-redirect=true";
    }
    
    public String salvarPessoa() {
        try {
        	Cargo cargoSelecionado = pessoaService.buscarCargoPorId(pessoa.getCargo().getIdCargo());
        	pessoa.setCargo(cargoSelecionado);
        	
            if (pessoa.getId() == null) {
                pessoaService.inserirPessoa(pessoa);
            } else {
                pessoaService.atualizarPessoa(pessoa);
            }
            iniciarRecalculo();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erro ao salvar pessoa.", e);
        }
        return "listaPessoas?faces-redirect=true";
    }

    public void excluirPessoa(Integer pessoaId) {
        try {
            pessoaService.excluirPessoa(pessoaId);
            iniciarRecalculo();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erro ao excluir pessoa.", e);
        }
    }

    public void carregarCargos() {
        this.listaCargos = pessoaService.buscarCargos();
    }

    // Getters e setters
    public Pessoa getPessoa() {
        if (pessoa == null) {
            pessoa = new Pessoa();
            pessoa.setCargo(new Cargo());
        }
        return pessoa;
    }

    public void setPessoa(Pessoa pessoa) {
        this.pessoa = pessoa;
    }
    
    public List<Cargo> getListaCargos() {
        return listaCargos;
    }
    
    public boolean isCalculando() {
        return calculando;
    }
    
    public List<PessoaSalario> getListaPessoas() {
        return listaPessoas;
    }

	public void setListaPessoas(List<PessoaSalario> listaPessoas) {
		this.listaPessoas = listaPessoas;
	}
}