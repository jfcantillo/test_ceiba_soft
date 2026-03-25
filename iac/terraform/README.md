# Terraform

Este ejemplo aprovisiona la persistencia de datos localmente usando Terraform + Docker Provider.

## Requisitos
- Terraform >= 1.5
- Docker Desktop o Docker Engine

## Comandos
```bash
cd iac/terraform
terraform init
terraform apply -auto-approve
```

## Resultado
Se crea un contenedor MongoDB local en el puerto `27017` con el volumen persistente `franchise_mongo_data`.

## Destruir infraestructura
```bash
terraform destroy -auto-approve
```
