#!/usr/bin/env bash
# =====================================================================
# Implantação do SIME-Citizen no Microsoft Azure
#   - Azure SQL Database (Microsoft SQL Server gerenciado)
#   - Azure App Service for Containers (Linux) rodando a imagem do Docker Hub
#
# Pré-requisitos: Azure CLI (az login feito) e a imagem já publicada no Docker Hub
# pelo GitHub Actions.
#
# Uso:
#   export DOCKERHUB_USER="seu-usuario"
#   export SQL_ADMIN_PASSWORD='SenhaForte@2026'   # NÃO commite essa senha
#   bash azure/deploy-azure.sh
# =====================================================================
set -euo pipefail

: "${DOCKERHUB_USER:?defina DOCKERHUB_USER}"
: "${SQL_ADMIN_PASSWORD:?defina SQL_ADMIN_PASSWORD}"

SUFIXO="${SUFIXO:-99659}"                       # deixa os nomes globais únicos
LOCATION="${LOCATION:-brazilsouth}"             # se a assinatura Students bloquear, use eastus
RG="rg-sime-citizen"
SQL_SERVER="sql-sime-citizen-${SUFIXO}"
SQL_DB="simecitizen"
SQL_ADMIN="simeadmin"
PLAN="plan-sime-citizen"
APP="sime-citizen-api-${SUFIXO}"
IMAGE="docker.io/${DOCKERHUB_USER}/sime-citizen-api:latest"

echo ">> 1/6 Grupo de recursos"
az group create -n "$RG" -l "$LOCATION" -o none

echo ">> 2/6 Servidor Azure SQL"
az sql server create -g "$RG" -n "$SQL_SERVER" -l "$LOCATION" \
  -u "$SQL_ADMIN" -p "$SQL_ADMIN_PASSWORD" -o none

echo ">> 3/6 Firewall: permitir serviços do Azure (App Service) acessarem o SQL"
az sql server firewall-rule create -g "$RG" -s "$SQL_SERVER" -n AllowAzureServices \
  --start-ip-address 0.0.0.0 --end-ip-address 0.0.0.0 -o none
# opcional: liberar seu IP para conectar pelo Azure Data Studio / SSMS
MEU_IP=$(curl -s https://api.ipify.org || true)
if [ -n "$MEU_IP" ]; then
  az sql server firewall-rule create -g "$RG" -s "$SQL_SERVER" -n MeuIP \
    --start-ip-address "$MEU_IP" --end-ip-address "$MEU_IP" -o none
fi

echo ">> 4/6 Banco de dados (camada Basic, baixo custo)"
az sql db create -g "$RG" -s "$SQL_SERVER" -n "$SQL_DB" --service-objective Basic -o none

echo ">> 5/6 Plano Linux + Web App for Containers"
az appservice plan create -g "$RG" -n "$PLAN" -l "$LOCATION" --is-linux --sku B1 -o none
az webapp create -g "$RG" -p "$PLAN" -n "$APP" --container-image-name "$IMAGE" -o none

echo ">> 6/6 Variáveis de ambiente (credenciais ficam só no Azure, nunca no Git)"
DB_URL="jdbc:sqlserver://${SQL_SERVER}.database.windows.net:1433;databaseName=${SQL_DB};encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;loginTimeout=30"
az webapp config appsettings set -g "$RG" -n "$APP" -o none --settings \
  WEBSITES_PORT=8080 \
  WEBSITES_CONTAINER_START_TIME_LIMIT=600 \
  DB_URL="$DB_URL" \
  DB_USERNAME="$SQL_ADMIN" \
  DB_PASSWORD="$SQL_ADMIN_PASSWORD"

# health check do App Service + Always On (evita "dormir" durante a avaliação)
az webapp config set -g "$RG" -n "$APP" --always-on true --generic-configurations '{"healthCheckPath": "/actuator/health"}' -o none

# opcional: o App Service baixa a nova imagem quando o Docker Hub recebe um push
az webapp deployment container config -g "$RG" -n "$APP" --enable-cd true -o none

az webapp restart -g "$RG" -n "$APP"

echo ""
echo "=============================================================="
echo " API:      https://${APP}.azurewebsites.net"
echo " Swagger:  https://${APP}.azurewebsites.net/swagger-ui/index.html"
echo " SQL:      ${SQL_SERVER}.database.windows.net / ${SQL_DB}"
echo " (a primeira subida do container leva de 1 a 3 minutos)"
echo "=============================================================="
