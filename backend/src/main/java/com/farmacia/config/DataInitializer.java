package com.farmacia.config;

import com.farmacia.entity.*;
import com.farmacia.repository.*;
import com.farmacia.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private MedicamentoRepository medicamentoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @Autowired
    private EstoqueRepository estoqueRepository;

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ItemVendaRepository itemVendaRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    @Transactional
    public CommandLineRunner initData() {
        return args -> {
            // Verificar se já existem dados
            if (categoriaRepository.count() > 0) {
                System.out.println("Banco de dados já possui dados. Pulando inicialização.");
                return;
            }

            System.out.println("=== INICIANDO POPULAÇÃO DO BANCO DE DADOS ===");

            // 1. Criar Categorias
            List<Categoria> categorias = criarCategorias();
            System.out.println("✓ " + categorias.size() + " categorias criadas");

            // 2. Criar Medicamentos
            List<Medicamento> medicamentos = criarMedicamentos(categorias);
            System.out.println("✓ " + medicamentos.size() + " medicamentos criados");

            // 3. Criar Registros de Estoque
            criarRegistrosEstoque(medicamentos);
            System.out.println("✓ Registros de estoque criados");

            // 4. Criar Movimentações de Estoque
            criarMovimentacoesEstoque(medicamentos);
            System.out.println("✓ Movimentações de estoque criadas");

            // 5. Criar Clientes
            List<Cliente> clientes = criarClientes();
            System.out.println("✓ " + clientes.size() + " clientes criados");

            // 6. Criar Vendas
            criarVendas(clientes, medicamentos);
            System.out.println("✓ Vendas criadas");

            // 7. Criar Usuários
            criarUsuarios();
            System.out.println("✓ Usuários criados");

            System.out.println("=== POPULAÇÃO CONCLUÍDA COM SUCESSO ===");
            System.out.println("\nUsuários disponíveis para autenticação:");
            System.out.println("  - Username: admin | Senha: admin123");
            System.out.println("  - Username: usuario | Senha: user123");
        };
    }

    private List<Categoria> criarCategorias() {
        List<Categoria> categorias = new ArrayList<>();

        String[] nomesCategorias = {
            "Analgésicos",
            "Antibióticos",
            "Anti-inflamatórios",
            "Vitaminas",
            "Higiene e Cuidados Pessoais"
        };

        for (String nome : nomesCategorias) {
            Categoria categoria = new Categoria();
            categoria.setNome(nome);
            categoria = categoriaRepository.save(categoria);
            categorias.add(categoria);
        }

        return categorias;
    }

    private List<Medicamento> criarMedicamentos(List<Categoria> categorias) {
        List<Medicamento> medicamentos = new ArrayList<>();
        LocalDate hoje = LocalDate.now();

        // Medicamentos com diferentes características
        MedicamentoData[] dadosMedicamentos = {
            // Analgésicos - alguns com estoque baixo
            new MedicamentoData("Paracetamol 500mg", "Analgésico e antitérmico", new BigDecimal("15.90"), 5, hoje.plusMonths(12), true, categorias.get(0)),
            new MedicamentoData("Dipirona 1g", "Analgésico, antitérmico e antiespasmódico", new BigDecimal("12.50"), 8, hoje.plusMonths(18), true, categorias.get(0)),
            new MedicamentoData("Ibuprofeno 400mg", "Analgésico e antitérmico", new BigDecimal("18.75"), 25, hoje.plusMonths(24), true, categorias.get(0)),
            
            // Antibióticos - alguns próximos da validade
            new MedicamentoData("Amoxicilina 500mg", "Antibiótico de amplo espectro", new BigDecimal("28.90"), 15, hoje.plusDays(25), true, categorias.get(1)),
            new MedicamentoData("Azitromicina 500mg", "Antibiótico macrolídeo", new BigDecimal("35.50"), 20, hoje.plusMonths(6), true, categorias.get(1)),
            new MedicamentoData("Cefalexina 500mg", "Antibiótico beta-lactâmico", new BigDecimal("32.00"), 12, hoje.plusDays(20), true, categorias.get(1)),
            
            // Anti-inflamatórios
            new MedicamentoData("Naproxeno 500mg", "Anti-inflamatório não esteroidal", new BigDecimal("22.40"), 30, hoje.plusMonths(15), true, categorias.get(2)),
            new MedicamentoData("Diclofenaco 50mg", "Anti-inflamatório e analgésico", new BigDecimal("19.90"), 7, hoje.plusMonths(18), true, categorias.get(2)),
            new MedicamentoData("Nimesulida 100mg", "Anti-inflamatório não esteroidal", new BigDecimal("24.50"), 35, hoje.plusMonths(12), true, categorias.get(2)),
            
            // Vitaminas
            new MedicamentoData("Vitamina C 1g", "Suplemento vitamínico", new BigDecimal("16.80"), 40, hoje.plusMonths(24), true, categorias.get(3)),
            new MedicamentoData("Vitamina D 2000UI", "Suplemento de vitamina D", new BigDecimal("25.90"), 6, hoje.plusMonths(18), true, categorias.get(3)),
            new MedicamentoData("Complexo B", "Suplemento de vitaminas do complexo B", new BigDecimal("28.00"), 22, hoje.plusMonths(20), true, categorias.get(3)),
            
            // Higiene - alguns inativos
            new MedicamentoData("Sabonete Antisséptico", "Higiene pessoal antisséptica", new BigDecimal("8.90"), 45, hoje.plusMonths(36), true, categorias.get(4)),
            new MedicamentoData("Álcool Gel 70%", "Desinfetante para mãos", new BigDecimal("12.50"), 3, hoje.plusMonths(30), false, categorias.get(4)),
            new MedicamentoData("Protetor Solar FPS 50", "Proteção solar", new BigDecimal("42.90"), 18, hoje.plusMonths(24), true, categorias.get(4)),
        };

        for (MedicamentoData data : dadosMedicamentos) {
            Medicamento medicamento = new Medicamento();
            medicamento.setNome(data.nome);
            medicamento.setDescricao(data.descricao);
            medicamento.setPreco(data.preco);
            medicamento.setQuantidadeEstoque(data.quantidadeEstoque);
            medicamento.setDataValidade(data.dataValidade);
            medicamento.setAtivo(data.ativo);
            medicamento.setCategoria(data.categoria);
            medicamento.setDeleted(false);
            
            medicamento = medicamentoRepository.save(medicamento);
            medicamentos.add(medicamento);
        }

        return medicamentos;
    }

    private void criarRegistrosEstoque(List<Medicamento> medicamentos) {
        for (Medicamento medicamento : medicamentos) {
            // Criar registro de estoque inicial
            com.farmacia.entity.Estoque estoque = new com.farmacia.entity.Estoque();
            estoque.setMedicamento(medicamento);
            // Quantidade inicial baseada no estoque inicial do medicamento
            estoque.setQuantidadeAtual(medicamento.getQuantidadeEstoque());
            estoqueRepository.save(estoque);
        }
    }

    private void criarMovimentacoesEstoque(List<Medicamento> medicamentos) {
        for (Medicamento medicamento : medicamentos) {
            // Buscar registro de estoque
            com.farmacia.entity.Estoque estoque = estoqueRepository.findByMedicamentoId(medicamento.getId())
                    .orElseThrow(() -> new RuntimeException("Estoque não encontrado para medicamento: " + medicamento.getId()));

            // Criar movimentação de entrada inicial (aumenta o estoque)
            Integer quantidadeEntrada = 50;
            MovimentacaoEstoque entrada = new MovimentacaoEstoque();
            entrada.setMedicamento(medicamento);
            entrada.setTipo(MovimentacaoEstoque.TipoMovimentacao.ENTRADA);
            entrada.setQuantidade(quantidadeEntrada);
            entrada.setObservacao("Entrada inicial de estoque");
            entrada.setDataMovimentacao(LocalDateTime.now().minusDays(30));
            movimentacaoEstoqueRepository.save(entrada);

            // Atualizar estoque consolidado
            estoque.setQuantidadeAtual(estoque.getQuantidadeAtual() + quantidadeEntrada);
            estoqueRepository.save(estoque);

            // Algumas saídas para alguns medicamentos (apenas se tiver estoque suficiente)
            if (medicamento.getId() % 3 == 0 && estoque.getQuantidadeAtual() >= 10) {
                MovimentacaoEstoque saida = new MovimentacaoEstoque();
                saida.setMedicamento(medicamento);
                saida.setTipo(MovimentacaoEstoque.TipoMovimentacao.SAIDA);
                saida.setQuantidade(10);
                saida.setObservacao("Saída para reposição de prateleira");
                saida.setDataMovimentacao(LocalDateTime.now().minusDays(15));
                movimentacaoEstoqueRepository.save(saida);

                estoque.setQuantidadeAtual(estoque.getQuantidadeAtual() - 10);
                estoqueRepository.save(estoque);
            }
        }
    }

    private List<Cliente> criarClientes() {
        List<Cliente> clientes = new ArrayList<>();
        LocalDate hoje = LocalDate.now();

        String[][] dadosClientes = {
            {"Maria Silva", "12345678901", "maria.silva@email.com", "1985-03-15"},
            {"João Santos", "23456789012", "joao.santos@email.com", "1990-07-22"},
            {"Ana Costa", "34567890123", "ana.costa@email.com", "1988-11-08"},
            {"Pedro Oliveira", "45678901234", "pedro.oliveira@email.com", "1992-05-30"},
            {"Juliana Ferreira", "56789012345", "juliana.ferreira@email.com", "1987-09-14"},
            {"Carlos Souza", "67890123456", "carlos.souza@email.com", "1995-01-20"},
            {"Fernanda Lima", "78901234567", "fernanda.lima@email.com", "1991-12-03"},
            {"Ricardo Alves", "89012345678", "ricardo.alves@email.com", "1986-06-18"},
            {"Patricia Rocha", "90123456789", "patricia.rocha@email.com", "1993-04-25"},
            {"Bruno Martins", "01234567890", "bruno.martins@email.com", "1989-08-10"}
        };

        for (String[] dados : dadosClientes) {
            Cliente cliente = new Cliente();
            cliente.setNome(dados[0]);
            cliente.setCpf(dados[1]);
            cliente.setEmail(dados[2]);
            cliente.setDataNascimento(LocalDate.parse(dados[3]));
            
            cliente = clienteRepository.save(cliente);
            clientes.add(cliente);
        }

        return clientes;
    }

    private void criarVendas(List<Cliente> clientes, List<Medicamento> medicamentos) {
        // Filtrar apenas medicamentos ativos e não vencidos com estoque suficiente
        List<Medicamento> medicamentosDisponiveis = medicamentos.stream()
                .filter(m -> m.getAtivo() && !m.getDeleted())
                .filter(m -> m.getDataValidade().isAfter(LocalDate.now()))
                .filter(m -> {
                    com.farmacia.entity.Estoque estoque = estoqueRepository.findByMedicamentoId(m.getId()).orElse(null);
                    return estoque != null && estoque.getQuantidadeAtual() > 0;
                })
                .toList();

        if (medicamentosDisponiveis.isEmpty()) {
            System.out.println("Aviso: Nenhum medicamento disponível para criar vendas");
            return;
        }

        // Venda 1
        criarVenda(clientes.get(0), medicamentosDisponiveis.get(0), 2);
        criarVenda(clientes.get(1), medicamentosDisponiveis.get(1), 1);
        criarVenda(clientes.get(2), List.of(medicamentosDisponiveis.get(2), medicamentosDisponiveis.get(3)), List.of(1, 2));
        criarVenda(clientes.get(3), medicamentosDisponiveis.get(4), 3);
        
        // Venda 5 - com múltiplos itens
        if (medicamentosDisponiveis.size() >= 3) {
            criarVenda(clientes.get(4), List.of(medicamentosDisponiveis.get(5), medicamentosDisponiveis.get(6), medicamentosDisponiveis.get(7)), List.of(1, 1, 2));
        }
    }

    private void criarVenda(Cliente cliente, Medicamento medicamento, Integer quantidade) {
        criarVenda(cliente, List.of(medicamento), List.of(quantidade));
    }

    private void criarVenda(Cliente cliente, List<Medicamento> medicamentosVenda, List<Integer> quantidades) {
        Venda venda = new Venda();
        venda.setCliente(cliente);
        venda.setDataVenda(LocalDateTime.now().minusDays((int)(Math.random() * 30)));

        List<ItemVenda> itens = new ArrayList<>();
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (int i = 0; i < medicamentosVenda.size(); i++) {
            Medicamento medicamento = medicamentosVenda.get(i);
            Integer quantidade = quantidades.get(i);

            // Verificar estoque na tabela estoque
            com.farmacia.entity.Estoque estoque = estoqueRepository.findByMedicamentoId(medicamento.getId()).orElse(null);
            if (estoque == null || estoque.getQuantidadeAtual() < quantidade) {
                continue; // Pular se não tiver estoque suficiente
            }

            ItemVenda item = new ItemVenda();
            item.setVenda(venda);
            item.setMedicamento(medicamento);
            item.setQuantidade(quantidade);
            item.setPrecoUnitario(medicamento.getPreco());
            itens.add(item);

            BigDecimal subtotal = medicamento.getPreco().multiply(BigDecimal.valueOf(quantidade));
            valorTotal = valorTotal.add(subtotal);

            // Atualizar estoque consolidado
            estoque.setQuantidadeAtual(estoque.getQuantidadeAtual() - quantidade);
            estoqueRepository.save(estoque);

            // Registrar movimentação
            MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
            movimentacao.setMedicamento(medicamento);
            movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.SAIDA);
            movimentacao.setQuantidade(quantidade);
            movimentacao.setObservacao("Saída automática por venda");
            movimentacaoEstoqueRepository.save(movimentacao);
        }

        if (itens.isEmpty()) {
            return; // Não criar venda sem itens
        }

        venda.setItens(itens);
        venda.setValorTotal(valorTotal);
        venda = vendaRepository.save(venda);

        // Salvar itens
        for (ItemVenda item : itens) {
            itemVendaRepository.save(item);
        }
    }

    private void criarUsuarios() {
        try {
            usuarioService.criar("admin", "admin123");
            usuarioService.criar("usuario", "user123");
        } catch (Exception e) {
            System.out.println("Aviso: " + e.getMessage());
        }
    }

    // Classe auxiliar para dados de medicamentos
    private static class MedicamentoData {
        String nome;
        String descricao;
        BigDecimal preco;
        Integer quantidadeEstoque;
        LocalDate dataValidade;
        Boolean ativo;
        Categoria categoria;

        MedicamentoData(String nome, String descricao, BigDecimal preco, Integer quantidadeEstoque,
                       LocalDate dataValidade, Boolean ativo, Categoria categoria) {
            this.nome = nome;
            this.descricao = descricao;
            this.preco = preco;
            this.quantidadeEstoque = quantidadeEstoque;
            this.dataValidade = dataValidade;
            this.ativo = ativo;
            this.categoria = categoria;
        }
    }
}

