#!/bin/bash

# Script de Deploy para Google Cloud Run
# Weather Aggregation Service

set -e  # Exit on error

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configurações padrão
SERVICE_NAME="weather-aggregation-service"
REGION="southamerica-east1"  # São Paulo, Brasil
MEMORY="512Mi"
CPU="1"
MAX_INSTANCES="10"
MIN_INSTANCES="0"
PORT="8080"
TIMEOUT="300"

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  Weather Aggregation Service Deploy${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""

# Verificar se gcloud está instalado
if ! command -v gcloud &> /dev/null; then
    echo -e "${RED}❌ gcloud CLI não encontrado!${NC}"
    echo "Instale em: https://cloud.google.com/sdk/docs/install"
    exit 1
fi

echo -e "${GREEN}✓${NC} gcloud CLI encontrado"

# Verificar autenticação
if ! gcloud auth list --filter=status:ACTIVE --format="value(account)" &> /dev/null; then
    echo -e "${YELLOW}⚠ Não autenticado. Executando login...${NC}"
    gcloud auth login
fi

# Obter projeto atual
PROJECT_ID=$(gcloud config get-value project 2>/dev/null)

if [ -z "$PROJECT_ID" ]; then
    echo -e "${RED}❌ Nenhum projeto configurado!${NC}"
    echo "Configure com: gcloud config set project SEU-PROJECT-ID"
    exit 1
fi

echo -e "${GREEN}✓${NC} Projeto: ${YELLOW}${PROJECT_ID}${NC}"

# Perguntar região (opcional)
echo ""
read -p "Usar região ${REGION}? (s/n): " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Ss]$ ]]; then
    echo "Regiões disponíveis:"
    echo "  1) southamerica-east1 (São Paulo, Brasil)"
    echo "  2) us-central1 (Iowa, EUA)"
    echo "  3) us-east1 (Carolina do Sul, EUA)"
    echo "  4) europe-west1 (Bélgica)"
    read -p "Escolha (1-4): " region_choice
    
    case $region_choice in
        1) REGION="southamerica-east1" ;;
        2) REGION="us-central1" ;;
        3) REGION="us-east1" ;;
        4) REGION="europe-west1" ;;
        *) echo "Usando região padrão: ${REGION}" ;;
    esac
fi

echo -e "${GREEN}✓${NC} Região: ${YELLOW}${REGION}${NC}"

# Habilitar APIs necessárias
echo ""
echo -e "${YELLOW}Habilitando APIs necessárias...${NC}"
gcloud services enable run.googleapis.com --quiet
gcloud services enable cloudbuild.googleapis.com --quiet
echo -e "${GREEN}✓${NC} APIs habilitadas"

# Confirmar deploy
echo ""
echo -e "${YELLOW}Configuração do Deploy:${NC}"
echo "  Service: ${SERVICE_NAME}"
echo "  Região: ${REGION}"
echo "  Memória: ${MEMORY}"
echo "  CPU: ${CPU}"
echo "  Instâncias: ${MIN_INSTANCES}-${MAX_INSTANCES}"
echo "  Porta: ${PORT}"
echo ""
read -p "Continuar com o deploy? (s/n): " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Ss]$ ]]; then
    echo "Deploy cancelado."
    exit 0
fi

# Executar deploy
echo ""
echo -e "${YELLOW}🚀 Iniciando deploy...${NC}"
echo ""

gcloud run deploy ${SERVICE_NAME} \
  --source . \
  --region=${REGION} \
  --platform=managed \
  --allow-unauthenticated \
  --memory=${MEMORY} \
  --cpu=${CPU} \
  --min-instances=${MIN_INSTANCES} \
  --max-instances=${MAX_INSTANCES} \
  --port=${PORT} \
  --timeout=${TIMEOUT} \
  --set-env-vars="SPRING_PROFILES_ACTIVE=prod" \
  --ingress=all \
  --cpu-throttling \
  --session-affinity

# Verificar sucesso
if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  ✓ Deploy realizado com sucesso!${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    
    # Obter URL do serviço
    SERVICE_URL=$(gcloud run services describe ${SERVICE_NAME} \
      --region=${REGION} \
      --format='value(status.url)')
    
    echo -e "${GREEN}URL do Serviço:${NC}"
    echo "  ${SERVICE_URL}"
    echo ""
    echo -e "${GREEN}Swagger UI:${NC}"
    echo "  ${SERVICE_URL}/swagger-ui.html"
    echo ""
    echo -e "${GREEN}Testar API:${NC}"
    echo "  curl \"${SERVICE_URL}/api/v1/weather?zipCode=10001\""
    echo ""
    echo -e "${GREEN}Ver logs:${NC}"
    echo "  gcloud run services logs tail ${SERVICE_NAME} --region=${REGION}"
    echo ""
else
    echo ""
    echo -e "${RED}❌ Deploy falhou!${NC}"
    echo "Verifique os logs acima para mais detalhes."
    exit 1
fi