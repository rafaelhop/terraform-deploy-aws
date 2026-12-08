# terraform-deploy-aws

Aplicação de demonstração desenvolvida em **Kotlin** com **Spring Boot**, executada dentro de um **container Docker** em uma instância **Amazon EC2** provisionada pela **AWS** com **Terraform**.

A API expõe uma rota HTTP que retorna a data e hora da requisição em formato JSON.

## Arquitetura

```text
Usuário
  |
  | HTTP porta 80
  v
Instância EC2 (AWS)
  |
  | Mapeamento Docker 80:8080
  v
Container Docker
  |
  v
Aplicação Spring Boot Kotlin (porta 8080)
```

## Tecnologias utilizadas

- **Java 25** e Eclipse Temurin JRE 25
- **Kotlin 2.4.21**
- **Spring Boot 4.2.0**
  - Spring Web MVC
  - Jackson para Kotlin
- **Gradle** e Gradle Wrapper
- **Docker**
- **Amazon EC2**
- **Security Group da AWS** permitindo HTTP na porta 80
- **Terraform 6.73.0** para o provisionamento da infraestrutura na AWS
- **JUnit 5** e Spring Boot Test para testes

## Endpoint

| Método | Caminho | Resposta |
|---|---|---|
| `GET` | `/` | Timestamp da requisição |

Exemplo:

```json
{
  "requestDateTime": "2026-12-08T12:00:00Z"
}
```

## Executando localmente

Pré-requisitos:

- Java 25
- Docker

### Executar com Gradle

No Windows:

```powershell
.\gradlew.bat bootRun
```

A aplicação ficará disponível em `http://localhost:8080`.

### Executar os testes

```powershell
.\gradlew.bat test
```

### Gerar e executar o container

O arquivo JAR é criado antes da geração da imagem:

```powershell
.\gradlew.bat bootJar
 docker build -t terraform-deploy-aws:latest .
 docker run --rm -p 8080:8080 terraform-deploy-aws:latest
```

A aplicação ficará disponível em `http://localhost:8080`.

## Implantação na AWS

O Terraform cria:

- uma instância EC2;
- um Security Group com acesso HTTP público pela porta 80;
- as regras de saída necessárias para permitir a comunicação da instância.

O script `infra/user_data.sh` instala o Docker na instância EC2, inicia o serviço e executa a imagem publicada no Docker Hub:

```text
rafaelhop/public-api:latest
```

A porta 80 da instância é encaminhada para a porta 8080 do container:

```text
80:8080
```

### Provisionar a infraestrutura

Pré-requisitos:

- Terraform instalado;
- AWS CLI configurado com credenciais válidas;
- permissões para criar EC2 e Security Groups.

No diretório `infra`, execute:

```powershell
terraform init
terraform plan
terraform apply
```

Após a conclusão, acesse a API usando o endereço público da instância EC2 na porta 80:

```text
http://<IP_PUBLICO_EC2>
```

Para remover os recursos criados:

```powershell
terraform destroy
```

## Estrutura do projeto

```text
terraform-deploy-aws/
├── src/main/kotlin/
│   └── br/com/rafaelhop/terraform_deploy_aws/
│       ├── controller/          # Endpoints REST
│       ├── controller/response/ # DTO da resposta
│       └── TerraformDeployAwsApplication.kt
├── infra/
│   ├── main.tf                  # Recursos AWS
│   └── user_data.sh             # Instalação do Docker e execução do container
├── Dockerfile                   # Empacotamento da aplicação Java/Kotlin
└── build.gradle.kts             # Dependências e configuração do Gradle
```

## Observações

- A região AWS configurada no Terraform é `us-east-1`.
- O tipo da instância é `t2.nano`.
- O Dockerfile expõe internamente a porta `8080`.
- O Security Group expõe publicamente a porta `80`.
