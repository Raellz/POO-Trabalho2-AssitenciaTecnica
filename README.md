# Sistema de Gestão de Ordens de Serviço

Projeto acadêmico da disciplina GCT052 — Programação Orientada a Objetos. O programa demonstra o controle de clientes, técnicos, equipamentos e ordens de serviço de uma assistência técnica.

## Objetivos

- Aplicar classes, objetos, atributos, métodos e construtores.
- Praticar encapsulamento, validação, associação, agregação e composição.
- Demonstrar herança e polimorfismo por meio dos tipos de cliente.
- Controlar o ciclo de vida de uma ordem de serviço e impedir operações inválidas.
- Aplicar `Map`, `Generics`, interfaces, polimorfismo e exceções personalizadas.

## Requisitos

- JDK 11 ou superior.
- Não são necessárias bibliotecas externas, banco de dados ou interface gráfica.

## Como compilar e executar

Abra o PowerShell na pasta raiz do projeto e execute:

```powershell
$classes = Join-Path $env:TEMP "assistencia-tecnica-classes"
New-Item -ItemType Directory -Force -Path $classes | Out-Null
$fontes = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d $classes $fontes
if ($LASTEXITCODE -eq 0) {
    java -cp $classes assistencia.app.App
}
```

O `App` executa o fluxo normal com dados de exemplo. Para executar separadamente os cenários inválidos e suas validações, use `assistencia.app.ErrosApp`. Os dados são criados novamente a cada execução; não há armazenamento persistente.

## Funcionalidades

- Cadastro de clientes pessoa física e jurídica, técnicos e equipamentos.
- Prevenção de IDs/códigos duplicados nos cadastros.
- Busca de clientes, técnicos, equipamentos e ordens de serviço por identificador.
- Cadastro, consulta e reposição de peças em estoque com `Map<String, Peca>`.
- Utilização de peças em ordens e atualização automática do estoque.
- Pagamento por PIX com 5% de desconto adicional e pagamento por cartão.
- Registro de uma única forma de pagamento para ordens concluídas.
- Consulta de ordens por status e cálculo do faturamento efetivamente pago.
- Exceções personalizadas para cadastros duplicados, estoque insuficiente e operações inválidas.
- Abertura e listagem de ordens abertas e concluídas.
- Atribuição de técnico ativo à ordem.
- Inclusão de itens de serviço; ao adicionar o primeiro item, a ordem passa automaticamente de `ABERTA` para `EM_ANDAMENTO`.
- Cálculo de valor bruto, desconto e valor final.
- Início, conclusão e cancelamento de ordens, com validação das transições.
- Demonstração de polimorfismo nos tipos e descontos de clientes.

## Regras de negócio demonstradas

- Os dados obrigatórios são validados pelos construtores dos modelos.
- Identificadores devem ser positivos; um cadastro não aceita ID/código repetido.
- Uma ordem só pode ser aberta com cliente e equipamento cadastrados e pelo menos um técnico ativo. Ao abri-la, o sistema atribui o primeiro técnico ativo cadastrado; enquanto estiver aberta, outro técnico ativo pode ser atribuído.
- Técnicos inativos não podem ser atribuídos a uma ordem nem iniciar um atendimento.
- Uma ordem começa como `ABERTA`; ao receber o primeiro item, passa automaticamente para `EM_ANDAMENTO`. Uma ordem aberta também pode ser cancelada; uma ordem em andamento pode ser `CONCLUIDA` ou `CANCELADA`.
- Uma ordem cancelada não pode ser concluída nem receber itens. Uma ordem concluída também não recebe novos itens.
- Itens podem ser adicionados enquanto a ordem estiver aberta ou em andamento. O primeiro item inicia o atendimento, desde que o técnico esteja ativo.
- Para concluir uma ordem, ela deve possuir pelo menos um item de serviço.
- Os itens são compostos pela ordem e não podem ser alterados pela lista retornada pelo getter.
- O código de um equipamento é definido na criação e não pode ser alterado.
- Cliente pessoa física recebe desconto de 0%; cliente pessoa jurídica recebe desconto de 5%.
- O valor bruto é a soma dos subtotais dos itens; o desconto é calculado conforme o tipo de cliente; o valor final é o valor bruto menos o desconto.
- O valor bruto também inclui os subtotais das peças utilizadas.
- Uma peça não pode ser usada em quantidade maior que a disponível no estoque.
- Uma ordem concluída ou cancelada não recebe peças.
- O pagamento só é permitido uma vez e somente para uma ordem concluída.
- O faturamento soma apenas o valor efetivamente pago das ordens pagas.

