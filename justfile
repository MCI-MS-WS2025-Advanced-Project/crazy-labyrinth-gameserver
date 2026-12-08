set dotenv-load := true

[private]
default:
    just --list --unsorted

build:
    ./mvnw clean install

run:
    ./mvnw spring-boot:run

clean:
    ./mvnw clean

test:
    ./mvnw test

check:
    ./mvnw spotless:check

format:
    ./mvnw spotless:apply

# Run any Terraform command in terraform/ (loads credentials from .env via dotenv-load)
tf *args:
    terraform -chdir=terraform {{ args }}
