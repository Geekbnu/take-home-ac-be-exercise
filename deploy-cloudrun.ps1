# Script de Deploy para Google Cloud Run (PowerShell)
# Weather Aggregation Service

# Configurações padrão
$SERVICE_NAME = "weather-aggregation-service"
$REGION = "southamerica-east1"  # São Paulo, Brasil
$MEMORY = "512Mi"
$CPU = "1"
$MAX_INSTANCES = "10"
$MIN_INSTANCES = "0"
$PORT = "8080"
$TIMEOUT = "300"

Write-Host "========================================" -ForegroundColor Green
Write-Host "  Weather Aggregation Service Deploy" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Verificar se gcloud está instalado
try {
    $null = Get-Command gcloud -ErrorAction Stop
    Write-Host "✓ gcloud CLI encontrado" -ForegroundColor Green
} catch {
    Write-Host "❌ gcloud CLI não encontrado!" -ForegroundColor Red
    Write-Host "Instale em: https://cloud.google.com/sdk/docs/install"
    exit 1
}

# Obter projeto atual
$PROJECT_ID = gcloud config get-value project 2>$null

if ([string]::IsNullOrEmpty($PROJECT_ID)) {
    Write-Host "❌ Nenhum projeto configurado!" -ForegroundColor Red
    Write-Host "Configure com: gcloud config set project SEU-PROJECT-ID"
    exit 1
}

Write-Host "✓ Projeto: $PROJECT_ID" -ForegroundColor Green

# Perguntar região
Write-Host ""
$useDefaultRegion = Read-Host "Usar região $REGION? (s/n)"

if ($useDefaultRegion -ne "s" -and $useDefaultRegion -ne "S") {
    Write-Host "Regiões disponíveis:"
    Write-Host "  1) southamerica-east1 (São Paulo, Brasil)"
    Write-Host "  2) us-central1 (Iowa, EUA)"
    Write-Host "  3) us-east1 (Carolina do Sul, EUA)"
    Write-Host "  4) europe-west1 (Bélgica)"
    $regionChoice = Read-Host "Escolha (1-4)"
    
    switch ($regionChoice) {
        "1" { $REGION = "southamerica-east1" }
        "2" { $REGION = "us-central1" }
        "3" { $REGION = "us-east1" }
        "4" { $REGION = "europe-west1" }
        default { Write-Host "Usando região padrão: $REGION" }
    }
}

Write-Host "✓ Região: $REGION" -ForegroundColor Green

# Habilitar APIs necessárias
Write-Host ""
Write-Host "Habilitando APIs necessárias..." -ForegroundColor Yellow
gcloud services enable run.googleapis.com --quiet
gcloud services enable cloudbuild.googleapis.com --quiet
Write-Host "✓ APIs habilitadas" -ForegroundColor Green

# Confirmar deploy
Write-Host ""
Write-Host "Configuração do Deploy:" -ForegroundColor Yellow
Write-Host "  Service: $SERVICE_NAME"
Write-Host "  Região: $REGION"
Write-Host "  Memória: $MEMORY"
Write-Host "  CPU: $CPU"
Write-Host "  Instâncias: $MIN_INSTANCES-$MAX_INSTANCES"
Write-Host "  Porta: $PORT"
Write-Host ""
$confirm = Read-Host "Continuar com o deploy? (s/n)"

if ($confirm -ne "s" -and $confirm -ne "S") {
    Write-Host "Deploy cancelado."
    exit 0
}

# Executar deploy
Write-Host ""
Write-Host "🚀 Iniciando deploy..." -ForegroundColor Yellow
Write-Host ""

gcloud run deploy $SERVICE_NAME `
  --source . `
  --region=$REGION `
  --platform=managed `
  --allow-unauthenticated `
  --memory=$MEMORY `
  --cpu=$CPU `
  --min-instances=$MIN_INSTANCES `
  --max-instances=$MAX_INSTANCES `
  --port=$PORT `
  --timeout=$TIMEOUT `
  --set-env-vars="SPRING_PROFILES_ACTIVE=prod" `
  --ingress=all `
  --cpu-throttling `
  --session-affinity

# Verificar sucesso
if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  ✓ Deploy realizado com sucesso!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    
    # Obter URL do serviço
    $SERVICE_URL = gcloud run services describe $SERVICE_NAME `
      --region=$REGION `
      --format='value(status.url)'
    
    Write-Host "URL do Serviço:" -ForegroundColor Green
    Write-Host "  $SERVICE_URL"
    Write-Host ""
    Write-Host "Swagger UI:" -ForegroundColor Green
    Write-Host "  $SERVICE_URL/swagger-ui.html"
    Write-Host ""
    Write-Host "Testar API:" -ForegroundColor Green
    Write-Host "  curl `"$SERVICE_URL/api/v1/weather?zipCode=10001`""
    Write-Host ""
    Write-Host "Ver logs:" -ForegroundColor Green
    Write-Host "  gcloud run services logs tail $SERVICE_NAME --region=$REGION"
    Write-Host ""
} else {
    Write-Host ""
    Write-Host "❌ Deploy falhou!" -ForegroundColor Red
    Write-Host "Verifique os logs acima para mais detalhes."
    exit 1
}