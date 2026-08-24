# Laboratório 3 — gRPC

Central de Atendimento da Turma implementada em Java e Python.

## Portas

OFFSET usado: `45`

- Java: `50051 + 45 = 50096`
- Python: `50061 + 45 = 50106`

## Pré-requisitos

- Java JDK 17+
- Maven 3.8+
- Python 3.10+
- Git

## Gerar contrato

O contrato está em `proto/central.proto`. A cópia em `java/grpc-central/src/main/proto/central.proto` permite geração automática pelo Maven.

### Java

```powershell
cd java/grpc-central
mvn compile
```

### Python

```powershell
python -m pip install -r python/grpc-central/requirements.txt
cd python/grpc-central
python -m grpc_tools.protoc -I ../../proto --python_out=. --grpc_python_out=. ../../proto/central.proto
```

## Executar Java

Terminal 1:

```powershell
cd java/grpc-central
mvn compile exec:java '-Dexec.mainClass=br.pucminas.labdamd.central.ServidorCentral'
```

Terminal 2:

```powershell
cd java/grpc-central
mvn compile exec:java '-Dexec.mainClass=br.pucminas.labdamd.central.ClienteCentral'
```

Digite um nome. O cliente chama `ConsultarHorario` e depois recebe cinco avisos via `AcompanharAvisos`.

## Executar Python

Terminal 1:

```powershell
cd python/grpc-central
python servidor_central.py
```

Terminal 2:

```powershell
cd python/grpc-central
python cliente_central.py
```

## Testes

```powershell
cd python/grpc-central
python -m unittest discover -s tests -v

cd ../../java/grpc-central
mvn test
```

Os testes verificam a resposta personalizada do RPC unário e a sequência de cinco mensagens do streaming.

## Estrutura

- `proto/central.proto`: contrato compartilhado.
- `java/grpc-central`: servidor, cliente e geração Java.
- `python/grpc-central`: servidor, cliente, stubs e testes Python.
- `evidencias`: execuções de Java e Python.
- `RESPOSTAS.md`: respostas conceituais e comparações.
