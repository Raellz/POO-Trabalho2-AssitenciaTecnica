package assistencia.app;

import assistencia.model.Cliente;
import assistencia.model.ClientePessoaFisica;
import assistencia.model.Equipamento;
import assistencia.model.Especialidade;
import assistencia.model.EstoqueInsuficienteException;
import assistencia.model.ItemOrdemServico;
import assistencia.model.OperacaoInvalidaException;
import assistencia.model.OrdemServico;
import assistencia.model.Tecnico;
import assistencia.model.TipoEquipamento;
import assistencia.service.AssistenciaTecnica;

public class ErrosApp {
    public static void main(String[] args) {
        AssistenciaTecnica assistencia = new AssistenciaTecnica();
        Cliente cliente = new ClientePessoaFisica(
                1, "Ana Silva", "ana@email.com", "35999990000", "123.456.789-00");
        Tecnico tecnicoAtivo = new Tecnico(1, "Carlos", Especialidade.NOTEBOOK);
        Tecnico tecnicoInativo = new Tecnico(2, "Paulo", Especialidade.DESKTOP);
        tecnicoInativo.desativar();

        Equipamento equipamento = new Equipamento(
                1, TipoEquipamento.NOTEBOOK, "Lenovo", "ThinkPad", "Não liga");
        assistencia.cadastrarCliente(cliente);
        assistencia.cadastrarTecnico(tecnicoAtivo);
        assistencia.cadastrarTecnico(tecnicoInativo);
        assistencia.cadastrarEquipamento(equipamento);

        System.out.println("=== Exemplos de validações e erros ===");
        esperarFalha("Não cadastrar cliente com nome vazio", () ->
                new ClientePessoaFisica(2, " ", "invalido@email.com", "35988880000", "111"));

        OrdemServico ordemSemItens = assistencia.abrirOrdemServico(
                "1001", cliente, equipamento);
        ordemSemItens.iniciarAtendimento();
        esperarFalha("Não concluir ordem sem itens", ordemSemItens::concluir);

        OrdemServico ordemTecnicoInativo = assistencia.abrirOrdemServico(
                "1002", cliente, equipamento);
        esperarFalha("Não atribuir técnico inativo", () ->
                ordemTecnicoInativo.setTecnico(tecnicoInativo));
        tecnicoAtivo.desativar();
        esperarFalha("Não iniciar atendimento com técnico inativo",
                ordemTecnicoInativo::iniciarAtendimento);
        esperarFalha("Não adicionar item com técnico inativo", () ->
                ordemTecnicoInativo.adicionarItem(
                        new ItemOrdemServico("Diagnóstico", 1, 100.00)));
        tecnicoAtivo.ativar();

        OrdemServico ordemConcluida = assistencia.abrirOrdemServico(
                "1003", cliente, equipamento);
        ordemConcluida.adicionarItem(new ItemOrdemServico("Diagnóstico", 1, 100.00));
        ordemConcluida.concluir();
        esperarFalha("Não adicionar item a uma ordem concluída", () ->
                ordemConcluida.adicionarItem(
                        new ItemOrdemServico("Serviço extra", 1, 50.00)));

        OrdemServico ordemCancelada = assistencia.abrirOrdemServico(
                "1004", cliente, equipamento);
        ordemCancelada.cancelar();
        esperarFalha("Não concluir ordem cancelada", ordemCancelada::concluir);
        esperarFalha("Não adicionar item a uma ordem cancelada", () ->
                ordemCancelada.adicionarItem(
                        new ItemOrdemServico("Serviço extra", 1, 50.00)));

        AssistenciaTecnica assistenciaSemTecnicoAtivo = new AssistenciaTecnica();
        assistenciaSemTecnicoAtivo.cadastrarCliente(cliente);
        assistenciaSemTecnicoAtivo.cadastrarEquipamento(equipamento);
        assistenciaSemTecnicoAtivo.cadastrarTecnico(tecnicoInativo);
        esperarFalha("Não abrir ordem sem técnico ativo", () ->
                assistenciaSemTecnicoAtivo.abrirOrdemServico(
                        "9001", cliente, equipamento));
    }

    private static void esperarFalha(String cenario, Runnable acao) {
        try {
            acao.run();
            throw new AssertionError("A validação não impediu o cenário inválido: " + cenario);
        } catch (IllegalArgumentException | IllegalStateException
                | OperacaoInvalidaException | EstoqueInsuficienteException e) {
            System.out.println("Bloqueado como esperado - " + cenario + ": " + e.getMessage());
        }
    }
}
