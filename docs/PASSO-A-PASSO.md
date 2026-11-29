# Passo a passo para colocar tudo no ar (≈ 30 min)

## 1. GitHub
1. Crie um repositório **público** `sime-citizen-api`.
2. Na pasta do projeto, rode:
   ```bash
   git init -b main
   git add .
   git commit -m "SIME-Citizen API - GS 2026.2"
   git remote add origin https://github.com/SEU_USUARIO/sime-citizen-api.git
   git push -u origin main
   ```

## 2. Docker Hub + secrets
1. Em hub.docker.com, vá em **Account settings → Personal access tokens → Generate** (Read & Write) e copie o token.
2. No GitHub, vá em **Settings → Secrets and variables → Actions → New repository secret**:
   - `DOCKERHUB_USERNAME` = seu usuário
   - `DOCKERHUB_TOKEN` = o token
3. Vá em **Actions → "CI/CD - Build e publicação no Docker Hub" → Run workflow**, ou faça qualquer commit na `main`.
4. Confira no Docker Hub se apareceu o repositório `sime-citizen-api` com as tags `latest`, `v1` e `sha-...`.
   O primeiro push cria o repositório como **público**. Confirme que ele não ficou privado.

## 3. Azure
1. Instale o Azure CLI e rode `az login` com a conta FIAP / Azure for Students.
2. Rode:
   ```bash
   export DOCKERHUB_USER="SEU_USUARIO"
   export SQL_ADMIN_PASSWORD='UmaSenhaForte@2026'
   bash azure/deploy-azure.sh
   ```
   Se der erro de região bloqueada (*RequestDisallowedByAzure*), use `export LOCATION=eastus` e rode de novo.
3. Espere de 1 a 3 minutos e abra `https://sime-citizen-api-99659.azurewebsites.net`: o Swagger deve aparecer.
   Se não abrir, veja os logs com `az webapp log tail -g rg-sime-citizen -n sime-citizen-api-99659`.

## 4. Evidências (prints)
- [ ] Aba **Actions** com execução verde após um push (faça uma pequena alteração no README e dê push)
- [ ] Docker Hub com a imagem e as tags
- [ ] Portal Azure: Web App rodando + Azure SQL Database
- [ ] Swagger aberto na URL do Azure
- [ ] `bash scripts/testar-api.sh https://...azurewebsites.net` com 201/200/204/400/404/409
- [ ] Query editor do Azure SQL com `SELECT * FROM regioes;` mostrando os dados persistidos

## 5. Entrega
Edite `docs/entrega.txt` com os links reais e envie no Portal do Aluno → Entrega de Trabalhos.

## 6. Depois da avaliação
Apague tudo para não gastar crédito: `az group delete -n rg-sime-citizen --yes`
