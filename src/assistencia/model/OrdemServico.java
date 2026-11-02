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
    private Status status;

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
        this.status = Status.ABERTA;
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

    private void alterarStatus(Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status não pode ser nulo!");
        }
        if (status == this.status) {
            return;
        }
        boolean transicaoValida = (this.status == Status.ABERTA && (status == Status.EM_ANDAMENTO || status == Status.CANCELADA))
                || (this.status == Status.EM_ANDAMENTO && (status == Status.CONCLUIDA || status == Status.CANCELADA));
        if (!transicaoValida) {
            throw new IllegalStateException("Transição de status inválida: " + this.status.getDescricao() + " para " + status.getDescricao() + "!");
        }
        if (status == Status.CONCLUIDA && itens.isEmpty()) {
            throw new IllegalStateException("Só é possível concluir a ordem se houver pelo menos um item de serviço.");
        }
        if (status == Status.EM_ANDAMENTO && !tecnico.isAtivo()) {
            throw new IllegalStateException("Não é possível iniciar o atendimento com um técnico inativo!");
        }
        this.status = status;
    }

    public void iniciarAtendimento() {
        if(tecnico.isAtivo() == false){
            throw new IllegalArgumentException("Não é possível inicial o atendimento com o técnico não ativo!");
        }
        alterarStatus(Status.EM_ANDAMENTO);
    }

    public void concluir() {
        if(itens.size() < 1){
            throw new IllegalArgumentException("Só é possivel concluir a ordem de serviço se houver algum item de serviço");
        }
        alterarStatus(Status.CONCLUIDA);
    }

    public void cancelar() {
        alterarStatus(Status.CANCELADA);
    }

    public List<ItemOrdemServico> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public void adicionarItem(ItemOrdemServico item) {
        if (item == null) {
            throw new IllegalArgumentException("Item não pode ser nulo!");
        }
        if (this.status != Status.ABERTA) {
            throw new IllegalStateException("Só é possível adicionar itens a uma ordem aberta!");
        }
        this.itens.add(item);
    }

    public double calcularValorBruto() {
        double total = 0.0;
        for (ItemOrdemServico item : itens) {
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

        return "OrdemServico [ID=" + id +
               ", Cliente=" + cliente.getNome() +
               ", Equipamento=" + equipamento.getModelo() +
               ", Técnico=" + tecnico.getNome() +
               ", Status=" + status.getDescricao() +
               ", Itens=" + resumoItens +
               ", Valor Bruto=R$ " + String.format("%.2f", calcularValorBruto()) +
               ", Desconto=R$ " + String.format("%.2f", calcularDesconto()) +
               ", Valor Final=R$ " + String.format("%.2f", calcularValorFinal()) + "]";
    }
}