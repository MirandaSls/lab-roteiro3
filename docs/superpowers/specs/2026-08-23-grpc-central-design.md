# Central de Atendimento via gRPC

## Objetivo

Completar o laboratório 3 no repositório `lab-roteiro3`, implementando o contrato gRPC e as chamadas unária e streaming em Java e Python, com OFFSET 45.

## Escopo

- `proto/central.proto` como contrato compartilhado.
- Geração de stubs Java pelo Maven e Python pelo `grpcio-tools`.
- Servidores e clientes nas duas linguagens.
- Java na porta `50096`; Python na porta `50106`.
- Respostas próprias em `RESPOSTAS.md` para Partes A, B, C e D.
- README com instalação, geração, execução e testes.
- Testes automatizados para contrato, chamada unária e streaming.
- Quatro evidências de execução real, com `Get-Date` visível.

## Arquitetura

O arquivo `.proto` define `CentralAtendimento`, `ConsultarHorario`, `AcompanharAvisos` e suas mensagens. Cada linguagem usa os stubs gerados para esconder serialização, transporte e parsing.

O servidor responde ao RPC unário com horário atual e mensagem personalizada. No streaming, envia cinco avisos, aguardando dois segundos entre eles. Clientes executam as duas chamadas na mesma sessão e encerram seus canais.

## Erros e limites

Clientes exibem falha de RPC de forma compreensível quando servidor não está disponível. Não serão adicionadas abstrações fora do roteiro. Comentários no código ficam limitados a pontos necessários para explicar comportamento não óbvio.

## Verificação

- Compilar Java com Maven.
- Gerar e importar stubs Python.
- Executar testes automatizados.
- Executar servidor e cliente nas duas linguagens.
- Conferir cinco avisos no streaming e salvar evidências.

