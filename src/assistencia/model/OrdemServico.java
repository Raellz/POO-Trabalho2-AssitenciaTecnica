package assistencia.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrdemServico {
    private final int id;
    private final Cliente cliente;
    private final Equipamento equipamento;
    private Tecnico tecnico;
    private final List<ItemOrdemServico> itens;
    private final List<ItemPeca> itensPeca;
    private Status status;
    private FormaPagamento formaPagamento;
    private double valorPago;
    private boolean paga;

    public OrdemServico(int id, Cliente cliente, Equipamento equipamento, Tecnico tecnico) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID da ordem de serviço inválido!");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo!");
        }
        if (equipamento == null) {
            throw new IllegalArgumentException("Equipamento não pode ser nulo!");
        }
        if (tecnico == null) {
            throw new IllegalArgumentException("Técnico não pode ser nulo!");
        }
        if (!tecnico.isAtivo()) {
            throw new IllegalArgumentException("Não é possível atribuir um técnico inativo à ordem!");
        }

        this.id = id;
        this.cliente = cliente;
        this.equipamento = equipamento;
        this.tecnico = tecnico;
        this.itens = new ArrayList<>();
        this.itensPeca = new ArrayList<>();
        this.status = Status.ABERTA;
        this.formaPagamento = null;
        this.valorPago = 0.0;
        this.paga = false;
    }

    public int getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public void setTecnico(Tecnico tecnico) {
        if (tecnico == null) {
            throw new IllegalArgumentException("Técnico não pode ser nulo!");
        }
        if (!tecnico.isAtivo()) {
            throw new IllegalArgumentException("Não é possível atribuir um técnico inativo à ordem!");
        }
        if (status != Status.ABERTA) {
            throw new IllegalStateException("Só é possível atribuir técnico a uma ordem aberta!");
        }
        this.tecnico = tecnico;
    }

    public Status getStatus() {
        return status;
    }

    public void iniciarAtendimento() {
        if (status == Status.EM_ANDAMENTO) {
            return;
        }
        if (status != Status.ABERTA) {
            throw new IllegalStateException("Transição de status inválida: " + status.getDescricao()
                    + " para " + Status.EM_ANDAMENTO.getDescricao() + "!");
        }
        if (!tecnico.isAtivo()) {
            throw new IllegalStateException("Não é possível iniciar o atendimento com um técnico inativo!");
        }
        status = Status.EM_ANDAMENTO;
    }

    public void concluir() {
        if (status == Status.CONCLUIDA) {
            return;
        }
        if (status != Status.EM_ANDAMENTO) {
            throw new IllegalStateException("Transição de status inválida: " + status.getDescricao()
                    + " para " + Status.CONCLUIDA.getDescricao() + "!");
        }
        if (itens.isEmpty()) {
            throw new IllegalStateException("Só é possível concluir a ordem se houver pelo menos um item de serviço.");
        }
        status = Status.CONCLUIDA;
    }

    public void cancelar() {
        if (status == Status.CANCELADA) {
            return;
        }
        if (status != Status.ABERTA && status != Status.EM_ANDAMENTO) {
            throw new IllegalStateException("Transição de status inválida: " + status.getDescricao()
                    + " para " + Status.CANCELADA.getDescricao() + "!");
        }
        status = Status.CANCELADA;
    }

    public List<ItemOrdemServico> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public List<ItemPeca> getItensPeca() {
        return Collections.unmodifiableList(itensPeca);
    }

    public void adicionarItem(ItemOrdemServico item) {
        if (item == null) {
            throw new IllegalArgumentException("Item não pode ser nulo!");
        }
        if (status == Status.CONCLUIDA || status == Status.CANCELADA) {
            throw new IllegalStateException("Não é possível adicionar itens a uma ordem concluída ou cancelada!");
        }
        if (status == Status.ABERTA) {
            iniciarAtendimento();
        }
        this.itens.add(item);
    }

    public void adicionarPeca(Peca peca, int quantidade) {
        if (peca == null) {
            throw new IllegalArgumentException("Peça não pode ser nula!");
        }
        if (status == Status.CONCLUIDA || status == Status.CANCELADA) {
            throw new OperacaoInvalidaException("Não é possível adicionar peças a uma ordem concluída ou cancelada!");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade da peça inválida!");
        }
        if (quantidade > peca.getQuantidadeEstoque()) {
            throw new EstoqueInsuficienteException("Quantidade solicitada maior que o estoque disponível!");
        }

        ItemPeca itemPeca = new ItemPeca(peca, quantidade);
        peca.retirarEstoque(quantidade);
        this.itensPeca.add(itemPeca);
        if (status == Status.ABERTA) {
            iniciarAtendimento();
        }
    }

    public double calcularValorBruto() {
        double total = 0.0;
        for (ItemOrdemServico item : itens) {
            total += item.getSubtotal();
        }
        for (ItemPeca item : itensPeca) {
            total += item.getSubtotal();
        }
        return total;
    }

    public double calcularDesconto() {
        return cliente.calcularDesconto(calcularValorBruto());
    }

    public double calcularValorFinal() {
        return calcularValorBruto() - calcularDesconto();
    }

    public void registrarPagamento(FormaPagamento forma) {
        if (forma == null) {
            throw new IllegalArgumentException("Forma de pagamento não pode ser nula!");
        }
        if (status != Status.CONCLUIDA) {
            throw new OperacaoInvalidaException("Só é possível pagar uma ordem concluída!");
        }
        if (paga) {
            throw new OperacaoInvalidaException("Esta ordem já foi paga!");
        }

        double valorBase = calcularValorFinal();
        this.valorPago = forma.calcularValorCobrado(valorBase);
        this.formaPagamento = forma;
        this.paga = true;
    }

    public boolean isPaga() {
        return paga;
    }

    public double getValorPago() {
        return paga ? valorPago : 0.0;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    @Override
    public String toString() {
        StringBuilder resumoItens = new StringBuilder("[");
        for (int i = 0; i < itens.size(); i++) {
            if (i > 0) {
                resumoItens.append(", ");
            }
            resumoItens.append(itens.get(i));
        }
        resumoItens.append("]");

        StringBuilder resumoPecas = new StringBuilder("[");
        for (int i = 0; i < itensPeca.size(); i++) {
            if (i > 0) {
                resumoPecas.append(", ");
            }
            resumoPecas.append(itensPeca.get(i));
        }
        resumoPecas.append("]");

        String pagamento = paga
                ? ", Forma de pagamento=" + formaPagamento
                  + ", Valor pago=R$ " + String.format("%.2f", valorPago)
                : ", Forma de pagamento=Nenhuma";

        return "OrdemServico [ID=" + id +
               ", Cliente=" + cliente.getNome() +
               ", Equipamento=" + equipamento.getModelo() +
               ", Técnico=" + tecnico.getNome() +
               ", Status=" + status.getDescricao() +
               ", Itens=" + resumoItens +
               ", Peças=" + resumoPecas +
               ", Valor Bruto=R$ " + String.format("%.2f", calcularValorBruto()) +
               ", Desconto=R$ " + String.format("%.2f", calcularDesconto()) +
               ", Valor Final=R$ " + String.format("%.2f", calcularValorFinal()) +
               pagamento + "]";
    }
}