package assistencia.app;

import assistencia.model.CadastroDuplicadoException;
import assistencia.model.ClientePessoaFisica;
import assistencia.model.ClientePessoaJuridica;
import assistencia.model.Equipamento;
import assistencia.model.Especialidade;
import assistencia.model.EstoqueInsuficienteException;
import assistencia.model.FormaPagamento;
import assistencia.model.ItemOrdemServico;
import assistencia.model.OperacaoInvalidaException;
import assistencia.model.OrdemServico;
import assistencia.model.PagamentoCartao;
import assistencia.model.PagamentoPix;
import assistencia.model.Peca;
import assistencia.model.Status;
import assistencia.model.Tecnico;
import assistencia.model.TipoEquipamento;
import assistencia.service.AssistenciaTecnica;

public class App {
    public static void main(String[] args) {
        AssistenciaTecnica assistencia = new AssistenciaTecnica();

        System.out.println("=== Preparação do sistema ===");
        ClientePessoaFisica clientePessoaFisica = new ClientePessoaFisica(
                1, "Ana Silva", "ana@email.com", "35999990000", "123.456.789-00");
        ClientePessoaJuridica clientePessoaJuridica = new ClientePessoaJuridica(
                2, "Empresa Exemplo", "contato@empresa.com", "3533330000",
                "12.345.678/0001-90", "Empresa Exemplo Ltda.");
        assistencia.cadastrarCliente(clientePessoaFisica);
        assistencia.cadastrarCliente(clientePessoaJuridica);

        Tecnico tecnicoUm = new Tecnico(1, "Carlos", Especialidade.NOTEBOOK);
        Tecnico tecnicoDois = new Tecnico(2, "Mariana", Especialidade.SMARTPHONE);
        assistencia.cadastrarTecnico(tecnicoUm);
        assistencia.cadastrarTecnico(tecnicoDois);

        Equipamento notebook = new Equipamento(1, TipoEquipamento.NOTEBOOK, "Lenovo", "ThinkPad", "Não liga");
        Equipamento celular = new Equipamento(2, TipoEquipamento.SMARTPHONE, "Samsung", "Galaxy", "Tela quebrada");
        assistencia.cadastrarEquipamento(notebook);
        assistencia.cadastrarEquipamento(celular);

        Peca bateria = new Peca("PEC-001", "Bateria", 250.00, 5);
        Peca tela = new Peca("PEC-002", "Tela", 400.00, 3);

        System.out.println("\n=== 1. Cadastro e consulta de peças ===");
        assistencia.cadastrarPeca(bateria);
        assistencia.cadastrarPeca(tela);
        System.out.println("Peças cadastradas: " + assistencia.getPecas());
        System.out.println("Consulta: " + assistencia.buscarPecaPorCodigo("PEC-001"));

        try {
            assistencia.cadastrarPeca(new Peca("PEC-001", "Bateria duplicada", 300.00, 2));
        } catch (CadastroDuplicadoException e) {
            System.out.println("Erro tratado: " + e.getMessage());
        }

        System.out.println("\n=== 2. Uso de peça em uma ordem ===");
        OrdemServico ordemPix = assistencia.abrirOrdemServico("1001", clientePessoaJuridica, notebook);
        ordemPix.adicionarItem(new ItemOrdemServico("Diagnóstico", 1, 100.00));
        assistencia.adicionarPecaNaOrdem("1001", "PEC-001", 2);
        System.out.printf("Estoque da bateria após o uso: %d unidades%n", bateria.getQuantidadeEstoque());
        System.out.println("Peças da ordem 1001: " + ordemPix.getItensPeca());

        System.out.println("\n=== 3. Tentativa de uso acima do estoque ===");
        try {
            assistencia.adicionarPecaNaOrdem("1001", "PEC-001", 4);
        } catch (EstoqueInsuficienteException e) {
            System.out.println("Erro tratado: " + e.getMessage());
            System.out.printf("Estoque preservado: %d unidades%n", bateria.getQuantidadeEstoque());
        }

        System.out.println("\n=== 4. Conclusão e pagamento das ordens ===");
        OrdemServico ordemCartao = assistencia.abrirOrdemServico("1002", clientePessoaFisica, celular);
        ordemCartao.adicionarItem(new ItemOrdemServico("Troca de tela", 1, 400.00));

        OrdemServico ordemNaoPaga = assistencia.abrirOrdemServico("1003", clientePessoaFisica, notebook);

        ordemPix.concluir();
        ordemCartao.concluir();

        FormaPagamento pagamentoPix = new PagamentoPix();
        FormaPagamento pagamentoCartao = new PagamentoCartao();

        ordemPix.registrarPagamento(pagamentoPix);
        ordemCartao.registrarPagamento(pagamentoCartao);

        System.out.printf("Ordem 1001 paga por PIX: R$ %.2f%n", ordemPix.getValorPago());
        System.out.printf("Ordem 1002 paga por cartão: R$ %.2f%n", ordemCartao.getValorPago());
        System.out.printf("Valor base (após desconto do cliente): R$ %.2f%n",
                ordemPix.calcularValorFinal());

        System.out.println("\n=== 5. Tentativa de pagamento duplicado ===");
        try {
            ordemPix.registrarPagamento(new PagamentoCartao());
        } catch (OperacaoInvalidaException e) {
            System.out.println("Erro tratado: " + e.getMessage());
            System.out.printf("Valor pago permaneceu: R$ %.2f%n", ordemPix.getValorPago());
        }

        System.out.println("\n=== 6. Consulta por status e faturamento ===");
        System.out.println("Ordens concluídas: " + assistencia.listarOrdensPorStatus(Status.CONCLUIDA));
        System.out.println("Ordens abertas: " + assistencia.listarOrdensPorStatus(Status.ABERTA));
        System.out.printf("Faturamento efetivo: R$ %.2f%n", assistencia.calcularFaturamento());
        System.out.printf("Ordem 1003 paga? %s%n", ordemNaoPaga.isPaga() ? "sim" : "não");

        System.out.println("\n=== Funcionalidades anteriores ===");
        System.out.println("Busca da ordem 1001: " + assistencia.buscarOrdemPorId("1001"));
        System.out.println("Peça no estoque: " + assistencia.buscarPecaPorCodigo("PEC-002"));

        System.out.println("\nDemonstração concluída.");
    }
}
