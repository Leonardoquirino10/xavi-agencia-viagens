package xavi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;

public class App {
    private static final Scanner entrada = new Scanner(System.in);
    private static final List<Rota> rotas = new ArrayList<>();
    private static final List<Voo> voos = new ArrayList<>();
    private static final Map<Integer, Cliente> clientes = new LinkedHashMap<>();
    private static final Map<String, Bilhete> pendentes = new LinkedHashMap<>();
    private static final DateTimeFormatter DATA = DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    static void mostrarMenu() {
        System.out.println("XAVi — Xulambs Agência de Viagens");
        System.out.println("1 - Cadastrar cliente");
        System.out.println("2 - Gerar rotas");
        System.out.println("3 - Cadastrar voo");
        System.out.println("4 - Procurar voos");
        System.out.println("5 - Criar bilhete");
        System.out.println("6 - Comprar bilhete");
        System.out.println("0 - Sair");
    }

    static void gerarRotas() {
        if (!rotas.isEmpty()) {
            System.out.println(rotas.size() + " rotas já disponíveis.");
            return;
        }
        for (Cidade origem : Cidade.values()) {
            for (Cidade destino : Cidade.values()) {
                if (origem != destino) {
                    rotas.add(new Rota(origem, destino));
                }
            }
        }
        System.out.println(rotas.size() + " rotas geradas.");
    }

    static void procurarVoos() {
        if (voos.isEmpty()) {
            System.out.println("Nenhum voo cadastrado.");
            return;
        }
        Cidade origem = escolherCidade("Origem: ");
        Cidade destino = escolherCidade("Destino: ");
        if (origem == null || destino == null || origem == destino) {
            System.out.println("Origem e destino inválidos.");
            return;
        }
        System.out.print("Data (dd/MM/aaaa): ");
        LocalDate data;
        try {
            data = LocalDate.parse(entrada.nextLine().trim(), DATA);
        } catch (DateTimeParseException e) {
            System.out.println("Data inválida. Use dd/MM/aaaa.");
            return;
        }
        System.out.println("Voos diretos:");
        int diretos = 0;
        for (Voo voo : voos) {
            if (voo.getOrigem() == origem && voo.getDestino() == destino
                    && voo.getData().equals(data) && voo.temVaga()) {
                System.out.println(voo);
                diretos++;
            }
        }
        if (diretos == 0) {
            System.out.println("Nenhum voo direto.");
        }
        System.out.println("Com conexão:");
        int conexoes = 0;
        for (Voo primeiro : voos) {
            if (primeiro.getOrigem() != origem || !primeiro.getData().equals(data) || !primeiro.temVaga()) {
                continue;
            }
            for (Voo segundo : voos) {
                if (segundo.temVaga() && primeiro.podeSerSeguidoPor(segundo) && segundo.getDestino() == destino) {
                    System.out.println(primeiro.getCodigo() + " e depois " + segundo.getCodigo()
                            + " em " + segundo.getData().format(DATA));
                    conexoes++;
                }
            }
        }
        if (conexoes == 0) {
            System.out.println("Nenhuma conexão.");
        }
    }

