package assistencia.app;

import assistencia.model.Cliente;
import assistencia.model.ClientePessoaFisica;
import assistencia.model.ClientePessoaJuridica;
import assistencia.model.Equipamento;
import assistencia.model.Especialidade;
import assistencia.model.ItemOrdemServico;
import assistencia.model.OrdemServico;
import assistencia.model.Tecnico;
import assistencia.model.TipoEquipamento;
import assistencia.service.AssistenciaTecnica;

public class App {
    public static void main(String[] args) {
        AssistenciaTecnica assistencia = new AssistenciaTecnica();

        System.out.println("=== Cadastro de clientes ===");
        ClientePessoaFisica clientePessoaFisica = new ClientePessoaFisica(
                1, "Ana Silva", "ana@email.com", "35999990000", "123.456.789-00");
        ClientePessoaJuridica clientePessoaJuridica = new ClientePessoaJuridica(
                2, "Empresa Exemplo", "contato@empresa.com", "3533330000",
                "12.345.678/0001-90", "Empresa Exemplo Ltda.");
        assistencia.cadastrarCliente(clientePessoaFisica);
        assistencia.cadastrarCliente(clientePessoaJuridica);
        System.out.println("Clientes: " + assistencia.getClientes());

        System.out.println("\n=== Cadastro de técnicos e equipamentos ===");
        Tecnico tecnicoUm = new Tecnico(1, "Carlos", Especialidade.NOTEBOOK);
        Tecnico tecnicoDois = new Tecnico(2, "Mariana", Especialidade.SMARTPHONE);
        assistencia.cadastrarTecnico(tecnicoUm);
        assistencia.cadastrarTecnico(tecnicoDois);

        Equipamento notebook = new Equipamento(1, TipoEquipamento.NOTEBOOK, "Lenovo", "ThinkPad", "Não liga");
        Equipamento celular = new Equipamento(2, TipoEquipamento.SMARTPHONE, "Samsung", "Galaxy", "Tela quebrada");
        assistencia.cadastrarEquipamento(notebook);
        assistencia.cadastrarEquipamento(celular);

        System.out.println("Técnicos: " + assistencia.getTecnicos());
        System.out.println("Equipamentos: " + assistencia.getEquipamentos());

        System.out.println("\n=== Abertura e atribuição de ordens ===");
        OrdemServico ordemConcluida = assistencia.abrirOrdemServico("1001", clientePessoaJuridica, notebook);
        OrdemServico ordemCancelada = assistencia.abrirOrdemServico("1002", clientePessoaFisica, celular);
        OrdemServico ordemAberta = assistencia.abrirOrdemServico("1003", clientePessoaFisica, notebook);
        ordemCancelada.setTecnico(tecnicoDois);
        ordemAberta.setTecnico(tecnicoDois);

        System.out.println("Busca de cliente: " + assistencia.buscarClientePorId("1"));
        System.out.println("Busca de técnico: " + assistencia.buscarTecnicoPorId("2"));
        System.out.println("Busca de equipamento: " + assistencia.buscarEquipamentoPorId("1"));
        System.out.println("Busca de ordem: " + assistencia.buscarOrdemPorId("1001"));
        System.out.println("Busca de ordem: " + assistencia.buscarOrdemPorId("1002"));
        System.out.println("Busca de ordem: " + assistencia.buscarOrdemPorId("1003"));

        System.out.println("\n=== Itens e cálculo de valores ===");
        ordemConcluida.adicionarItem(new ItemOrdemServico("Diagnóstico", 1, 100.00));
        System.out.println("Status da ordem 1001 após o primeiro item: "
                + ordemConcluida.getStatus());
        ordemConcluida.adicionarItem(new ItemOrdemServico("Troca de peça", 2, 250.00));
        ordemCancelada.adicionarItem(new ItemOrdemServico("Troca de tela", 1, 400.00));

        System.out.printf("Valor bruto da ordem 1001: R$ %.2f%n",
                ordemConcluida.calcularValorBruto());
        System.out.printf("Desconto da pessoa jurídica (5%%): R$ %.2f%n",
                ordemConcluida.calcularDesconto());
        System.out.printf("Valor final da ordem 1001: R$ %.2f%n",
                ordemConcluida.calcularValorFinal());
        System.out.printf("Desconto da pessoa física (0%%): R$ %.2f%n",
                ordemCancelada.calcularDesconto());
        System.out.println("Itens da ordem 1001: " + ordemConcluida.getItens());

        System.out.println("\n=== Concluir e cancelar ordens ===");
        ordemConcluida.concluir();
        ordemCancelada.cancelar();
        System.out.println("Ordem 1001 concluída: " + ordemConcluida.getStatus());
        System.out.println("Ordem 1002 cancelada: " + ordemCancelada.getStatus());

        System.out.println("\n=== Polimorfismo de clientes ===");
        for (Cliente cliente : assistencia.getClientes()) {
            System.out.printf("%s: %s - desconto de %.0f%%%n",
                    cliente.getTipo(), cliente.getNome(), cliente.getDescontoPercentual());
        }

        System.out.println("\n=== Listagens ===");
        System.out.println("Ordens abertas: " + assistencia.listarOrdensAbertas());
        System.out.println("Ordens concluídas: " + assistencia.listarOrdensConcluidas());
        System.out.println("\nDemonstração concluída.");
    }
}