## Demonstração e casos de teste

O `App` demonstra os seis cenários exigidos pelo Projeto Final:

1. Cadastro de duas peças, consulta e tentativa de cadastro duplicado.
2. Utilização de uma peça em uma ordem e redução do estoque.
3. Tentativa de utilizar peças além do disponível, mantendo o estoque inalterado.
4. Conclusão de ordens e pagamentos por PIX e cartão.
5. Tentativa de pagamento duplicado.
6. Listagem das ordens por status e cálculo do faturamento pago.

`ErrosApp` demonstra também os cenários anteriores do Projeto 02:

1. Rejeição de cliente com nome vazio.
2. Cadastro de pelo menos dois clientes, dois técnicos e dois equipamentos.
3. Abertura de ordens e atribuição de técnico.
4. Rejeição de atribuição de técnico inativo e de abertura sem técnico ativo.
5. Rejeição de início de atendimento quando o técnico foi desativado.
6. Inclusão de itens e cálculo de subtotal, valor bruto, desconto e valor final.
7. Rejeição de conclusão de ordem sem itens.
8. Conclusão de ordem com itens e rejeição de item em ordem concluída.
9. Cancelamento de ordem aberta e rejeição de conclusão ou inclusão de itens em ordem cancelada.
10. Rejeição de abertura sem técnico ativo.

O fluxo normal também demonstra buscas, listagens, cálculos e polimorfismo: cada subtipo de cliente informa seu tipo e percentual de desconto.

Exemplo dos cálculos exibidos para a ordem da pessoa jurídica:

```text
Valor bruto:   R$ 600,00
Desconto (5%): R$  30,00
Valor final:   R$ 570,00
```

Quando uma validação inválida não é bloqueada, a demonstração lança `AssertionError`, indicando que o cenário não passou.

## Organização do código

```text
src/
└── assistencia/
    ├── app/
    │   └── App.java
    │   └── ErrosApp.java
    ├── model/
    │   ├── CadastroDuplicadoException.java
    │   ├── Cliente.java
    │   ├── ClientePessoaFisica.java
    │   ├── ClientePessoaJuridica.java
    │   ├── Equipamento.java
    │   ├── Especialidade.java
    │   ├── EstoqueInsuficienteException.java
    │   ├── FormaPagamento.java
    │   ├── ItemPeca.java
    │   ├── ItemOrdemServico.java
    │   ├── OperacaoInvalidaException.java
    │   ├── OrdemServico.java
    │   ├── PagamentoCartao.java
    │   ├── PagamentoPix.java
    │   ├── Peca.java
    │   ├── Status.java
    │   ├── Tecnico.java
    │   └── TipoEquipamento.java
    └── service/
        └── AssistenciaTecnica.java
```

### Classes e relacionamentos

- `Cliente` é abstrata; `ClientePessoaFisica` e `ClientePessoaJuridica` herdam dela e sobrescrevem o tipo e o percentual de desconto.
- `AssistenciaTecnica` agrega as listas de clientes, técnicos, equipamentos e ordens.
- `AssistenciaTecnica` utiliza `Map<String, Peca>` para peças e `Map<String, OrdemServico>` para ordens.
- Cada `OrdemServico` referencia um cliente, um equipamento e um técnico, e compõe sua lista de `ItemOrdemServico`.
- `OrdemServico` também compõe sua lista de `ItemPeca` e registra uma `FormaPagamento`.
- `PagamentoPix` aplica 5% de desconto; `PagamentoCartao` não aplica desconto adicional.
- `Status`, `Especialidade` e `TipoEquipamento` representam conjuntos definidos de opções por meio de enums.

Representação resumida:

```text
Cliente <|-- ClientePessoaFisica
Cliente <|-- ClientePessoaJuridica

AssistenciaTecnica o-- Cliente
AssistenciaTecnica o-- Tecnico
AssistenciaTecnica o-- Equipamento
AssistenciaTecnica o-- OrdemServico

OrdemServico --> Cliente
OrdemServico --> Tecnico
OrdemServico --> Equipamento
OrdemServico *-- ItemOrdemServico
OrdemServico *-- ItemPeca
OrdemServico --> FormaPagamento

FormaPagamento <|.. PagamentoPix
FormaPagamento <|.. PagamentoCartao

AssistenciaTecnica o-- Peca
Peca <-- ItemPeca
```

O enunciado completo do projeto está em [GCT052_POO_projeto003.pdf](./GCT052_POO_projeto003.pdf).