    private static Cidade escolherCidade(String prompt) {
        Cidade[] cidades = Cidade.values();
        for (int i = 0; i < cidades.length; i++) {
            System.out.println((i + 1) + " - " + cidades[i].getNome());
        }
        System.out.print(prompt);
        try {
            int indice = Integer.parseInt(entrada.nextLine().trim()) - 1;
            if (indice < 0 || indice >= cidades.length) {
                return null;
            }
            return cidades[indice];
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static void cadastrarCliente() {
        try {
            System.out.print("Número de registro: ");
            int registro = Integer.parseInt(entrada.nextLine().trim());
            if (clientes.containsKey(registro)) {
                System.out.println("Registro já cadastrado.");
                return;
            }
            System.out.print("Nome: ");
            String nome = entrada.nextLine();
            System.out.print("Sobrenome: ");
            String sobrenome = entrada.nextLine();
            clientes.put(registro, new Cliente(nome, sobrenome, registro));
            System.out.println("Cliente cadastrado.");
        } catch (IllegalArgumentException e) {
            System.out.println("Cadastro inválido: " + e.getMessage());
        }
    }

    static void cadastrarVoo() {
        if (rotas.isEmpty()) {
            System.out.println("Gere as rotas antes de cadastrar voos.");
            return;
        }
        try {
            for (int i = 0; i < rotas.size(); i++) {
                System.out.println((i + 1) + " - " + rotas.get(i));
            }
            System.out.print("Escolha a rota: ");
            int indice = Integer.parseInt(entrada.nextLine().trim()) - 1;
            if (indice < 0 || indice >= rotas.size()) {
                throw new IllegalArgumentException("Opção fora da lista.");
            }
            Rota rota = rotas.get(indice);
            System.out.print("Data (dd/MM/aaaa): ");
            LocalDate data = LocalDate.parse(entrada.nextLine().trim(), DATA);
            System.out.print("Preço base (ex.: 450,50): ");
            double preco = Double.parseDouble(entrada.nextLine().trim().replace(',', '.'));
            Voo novo = new Voo(rota, data, preco);
            for (Voo voo : voos) {
                if (voo.mesmoVooEData(novo)) {
                    System.out.println("Esse voo já está cadastrado nessa data.");
                    return;
                }
            }
            voos.add(novo);
            System.out.println("Voo cadastrado: " + novo);
        } catch (DateTimeParseException e) {
            System.out.println("Data inválida. Use dd/MM/aaaa.");
        } catch (IllegalArgumentException e) {
            System.out.println("Cadastro inválido: " + e.getMessage());
        }
    }

    static void criarBilhete() {
        if (clientes.isEmpty() || voos.isEmpty()) {
            System.out.println("Cadastre um cliente e um voo primeiro.");
            return;
        }
        try {
            for (Cliente cadastrado : clientes.values()) {
                System.out.println(cadastrado);
            }
            System.out.print("Registro do cliente: ");
            Cliente cliente = clientes.get(Integer.parseInt(entrada.nextLine().trim()));
            if (cliente == null) {
                System.out.println("Cliente não encontrado.");
                return;
            }
            List<Voo> disponiveis = voos.stream().filter(Voo::temVaga).toList();
            if (disponiveis.isEmpty()) {
                System.out.println("Todos os voos estão lotados.");
                return;
            }
            for (int i = 0; i < disponiveis.size(); i++) {
                System.out.println((i + 1) + " - " + disponiveis.get(i));
            }
            System.out.print("Escolha o primeiro voo: ");
            int indice = Integer.parseInt(entrada.nextLine().trim()) - 1;
            if (indice < 0 || indice >= disponiveis.size()) {
                throw new IllegalArgumentException("Opção fora da lista.");
            }
            Voo primeiro = disponiveis.get(indice);
            Bilhete bilhete = new Bilhete(cliente, primeiro);
            while (true) {
                System.out.print("Adicionar conexão? (s/n): ");
                String resposta = entrada.nextLine().trim();
                if (resposta.equalsIgnoreCase("n")) break;
                if (!resposta.equalsIgnoreCase("s")) continue;
                System.out.print("Número do voo de conexão na lista acima: ");
                int conexao = Integer.parseInt(entrada.nextLine().trim()) - 1;
                if (conexao < 0 || conexao >= disponiveis.size()) {
                    System.out.println("Opção fora da lista.");
                    continue;
                }
                Voo proximo = disponiveis.get(conexao);
                if (!bilhete.adicionarVoo(proximo)) {
                    System.out.println("Conexão inválida. O itinerário continua igual.");
                }
            }
            pendentes.put(bilhete.getIdBilhete(), bilhete);
            System.out.println("Criado, aguardando compra: " + bilhete);
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi criado um bilhete: " + e.getMessage());
        }
    }

    static void comprarBilhete() {
        if (pendentes.isEmpty()) {
            System.out.println("Nenhum bilhete aguardando compra.");
            return;
        }
        for (Bilhete bilhete : pendentes.values()) {
            System.out.println(bilhete);
        }
        System.out.print("ID do bilhete a comprar: ");
        String id = entrada.nextLine().trim();
        Bilhete bilhete = pendentes.get(id);
        if (bilhete == null) {
            System.out.println("Bilhete pendente não encontrado.");
            return;
        }
        try {
            bilhete.getCliente().comprarBilhete(bilhete);
            pendentes.remove(id);
            System.out.println("Compra confirmada: " + bilhete);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Compra recusada: " + e.getMessage());
        }
    }

    static int lerNumero(String mensagem) {
        try {
            System.out.print(mensagem);
            return Integer.parseInt(entrada.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Número inválido.");
            return -1;
        }
    }

    static void pausa() {
        System.out.print("Digite <ENTER> para continuar");
        if (entrada.hasNextLine()) {
            entrada.nextLine();
        }
    }

    public static void main(String[] args) {
        App app = new App();
        app.main();
    }

    void main() {
        int opcao;
        do {
            mostrarMenu();
            opcao = lerNumero("Digite sua opção: ");
            switch (opcao) {
                case 1 -> cadastrarCliente();
                case 2 -> gerarRotas();
                case 3 -> cadastrarVoo();
                case 4 -> procurarVoos();
                case 5 -> criarBilhete();
                case 6 -> comprarBilhete();
                case 0 -> System.out.println("Encerrando!");
                default -> System.out.println("Opção inválida");
            }
            pausa();
        } while (opcao != 0);
    }
}
