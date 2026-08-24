# Guia do projeto

## Visão geral

Projeto de laboratório que implementa uma central de atendimento da turma usando gRPC. Cliente e servidor trocam mensagens definidas por Protocol Buffers, em duas linguagens: Java e Python.

Contrato compartilhado funciona como acordo de comunicação. `proto/central.proto` descreve serviço, operações, campos e tipos. Java copia contrato para área esperada pelo Maven; Python gera stubs diretamente a partir do arquivo da raiz.

## Estrutura

- `proto/central.proto`: fonte única do contrato.
- `java/grpc-central`: Maven, servidor, cliente, testes JUnit e geração de classes Java.
- `python/grpc-central`: servidor, cliente, stubs gerados e testes `unittest`.
- `evidencias`: prints de execução real em Java e Python.
- `RESPOSTAS.md`: respostas conceituais das Partes A–D.
- `README.md`: instalação, geração, execução, portas e testes.

## Fluxo técnico

`ConsultarHorario` usa RPC unário: cliente envia `PerguntaHorario`, servidor cria `RespostaHorario` com horário atual e mensagem personalizada, cliente imprime resultado.

`AcompanharAvisos` usa streaming de servidor: cliente envia uma inscrição, servidor envia cinco `Aviso` com intervalo de dois segundos e encerra stream. Java usa `StreamObserver`; Python usa gerador com `yield`.

Java escuta na porta `50096`; Python escuta na porta `50106`. As portas vêm das bases `50051` e `50061` mais OFFSET `45`.

## Tecnologias e decisões

- gRPC usa HTTP/2 e protobuf para esconder serialização, desserialização e despacho de métodos.
- Maven baixa `protoc` e plugin gRPC automaticamente, mantendo código gerado fora de edição manual.
- `grpcio-tools` gera stubs Python compatíveis com mesmo contrato.
- Testes iniciam servidores gRPC locais em portas temporárias; isso prova comportamento sem depender de processos externos.
- `mvn test` e `python -m unittest discover -s tests -v` são verificações principais.

## Lições e armadilhas

- Em PowerShell, propriedade Maven deve ser citada: `'-Dexec.mainClass=...'`. Sem aspas, PowerShell pode alterar o argumento e Maven reporta fase inválida.
- Stubs gerados devem ser recriados quando `.proto` mudar; nunca corrigir código gerado manualmente.
- Streaming precisa aguardar entre avisos para demonstrar chegada progressiva, mas não deve esperar depois do quinto aviso.
- Servidor desligado produz status `UNAVAILABLE`; clientes capturam erro gRPC e mostram falha legível.
- Saída Python pode ficar em buffer quando redirecionada; usar `python -u` ajuda em capturas e diagnósticos do servidor.
- Implementação real de múltiplos consumidores exigiria registro de inscrições, distribuição para cada observer e remoção de conexões canceladas.

## Execução rápida

```powershell
cd java/grpc-central
mvn test
mvn compile exec:java '-Dexec.mainClass=br.pucminas.labdamd.central.ServidorCentral'
```

Em outro terminal, execute cliente Java com mesmo formato. Para Python:

```powershell
cd python/grpc-central
python -m unittest discover -s tests -v
python servidor_central.py
python cliente_central.py
```

Manter servidor e cliente em terminais separados. Cliente Java e servidor Java usam `50096`; cliente Python e servidor Python usam `50106`.
