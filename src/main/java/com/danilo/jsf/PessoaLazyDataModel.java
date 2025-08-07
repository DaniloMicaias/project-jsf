package com.danilo.jsf;

import com.danilo.entity.PessoaSalario;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;

import java.util.List;
import java.util.Map;

public class PessoaLazyDataModel extends LazyDataModel<PessoaSalario> {

    private final PessoaService pessoaService;

    public PessoaLazyDataModel(PessoaService pessoaService) {
        this.pessoaService = pessoaService;
        this.setRowCount((int) pessoaService.getTotalPessoasCount());
    }

    @Override
    public List<PessoaSalario> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
        // Chama o método de paginação no serviço
        return pessoaService.buscarPessoasComSalarioPaginado(first, pageSize);
    }

	@Override
	public int count(Map<String, FilterMeta> filterBy) {
		return 0;
	}
}