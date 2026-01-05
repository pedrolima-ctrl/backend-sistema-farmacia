# Atualização de Modelagem - Tabela Estoque

## O que foi implementado

Foi criada uma nova tabela `estoque` para controlar o saldo atual consolidado de cada medicamento, mantendo o histórico de movimentações na tabela `movimentacoes_estoque`.

## Nova Entidade: Estoque

### Estrutura da Tabela
- `id` (PK)
- `medicamento_id` (FK, UNIQUE) - Cada medicamento tem exatamente UM registro
- `quantidade_atual` (NOT NULL, >= 0) - Saldo atual do medicamento
- `data_atualizacao` (NOT NULL) - Data da última atualização

### Regras
- Cada medicamento possui exatamente UM registro de estoque
- Quantidade nunca pode ser negativa
- Estoque representa o saldo atual consolidado

## Alterações Implementadas

### 1. EstoqueService
- **Entrada de estoque**: Atualiza `quantidade_atual` na tabela `estoque` e registra movimentação
- **Saída de estoque**: Diminui `quantidade_atual`, valida saldo disponível e registra movimentação
- Método `diminuirEstoque()` para uso em vendas

### 2. VendaService
- Validação de estoque agora usa a tabela `estoque`
- Após criar a venda, atualiza a tabela `estoque` e registra movimentação

### 3. AlertaService
- `buscarEstoqueBaixo()` agora busca da tabela `estoque`
- Considera apenas medicamentos ativos
- Retorna medicamentos com `quantidade_atual < limite configurável` (padrão: 10)

### 4. MedicamentoService
- Ao criar um novo medicamento, cria automaticamente o registro de estoque correspondente

### 5. DataInitializer
- Criado método `criarRegistrosEstoque()` que cria registros para todos os medicamentos
- Ajustado para usar a tabela `estoque` nas vendas

### 6. EstoqueMigration
- Migration criada para popular estoque de medicamentos já existentes no banco
- Executa automaticamente antes do DataInitializer
- Cria registros de estoque para medicamentos que ainda não possuem

## Como Funciona

### Fluxo de Entrada de Estoque
1. Valida medicamento
2. Busca ou cria registro na tabela `estoque`
3. Aumenta `quantidade_atual`
4. Registra movimentação em `movimentacoes_estoque`

### Fluxo de Saída de Estoque
1. Valida medicamento
2. Busca registro na tabela `estoque`
3. Valida saldo disponível
4. Diminui `quantidade_atual`
5. Registra movimentação em `movimentacoes_estoque`

### Fluxo de Venda
1. Valida cliente e medicamentos
2. Valida estoque na tabela `estoque`
3. Cria venda e itens
4. Após salvar venda, atualiza tabela `estoque` para cada item
5. Registra movimentações de saída

### Alertas de Estoque Baixo
- Busca diretamente da tabela `estoque`
- Filtra apenas medicamentos ativos
- Retorna quando `quantidade_atual < limite` (padrão: 10)

## Endpoints no Swagger

Todos os endpoints continuam funcionando:
- `POST /estoque/entrada` - Atualiza tabela estoque + registra movimentação
- `POST /estoque/saida` - Atualiza tabela estoque + registra movimentação
- `GET /estoque/{medicamentoId}` - Lista movimentações (histórico)
- `GET /alertas/estoque-baixo` - Busca da tabela estoque (AGORA FUNCIONA!)
- `GET /alertas/validade-proxima` - Continua funcionando normalmente
- `POST /vendas` - Valida e atualiza tabela estoque

## Migração de Dados Existentes

Se você já tem dados no banco:
1. A aplicação detecta medicamentos sem registro de estoque
2. Cria automaticamente registros de estoque para eles
3. Usa a quantidade do campo `quantidade_estoque` do medicamento como inicial

## Validação

Após reiniciar a aplicação:
1. A tabela `estoque` aparecerá no pgAdmin 4
2. Todos os medicamentos terão registro na tabela `estoque`
3. O endpoint `GET /alertas/estoque-baixo` retornará dados corretamente
4. Todas as operações de estoque funcionarão normalmente

## Notas Importantes

- A tabela `medicamentos` mantém o campo `quantidade_estoque` por compatibilidade
- O sistema usa exclusivamente a tabela `estoque` para controle de saldo
- Histórico de movimentações continua sendo mantido em `movimentacoes_estoque`
- Nenhuma tabela existente foi removida ou alterada estruturalmente

