# Sistema de Farmácia - Backend

Sistema de gestão de farmácia desenvolvido em Java 17 com Spring Boot, PostgreSQL e autenticação JWT.

## 📋 Descrição

Sistema completo para gerenciamento de farmácia incluindo:
- Gestão de medicamentos
- Gestão de categorias
- Gestão de clientes
- Controle de estoque
- Registro de vendas
- Sistema de alertas (estoque baixo e validade próxima)
- Autenticação JWT

## 🛠️ Tecnologias

- **Java 17** (LTS)
- **Spring Boot 3.2.0**
- **Maven 3.9.12**
- **PostgreSQL**
- **Spring Data JPA**
- **Spring Security** com JWT
- **Bean Validation**
- **Swagger/OpenAPI**

## 📦 Pré-requisitos

- Java 17 ou superior
- Maven 3.9.12 ou superior
- PostgreSQL (acessível via pgAdmin 4)
- Banco de dados `projetoJavaB` criado

## ⚙️ Configuração

### Variáveis de Ambiente

O projeto utiliza as seguintes variáveis de ambiente (configuráveis no `application.yml` ou via variáveis de ambiente do sistema):

```properties
DATABASE_HOST=localhost
DATABASE_PORT=5432
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=123456
DATABASE_DB=projetoJavaB
DATABASE_URL=jdbc:postgresql://localhost:5432/projetoJavaB

JWT_SECRET=minha_chave_secreta_super_segura
JWT_EXPIRES_IN=1h
PORT=3000
```

### Configuração do Banco de Dados

1. Certifique-se de que o PostgreSQL está rodando
2. Crie o banco de dados `projetoJavaB` (se ainda não existir):
   ```sql
   CREATE DATABASE projetoJavaB;
   ```
3. As tabelas serão criadas automaticamente pelo Hibernate na primeira execução

## 🚀 Como Executar

1. Navegue até a pasta `backend`:
   ```bash
   cd backend
   ```

2. Compile o projeto:
   ```bash
   mvn clean install
   ```

3. Execute a aplicação:
   ```bash
   mvn spring-boot:run
   ```

A aplicação estará disponível em `http://localhost:3000`

## 📚 Documentação da API

A documentação Swagger está disponível em:
- **Swagger UI**: http://localhost:3000/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:3000/v3/api-docs

## 🔐 Autenticação

A maioria dos endpoints requer autenticação JWT. Para fazer login:

**POST** `/auth/login`

```json
{
  "username": "usuario",
  "password": "senha"
}
```

Resposta:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer"
}
```

Para usar os endpoints protegidos, inclua o token no header:
```
Authorization: Bearer <token>
```

**Nota**: É necessário criar um usuário no banco de dados antes de fazer login. Você pode criar manualmente via SQL ou usar um script de inicialização.

## 📝 Endpoints Principais

### Medicamentos

- `POST /medicamentos` - Criar medicamento
- `PUT /medicamentos/{id}` - Atualizar medicamento
- `GET /medicamentos` - Listar medicamentos
- `GET /medicamentos/{id}` - Buscar medicamento por ID
- `DELETE /medicamentos/{id}` - Excluir medicamento (soft delete)
- `PATCH /medicamentos/{id}/status` - Atualizar status ativo/inativo

### Categorias

- `POST /categorias` - Criar categoria
- `GET /categorias` - Listar categorias
- `GET /categorias/{id}` - Buscar categoria por ID

### Clientes

- `POST /clientes` - Criar cliente
- `PUT /clientes/{id}` - Atualizar cliente
- `GET /clientes` - Listar clientes
- `GET /clientes/{id}` - Buscar cliente por ID

### Estoque

- `POST /estoque/entrada` - Registrar entrada de estoque
- `POST /estoque/saida` - Registrar saída de estoque
- `GET /estoque/{medicamentoId}` - Buscar movimentações de estoque

### Vendas

- `POST /vendas` - Criar venda
- `GET /vendas` - Listar vendas
- `GET /vendas/{id}` - Buscar venda por ID
- `GET /vendas/cliente/{clienteId}` - Buscar vendas por cliente

### Alertas

- `GET /alertas/estoque-baixo` - Medicamentos com estoque baixo
- `GET /alertas/validade-proxima` - Medicamentos com validade próxima

## 🔒 Regras de Negócio

### Medicamentos

- Nome obrigatório e único
- Preço deve ser maior que zero
- Quantidade em estoque não pode ser negativa
- Data de validade deve ser futura
- Medicamentos inativos não podem ser vendidos
- Não permitir exclusão física se o medicamento já foi vendido
- Implementa soft delete

### Categorias

- Nome obrigatório e único
- Não permitir exclusão de categoria vinculada a medicamentos

### Clientes

- CPF obrigatório, válido e único
- Email obrigatório e válido
- Cliente deve ter mais de 18 anos para realizar compras

### Estoque

- Entrada aumenta o estoque
- Saída diminui o estoque
- Não permitir saída com quantidade maior que o estoque disponível
- Toda movimentação é registrada com data, tipo e quantidade

### Vendas

- Venda deve conter pelo menos um item
- Cada item deve conter medicamento, quantidade e preço unitário
- O preço unitário não pode ser diferente do preço atual do medicamento
- Não permitir venda de medicamento inativo
- Não permitir venda de medicamento vencido
- Não permitir venda com estoque insuficiente
- Atualizar estoque automaticamente ao registrar a venda
- Calcular o valor total da venda no backend
- Registrar data e hora da venda

### Alertas

- Estoque baixo: quantidade menor que limite configurável (padrão: 10)
- Validade próxima: medicamento vence nos próximos X dias (padrão: 30)
- Considerar apenas medicamentos ativos

## 📁 Estrutura do Projeto

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/farmacia/
│   │   │   ├── controller/     # Controllers REST
│   │   │   ├── service/        # Lógica de negócio
│   │   │   ├── repository/     # Repositórios JPA
│   │   │   ├── entity/         # Entidades JPA
│   │   │   ├── dto/            # Data Transfer Objects
│   │   │   ├── exception/      # Tratamento de exceções
│   │   │   ├── config/         # Configurações
│   │   │   ├── security/       # Configuração de segurança
│   │   │   └── util/           # Utilitários
│   │   └── resources/
│   │       └── application.yml # Configurações da aplicação
│   └── test/
└── pom.xml
```

## 🧪 Exemplos de Uso

### Criar uma Categoria

```bash
curl -X POST http://localhost:3000/categorias \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "nome": "Analgésicos"
  }'
```

### Criar um Medicamento

```bash
curl -X POST http://localhost:3000/medicamentos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "nome": "Paracetamol 500mg",
    "descricao": "Analgésico e antitérmico",
    "preco": 15.90,
    "quantidadeEstoque": 100,
    "dataValidade": "2025-12-31",
    "ativo": true,
    "categoriaId": 1
  }'
```

### Criar uma Venda

```bash
curl -X POST http://localhost:3000/vendas \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "clienteId": 1,
    "itens": [
      {
        "medicamentoId": 1,
        "quantidade": 2
      }
    ]
  }'
```

## 📝 Observações

- As tabelas são criadas automaticamente pelo Hibernate
- O projeto utiliza soft delete para medicamentos
- Todas as validações são feitas no backend
- O sistema calcula automaticamente o total das vendas
- O estoque é atualizado automaticamente ao criar uma venda

## 🤝 Contribuição

Este é um projeto de sistema de farmácia desenvolvido seguindo boas práticas de desenvolvimento Java com Spring Boot.

## 📄 Licença

Este projeto foi desenvolvido para fins educacionais e de demonstração.

