package assistencia.model;

public class ClientePessoaFisica extends Cliente {
    //Atributos 
    private final String cpf;

    //Construtor com super(para aproveitar as validações da classe mãe)
    public ClientePessoaFisica( int id, String nome, String email, String telefone, String cpf) {
        super(id, nome, email, telefone);
        if (cpf == null || cpf.isBlank()){
            throw new IllegalArgumentException("Cpf inválido");
        }
        this.cpf = cpf;
    }

    //Gets
    public String getCpf(){
        return cpf;
    }

    //Implementação dos Metodos da classe mãe
    @Override
    public String getTipo(){
        return "Pessoa Física";
    }
    @Override 
    public double getDescontoPercentual(){
        return 0.0;
    }

    @Override
    public String toString(){
        return super.toString() + " | CPF: " + cpf;
    }
    
}