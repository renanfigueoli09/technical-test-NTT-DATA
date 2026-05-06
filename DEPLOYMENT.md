# Guia de Deployment

Este documento fornece instruções detalhadas para fazer deploy da Bank API em diferentes ambientes.

## Índice

1. [Desenvolvimento Local](#desenvolvimento-local)
2. [Ambiente de Teste](#ambiente-de-teste)
3. [Produção](#produção)
4. [Monitoramento](#monitoramento)
5. [Troubleshooting](#troubleshooting)

## Desenvolvimento Local

### Pré-requisitos

- Java 17 ou superior
- Maven 3.8+
- Docker e Docker Compose
- Git

### Instalação

1. **Clone o repositório**
```bash
git clone https://github.com/seu-usuario/bank-api.git
cd bank-api
```

2. **Inicie os serviços com Docker Compose**
```bash
docker-compose up -d
```

3. **Verifique o status dos serviços**
```bash
docker-compose ps
```

Esperado:
```
NAME                  STATUS
bank-mongodb-local    Up (healthy)
bank-zookeeper-local  Up
bank-kafka-local      Up (healthy)
bank-api-local        Up (healthy)
```

4. **Execute a aplicação**
```bash
mvn spring-boot:run
```

5. **Acesse a aplicação**
- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

### Parar os Serviços

```bash
# Parar containers
docker-compose down

# Parar e remover volumes
docker-compose down -v
```

## Ambiente de Teste

### Build do Projeto

```bash
# Limpar e compilar
mvn clean package

# Com testes
mvn clean package

# Sem testes (mais rápido)
mvn clean package -DskipTests
```

### Executar Testes

```bash
# Todos os testes
mvn test

# Teste específico
mvn test -Dtest=AccountServiceImplTest

# Com cobertura
mvn clean test jacoco:report
```

### Build da Imagem Docker

```bash
# Build local
docker build -t bank-api:latest .

# Build com tag
docker build -t bank-api:v1.0.0 .
```

### Testar Imagem Docker Localmente

```bash
# Executar container
docker run -p 8080:8080 \
  -e SPRING_DATA_MONGODB_URI=mongodb://admin:admin123@mongodb:27017/bank_db?authSource=admin \
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:29092 \
  --network bank-network \
  bank-api:latest
```

## Produção

### Pré-requisitos de Produção

- Servidor com Docker e Docker Compose
- Domínio configurado
- Certificado SSL/TLS
- Backup strategy
- Monitoramento configurado

### Deployment com Docker Compose

1. **Configure variáveis de ambiente**
```bash
# Criar arquivo .env.prod
cat > .env.prod << EOF
MONGO_USER=prod_user
MONGO_PASSWORD=your_secure_password_here
KAFKA_BROKERS=kafka:29092
SPRING_PROFILES_ACTIVE=prod
EOF
```

2. **Inicie os serviços**
```bash
docker-compose -f docker-compose.prod.yml --env-file .env.prod up -d
```

3. **Verifique o status**
```bash
docker-compose -f docker-compose.prod.yml ps
```

4. **Verifique os logs**
```bash
docker-compose -f docker-compose.prod.yml logs -f bank-api
```

### Deployment com Kubernetes (Opcional)

1. **Crie um namespace**
```bash
kubectl create namespace bank-api
```

2. **Crie secrets**
```bash
kubectl create secret generic bank-api-secrets \
  --from-literal=mongo-user=prod_user \
  --from-literal=mongo-password=secure_password \
  -n bank-api
```

3. **Deploy a aplicação**
```bash
kubectl apply -f k8s/deployment.yaml -n bank-api
```

### Configuração de Reverse Proxy (Nginx)

```nginx
upstream bank_api {
    server localhost:8080;
}

server {
    listen 80;
    server_name api.bank.com;
    
    # Redirecionar HTTP para HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name api.bank.com;
    
    ssl_certificate /etc/ssl/certs/bank-api.crt;
    ssl_certificate_key /etc/ssl/private/bank-api.key;
    
    # Configurações de segurança
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;
    
    location / {
        proxy_pass http://bank_api;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # Timeouts
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }
}
```

### Backup do MongoDB

```bash
# Backup completo
docker exec bank-mongodb-prod mongodump \
  --uri="mongodb://admin:password@localhost:27017/bank_db?authSource=admin" \
  --out=/backup/bank_db_$(date +%Y%m%d_%H%M%S)

# Restaurar backup
docker exec bank-mongodb-prod mongorestore \
  --uri="mongodb://admin:password@localhost:27017" \
  /backup/bank_db_20240115_120000
```

## Monitoramento

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

Resposta esperada:
```json
{
  "status": "UP",
  "components": {
    "db": {"status": "UP"},
    "kafka": {"status": "UP"}
  }
}
```

### Métricas

```bash
# Listar todas as métricas
curl http://localhost:8080/actuator/metrics

# Métrica específica
curl http://localhost:8080/actuator/metrics/jvm.memory.used
```

### Logs

```bash
# Ver logs em tempo real
docker-compose logs -f bank-api

# Últimas 100 linhas
docker-compose logs --tail=100 bank-api

# Salvar logs em arquivo
docker-compose logs bank-api > logs.txt
```

### Monitoramento com Prometheus (Opcional)

1. **Adicione ao docker-compose.yml**
```yaml
prometheus:
  image: prom/prometheus:latest
  ports:
    - "9090:9090"
  volumes:
    - ./prometheus.yml:/etc/prometheus/prometheus.yml
  networks:
    - bank-network
```

2. **Configure prometheus.yml**
```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'bank-api'
    static_configs:
      - targets: ['localhost:8080']
    metrics_path: '/actuator/prometheus'
```

## Troubleshooting

### Problema: MongoDB não conecta

```bash
# Verificar status do MongoDB
docker-compose ps mongodb

# Ver logs
docker-compose logs mongodb

# Reiniciar
docker-compose restart mongodb
```

### Problema: Kafka não conecta

```bash
# Verificar status do Kafka
docker-compose ps kafka

# Ver logs
docker-compose logs kafka

# Criar tópico manualmente
docker exec bank-kafka-local kafka-topics --create \
  --bootstrap-server localhost:9092 \
  --topic bank-transactions \
  --partitions 3 \
  --replication-factor 1
```

### Problema: Aplicação não inicia

```bash
# Ver logs detalhados
docker-compose logs bank-api

# Verificar configurações
docker-compose exec bank-api env | grep SPRING

# Reiniciar aplicação
docker-compose restart bank-api
```

### Problema: Alto uso de memória

```bash
# Aumentar heap size
docker-compose down
# Editar docker-compose.yml
# Adicionar: JAVA_OPTS: "-Xmx1024m -Xms512m"
docker-compose up -d
```

### Problema: Timeout em requisições

```bash
# Aumentar timeouts no Nginx
proxy_connect_timeout 120s;
proxy_send_timeout 120s;
proxy_read_timeout 120s;

# Ou na aplicação
feign.client.config.default.connect-timeout=10000
feign.client.config.default.read-timeout=10000
```

## Checklist de Deployment

- [ ] Variáveis de ambiente configuradas
- [ ] Certificados SSL instalados
- [ ] Backup do banco de dados realizado
- [ ] Monitoramento configurado
- [ ] Logs centralizados
- [ ] Plano de rollback definido
- [ ] Testes de carga executados
- [ ] Documentação atualizada
- [ ] Equipe notificada
- [ ] Pós-deployment verificado

## Rollback

Se algo der errado após o deployment:

```bash
# Parar versão atual
docker-compose down

# Voltar para versão anterior
docker-compose -f docker-compose.prod.yml \
  -e DOCKER_IMAGE=bank-api:v1.0.0 \
  up -d

# Restaurar banco de dados se necessário
docker exec bank-mongodb-prod mongorestore \
  --uri="mongodb://admin:password@localhost:27017" \
  /backup/bank_db_backup
```

## Suporte

Para problemas ou dúvidas:
- Email: contact@manusbank.com
- Issues: https://github.com/seu-usuario/bank-api/issues
- Documentação: https://github.com/seu-usuario/bank-api/wiki

---

**Desenvolvido com ❤️ por Manus**
