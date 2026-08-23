# Respostas — Laboratório 3

## Parte A — Transparências em Sistemas Distribuídos

### Tarefa 4.1

1. Localização do servidor

| Solução | Endereço no cliente | Efeito sobre transparência de localização |
|---|---|---|
| TCP | localhost e porta | Prejudica: cliente depende do endereço configurado. |
| UDP | localhost e porta | Prejudica pelo mesmo motivo. |
| Multicast | Grupo e porta multicast | Esconde a máquina emissora, mas exige grupo e porta conhecidos. |
| WebSocket | URL com host e porta | Prejudica: URL fica acoplada ao cliente. |

2. Nas soluções baseadas em mensagens de texto, o cliente monta o conteúdo e o servidor faz parsing. Isso representa ausência de transparência de acesso: o programador precisa conhecer transporte, formato da mensagem e regras de interpretação. O Multicast também não transforma o envio em chamada de operação; apenas distribui datagramas para participantes do grupo.

3. TCP, UDP e WebSocket deixam de funcionar sem alteração no cliente se o servidor mudar de máquina e o endereço estiver fixo. O Multicast pode continuar funcionando se o novo servidor publicar no mesmo grupo e porta, porque o cliente se inscreve no grupo, não na máquina emissora. Ainda depende de a rede permitir o grupo multicast.

### Perguntas

1. A transparência de acesso é a mais visível para quem consome serviço remoto. Com gRPC, stub.ConsultarHorario(...) parece uma chamada de método comum, mesmo exigindo serialização, rede e desserialização. O ganho aparece diretamente no código do cliente.

2. Transparência total nem sempre é desejável. Uma consulta remota pode demorar ou falhar, enquanto uma chamada local normalmente é rápida. Se a aplicação esconder completamente essa diferença, pode bloquear a interface, escolher timeout inadequado ou não oferecer nova tentativa e mensagem de erro.

3. O ClienteTCP precisa abrir socket, montar bytes ou texto, enviar, receber e interpretar a resposta. O cliente gRPC chama o stub e trabalha com mensagens tipadas. Isso se relaciona principalmente à transparência de acesso.

## Parte B — Protocol Buffers e contrato

1. O contrato explícito concentra nomes de operações, campos, tipos e números das mensagens em um arquivo versionável. A ferramenta gera serialização e stubs, reduzindo divergências entre cliente e servidor. Um erro de formato aparece na geração ou na compilação, antes de uma troca ambígua em produção.

2. O mesmo central.proto gerar Java e Python mostra que linguagens diferentes podem compartilhar um protocolo estável. Cada equipe escolhe a linguagem adequada para seu serviço, enquanto os clientes dependem do contrato e não da implementação interna.

3. No Java, CentralAtendimentoGrpc contém CentralAtendimentoBlockingStub, CentralAtendimentoImplBase e os métodos consultarHorario e acompanharAvisos. No Python, CentralAtendimentoStub expõe ConsultarHorario e AcompanharAvisos, enquanto CentralAtendimentoServicer define a base do servidor.

## Parte C — RPC unário

1. Entre a chamada do stub e o retorno, o gRPC cria ou reutiliza o canal HTTP/2, serializa a mensagem protobuf, envia a requisição ao endereço remoto, localiza o método pelo serviço gerado, executa o servidor e desserializa a resposta protobuf no cliente.

2. No ClienteTCP, a montagem ficava no código que concatenava a requisição e convertia texto em bytes; a interpretação ficava no servidor que separava campos e decidia a operação. No gRPC, o stub e o runtime fazem serialização, desserialização e despacho conforme o .proto.

3. Com o servidor desligado, o cliente recebe falha de RPC. Nesta implementação, Java informa o status UNAVAILABLE e Python captura grpc.RpcError e informa o mesmo status, em vez de receber uma resposta de horário.

## Parte D — Streaming de servidor

1. Para vários clientes receberem os mesmos avisos, o servidor precisa manter inscrições ativas e distribuir cada aviso para todos os StreamObserver em Java ou iteradores/conexões equivalentes em Python. Também precisa remover inscrições encerradas e proteger a coleção contra concorrência.

2. A implementação Java usa StreamObserver e chama onNext repetidamente; Python usa uma função geradora com yield. As duas sequências representam o mesmo contrato. A geradora Python é mais natural para este exemplo porque o código se parece com um laço que produz valores, enquanto Java deixa explícito o objeto observador e o encerramento.

3. Se o cliente fechar a conexão no meio do envio, o stream é cancelado e o servidor deixa de ter um consumidor válido. O envio seguinte pode falhar ou ser descartado pelo runtime. Em uma implementação de produção, o servidor deve consultar o estado de cancelamento do contexto e interromper o laço, liberando recursos.
