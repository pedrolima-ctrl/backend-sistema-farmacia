# Como Iniciar a Aplicação

## Passo a Passo

1. **Abra um terminal/CMD e navegue até a pasta backend:**
   ```cmd
   cd C:\Projetos\projetoJava\backend
   ```

2. **Certifique-se de que o PostgreSQL está rodando**

3. **Certifique-se de que o banco de dados `projetoJavaB` existe**
   - Se não existir, crie no pgAdmin ou execute:
   ```sql
   CREATE DATABASE projetoJavaB;
   ```

4. **Execute a aplicação:**
   ```cmd
   mvn spring-boot:run
   ```

5. **Aguarde a aplicação iniciar** (você verá mensagens como "Started SistemaFarmaciaApplication")

6. **Acesse o Swagger UI:**
   - Abra seu navegador e acesse: **http://localhost:3000/swagger-ui/index.html**
   - Ou tente: **http://localhost:3000/swagger-ui.html**

## URLs Importantes

- **Swagger UI**: http://localhost:3000/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:3000/v3/api-docs
- **API Base**: http://localhost:3000

## Nota sobre Autenticação

Para usar os endpoints protegidos, você precisará:
1. Fazer login em `/auth/login` para obter um token JWT
2. Incluir o token no header: `Authorization: Bearer <seu_token>`
3. Criar um usuário no banco de dados primeiro (pode ser feito via SQL ou pelo próprio sistema se houver endpoint)

## Se a aplicação não iniciar

- Verifique se o PostgreSQL está rodando
- Verifique se o banco `projetoJavaB` existe
- Verifique se as credenciais no `application.yml` estão corretas
- Verifique os logs do Maven para erros

