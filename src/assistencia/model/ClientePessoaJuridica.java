package assistencia.model;

public class ClientePessoaJuridica extends Cliente{
    //Atributos
    private final String cnpj;
    private String razaoSocial;

    //Construtor com super(para aproveitar as validações da classe mãe)
    public ClientePessoaJuridica( int id, String nome, String email, String telefone, String cnpj, String razao) {
        super(id, nome, email, telefone);
        if (cnpj == null || cnpj.isBlank()){
            throw new IllegalArgumentException("CNPJ inválido");
        }
        if (razao == null || razao.isBlank()){
            throw new IllegalArgumentException("Razao social inválida");
        }
        this.cnpj = cnpj;
        this.razaoSocial = razao;
    }

    //Gets
    public String getCnpj() {
        return cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    //Sets
    public void setRazaoSocial(String razao) {
        if(razao == null || razao.isBlank()){
            throw new IllegalArgumentException("Razao social inválida");
        }
        this.razaoSocial = razao;
    }

    //Implementação dos Metodos da classe mãe
    @Override
    public String getTipo(){
        return "Pessoa Juridica";
    }
    

    @Override 
    public double getDescontoPercentual(){
        return 5.0;
    }

    @Override
    public String toString(){
        return super.toString() + " | CNPJ: " + cnpj + " | Razão social: " + razaoSocial;
    }
}
