# Dados Populados no Banco de Dados

Este documento descreve os dados que são automaticamente criados quando a aplicação inicia pela primeira vez.

## Categorias (5)

1. Analgésicos
2. Antibióticos
3. Anti-inflamatórios
4. Vitaminas
5. Higiene e Cuidados Pessoais

## Medicamentos (15)

### Analgésicos
- Paracetamol 500mg - R$ 15,90 - Estoque: 5 (baixo)
- Dipirona 1g - R$ 12,50 - Estoque: 8 (baixo)
- Ibuprofeno 400mg - R$ 18,75 - Estoque: 25

### Antibióticos (alguns próximos da validade)
- Amoxicilina 500mg - R$ 28,90 - Estoque: 15 - Validade: 25 dias
- Azitromicina 500mg - R$ 35,50 - Estoque: 20
- Cefalexina 500mg - R$ 32,00 - Estoque: 12 - Validade: 20 dias

### Anti-inflamatórios
- Naproxeno 500mg - R$ 22,40 - Estoque: 30
- Diclofenaco 50mg - R$ 19,90 - Estoque: 7 (baixo)
- Nimesulida 100mg - R$ 24,50 - Estoque: 35

### Vitaminas
- Vitamina C 1g - R$ 16,80 - Estoque: 40
- Vitamina D 2000UI - R$ 25,90 - Estoque: 6 (baixo)
- Complexo B - R$ 28,00 - Estoque: 22

### Higiene e Cuidados Pessoais
- Sabonete Antisséptico - R$ 8,90 - Estoque: 45
- Álcool Gel 70% - R$ 12,50 - Estoque: 3 (baixo) - **INATIVO**
- Protetor Solar FPS 50 - R$ 42,90 - Estoque: 18

**Nota:** Após a criação inicial, cada medicamento recebe +50 unidades através de movimentação de entrada, aumentando o estoque.

## Clientes (10)

Todos os clientes têm mais de 18 anos e CPFs válidos:

1. Maria Silva - CPF: 12345678901
2. João Santos - CPF: 23456789012
3. Ana Costa - CPF: 34567890123
4. Pedro Oliveira - CPF: 45678901234
5. Juliana Ferreira - CPF: 56789012345
6. Carlos Souza - CPF: 67890123456
7. Fernanda Lima - CPF: 78901234567
8. Ricardo Alves - CPF: 89012345678
9. Patricia Rocha - CPF: 90123456789
10. Bruno Martins - CPF: 01234567890

## Movimentações de Estoque

- Cada medicamento recebe uma movimentação de ENTRADA de 50 unidades
- Alguns medicamentos recebem uma movimentação de SAÍDA de 10 unidades

## Vendas (5+)

São criadas vendas respeitando todas as regras de negócio:
- Apenas medicamentos ativos
- Apenas medicamentos não vencidos
- Apenas com estoque suficiente
- Preço unitário igual ao preço atual do medicamento
- Estoque atualizado automaticamente

## Usuários (2)

1. **admin**
   - Username: admin
   - Senha: admin123
   - Senha criptografada com BCrypt

2. **usuario**
   - Username: usuario
   - Senha: user123
   - Senha criptografada com BCrypt

## Validação no Swagger

Todos os dados podem ser validados através dos seguintes endpoints:

- `GET /categorias` - Lista todas as categorias
- `GET /medicamentos` - Lista todos os medicamentos
- `GET /medicamentos/{id}` - Busca medicamento específico
- `GET /clientes` - Lista todos os clientes
- `GET /clientes/{id}` - Busca cliente específico
- `GET /estoque/{medicamentoId}` - Movimentações de estoque
- `GET /vendas` - Lista todas as vendas
- `GET /vendas/{id}` - Busca venda específica
- `GET /vendas/cliente/{clienteId}` - Vendas por cliente
- `GET /alertas/estoque-baixo` - Medicamentos com estoque baixo
- `GET /alertas/validade-proxima` - Medicamentos próximos da validade
- `POST /auth/login` - Autenticação JWT

## Como Testar

1. Inicie a aplicação: `mvn spring-boot:run`
2. Aguarde a mensagem: "=== POPULAÇÃO CONCLUÍDA COM SUCESSO ==="
3. Acesse: http://localhost:3000/swagger-ui/index.html
4. Para testar endpoints protegidos:
   - Use `POST /auth/login` com username/password
   - Copie o token retornado
   - Clique em "Authorize" no Swagger
   - Cole o token no formato: `Bearer <token>`

