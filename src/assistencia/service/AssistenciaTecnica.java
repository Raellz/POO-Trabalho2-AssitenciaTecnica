package assistencia.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import assistencia.model.CadastroDuplicadoException;
import assistencia.model.Cliente;
import assistencia.model.Equipamento;
import assistencia.model.OperacaoInvalidaException;
import assistencia.model.OrdemServico;
import assistencia.model.Peca;
import assistencia.model.Status;
import assistencia.model.Tecnico;

public class AssistenciaTecnica {

    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Tecnico> tecnicos = new ArrayList<>();
    private final List<Equipamento> equipamentos = new ArrayList<>();
    private final Map<String, Peca> pecas = new LinkedHashMap<>();
    private final Map<String, OrdemServico> ordensServico = new LinkedHashMap<>();

    public void cadastrarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo!");
        }
        if (buscarClientePorId(cliente.getId()) != null) {
            throw new CadastroDuplicadoException("Já existe um cliente com esse ID!");
        }
        clientes.add(cliente);
    }

    public void cadastrarTecnico(Tecnico tecnico) {
        if (tecnico == null) {
            throw new IllegalArgumentException("Técnico não pode ser nulo!");
        }
        if (buscarTecnicoPorId(tecnico.getId()) != null) {
            throw new CadastroDuplicadoException("Já existe um técnico com esse ID!");
        }
        tecnicos.add(tecnico);
    }

    public void cadastrarEquipamento(Equipamento equipamento) {
        if (equipamento == null) {
            throw new IllegalArgumentException("Equipamento não pode ser nulo!");
        }
        if (buscarEquipamentoPorId(equipamento.getCodigo()) != null) {
            throw new CadastroDuplicadoException("Já existe um equipamento com esse código!");
        }
        equipamentos.add(equipamento);
    }

    public void cadastrarPeca(Peca peca) {
        if (peca == null) {
            throw new IllegalArgumentException("Peça não pode ser nula!");
        }
        String codigo = peca.getCodigo();
        if (pecas.containsKey(codigo)) {
            throw new CadastroDuplicadoException("Já existe uma peça com esse código!");
        }
        pecas.put(codigo, peca);
    }

    public Peca buscarPecaPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código da peça inválido!");
        }
        return pecas.get(codigo.trim());
    }

    public void reporPeca(String codigo, int quantidade) {
        Peca peca = buscarPecaPorCodigo(codigo);
        if (peca == null) {
            throw new OperacaoInvalidaException("Peça não encontrada!");
        }
        peca.reporEstoque(quantidade);
    }

    public OrdemServico abrirOrdemServico(String id, Cliente cliente, Equipamento equipamento) {
        int idOrdem = converterId(id, "ordem de serviço");
        String chave = String.valueOf(idOrdem);
        if (ordensServico.containsKey(chave)) {
            throw new CadastroDuplicadoException("Já existe uma ordem de serviço com esse ID!");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("O cliente precisa estar cadastrado!");
        }
        if (equipamento == null) {
            throw new IllegalArgumentException("O equipamento precisa estar cadastrado!");
        }
        Cliente clienteCadastrado = buscarClientePorId(cliente.getId());
        if (clienteCadastrado == null) {
            throw new IllegalArgumentException("O cliente precisa estar cadastrado!");
        }
        Equipamento equipamentoCadastrado = buscarEquipamentoPorId(equipamento.getCodigo());
        if (equipamentoCadastrado == null) {
            throw new IllegalArgumentException("O equipamento precisa estar cadastrado!");
        }
        Tecnico tecnicoAtivo = null;
        for (Tecnico tecnico : tecnicos) {
            if (tecnico.isAtivo()) {
                tecnicoAtivo = tecnico;
                break;
            }
        }
        if (tecnicoAtivo == null) {
            throw new OperacaoInvalidaException("Cadastre pelo menos um técnico ativo antes de abrir uma ordem de serviço!");
        }

        OrdemServico ordem = new OrdemServico(idOrdem, clienteCadastrado, equipamentoCadastrado, tecnicoAtivo);
        ordensServico.put(chave, ordem);
        return ordem;
    }

    public void adicionarPecaNaOrdem(String idOrdem, String codigoPeca, int quantidade) {
        OrdemServico ordem = buscarOrdemPorId(idOrdem);
        if (ordem == null) {
            throw new OperacaoInvalidaException("Ordem de serviço não encontrada!");
        }
        Peca peca = buscarPecaPorCodigo(codigoPeca);
        if (peca == null) {
            throw new OperacaoInvalidaException("Peça não encontrada!");
        }
        ordem.adicionarPeca(peca, quantidade);
    }

    public Cliente buscarClientePorId(String id) {
        return buscarClientePorId(converterId(id, "cliente"));
    }

    private Cliente buscarClientePorId(int idBuscado) {
        for (Cliente cliente : clientes) {
            if (cliente.getId() == idBuscado) {
                return cliente;
            }
        }
        return null;
    }

    public Tecnico buscarTecnicoPorId(String id) {
        return buscarTecnicoPorId(converterId(id, "técnico"));
    }

    private Tecnico buscarTecnicoPorId(int idBuscado) {
        for (Tecnico tecnico : tecnicos) {
            if (tecnico.getId() == idBuscado) {
                return tecnico;
            }
        }
        return null;
    }

    public Equipamento buscarEquipamentoPorId(String id) {
        return buscarEquipamentoPorId(converterId(id, "equipamento"));
    }

    private Equipamento buscarEquipamentoPorId(int idBuscado) {
        for (Equipamento equipamento : equipamentos) {
            if (equipamento.getCodigo() == idBuscado) {
                return equipamento;
            }
        }
        return null;
    }

    public OrdemServico buscarOrdemPorId(String id) {
        int idBuscado = converterId(id, "ordem de serviço");
        return ordensServico.get(String.valueOf(idBuscado));
    }

    public List<OrdemServico> listarOrdensAbertas() {
        return listarOrdensPorStatus(Status.ABERTA);
    }

    public List<OrdemServico> listarOrdensConcluidas() {
        return listarOrdensPorStatus(Status.CONCLUIDA);
    }

    public List<OrdemServico> listarOrdensPorStatus(Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status inválido!");
        }
        List<OrdemServico> resultado = new ArrayList<>();
        for (OrdemServico ordem : ordensServico.values()) {
            if (ordem.getStatus() == status) {
                resultado.add(ordem);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    public double calcularFaturamento() {
        double faturamento = 0.0;
        for (OrdemServico ordem : ordensServico.values()) {
            faturamento += ordem.getValorPago();
        }
        return faturamento;
    }

    public List<Peca> getPecas() {
        return Collections.unmodifiableList(new ArrayList<>(pecas.values()));
    }

    public List<Cliente> getClientes() {
        return Collections.unmodifiableList(clientes);
    }

    public List<Tecnico> getTecnicos() {
        return Collections.unmodifiableList(tecnicos);
    }

    public List<Equipamento> getEquipamentos() {
        return Collections.unmodifiableList(equipamentos);
    }

    public List<OrdemServico> getOrdensServico() {
        return Collections.unmodifiableList(new ArrayList<>(ordensServico.values()));
    }

    private int converterId(String id, String entidade) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID de " + entidade + " inválido!");
        }
        try {
            int idConvertido = Integer.parseInt(id.trim());
            if (idConvertido <= 0) {
                throw new IllegalArgumentException("ID de " + entidade + " deve ser maior que zero!");
            }
            return idConvertido;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID de " + entidade + " deve ser numérico!", e);
        }
    }
}
