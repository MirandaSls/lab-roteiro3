# Central de Atendimento gRPC Implementation Plan

> For agentic workers: REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox syntax for tracking.

**Goal:** Completar laboratório gRPC em Java e Python, com RPC unário, streaming, respostas, testes e evidências usando OFFSET 45.

**Architecture:** proto/central.proto será fonte do contrato. Maven gera classes Java; grpcio-tools gera módulos Python. Servidores implementam CentralAtendimento; clientes executam ConsultarHorario e AcompanharAvisos.

**Tech Stack:** Java 17, Maven, gRPC Java 1.62.2, Protocol Buffers 3.25.3, Python 3.10+, grpcio, grpcio-tools, unittest.

## Global Constraints

- Usar OFFSET 45; portas Java 50096 e Python 50106.
- Manter python/grpc-central por ser estrutura já publicada no repositório.
- Não editar código gerado manualmente.
- Streaming envia cinco avisos com intervalo de dois segundos.
- Comentários de código somente quando explicarem motivo ou comportamento não óbvio.
- Não adicionar dependências além das necessárias para gRPC e testes.
- Commits convencionais, pequenos e sem trailers de atribuição.

---

### Task 1: Definir contrato e build

**Files:**
- Create: proto/central.proto
- Create: java/grpc-central/src/main/proto/central.proto
- Modify: java/grpc-central/pom.xml
- Create: python/grpc-central/requirements.txt

**Interfaces:**
- Produces service CentralAtendimento with RPCs ConsultarHorario and AcompanharAvisos.
- Produces messages PerguntaHorario, RespostaHorario, InscricaoAvisos and Aviso.

- [ ] Step 1: Write the contract files

Use identical contents in both .proto files:

~~~proto
syntax = "proto3";

package central;

option java_package = "br.pucminas.labdamd.central";
option java_multiple_files = true;
option java_outer_classname = "CentralProto";

service CentralAtendimento {
  rpc ConsultarHorario (PerguntaHorario) returns (RespostaHorario);
  rpc AcompanharAvisos (InscricaoAvisos) returns (stream Aviso);
}

message PerguntaHorario {
  string nome_aluno = 1;
}

message RespostaHorario {
  string horario_atual = 1;
  string mensagem = 2;
}

message InscricaoAvisos {
  string nome_aluno = 1;
}

message Aviso {
  int32 numero = 1;
  string texto = 2;
}
~~~

- [ ] Step 2: Configure Maven generation

Set Java 17, gRPC 1.62.2, protobuf 3.25.3, gRPC dependencies, os-maven-plugin, protobuf plugin and exec-maven-plugin in pom.xml.

- [ ] Step 3: Declare Python dependencies

Write:

~~~text
grpcio>=1.62,<2
grpcio-tools>=1.62,<2
~~~

- [ ] Step 4: Generate stubs and verify build

Run:

~~~powershell
cd java/grpc-central
mvn compile
cd ../..
python -m pip install -r python/grpc-central/requirements.txt
python -m grpc_tools.protoc -I proto --python_out=python/grpc-central --grpc_python_out=python/grpc-central proto/central.proto
~~~

Expected: Maven BUILD SUCCESS; Python creates central_pb2.py and central_pb2_grpc.py.

- [ ] Step 5: Commit

~~~powershell
git add proto java/grpc-central/pom.xml java/grpc-central/src/main/proto python/grpc-central/requirements.txt python/grpc-central/central_pb2.py python/grpc-central/central_pb2_grpc.py
git commit -m "feat(proto): define central atendimento contract"
~~~

### Task 2: Implement Python service and prove behavior

**Files:**
- Create: python/grpc-central/tests/test_grpc_central.py
- Modify: python/grpc-central/servidor_central.py
- Modify: python/grpc-central/cliente_central.py

**Interfaces:**
- CentralAtendimentoServicer.ConsultarHorario(request, context) returns RespostaHorario.
- CentralAtendimentoServicer.AcompanharAvisos(request, context) yields five Aviso values.
- main() binds server to [::]:50106 and client connects to localhost:50106.

- [ ] Step 1: Write failing Python integration tests

Create an in-process gRPC server and test both RPCs:

~~~python
import unittest
from concurrent import futures

import grpc

import central_pb2
import central_pb2_grpc
from servidor_central import CentralAtendimentoServicer


class CentralGrpcTest(unittest.TestCase):
    def setUp(self):
        self.server = grpc.server(futures.ThreadPoolExecutor(max_workers=2))
        central_pb2_grpc.add_CentralAtendimentoServicer_to_server(
            CentralAtendimentoServicer(), self.server
        )
        self.port = self.server.add_insecure_port("localhost:0")
        self.server.start()
        self.channel = grpc.insecure_channel(f"localhost:{self.port}")
        self.stub = central_pb2_grpc.CentralAtendimentoStub(self.channel)

    def tearDown(self):
        self.channel.close()
        self.server.stop(0).wait()

    def test_consultar_horario_returns_named_student(self):
        response = self.stub.ConsultarHorario(
            central_pb2.PerguntaHorario(nome_aluno="Ana")
        )
        self.assertIn("Ana", response.mensagem)
        self.assertRegex(response.horario_atual, r"^\d{2}:\d{2}:\d{2}$")

    def test_acompanhar_avisos_yields_five_numbered_messages(self):
        notices = list(
            self.stub.AcompanharAvisos(
                central_pb2.InscricaoAvisos(nome_aluno="Ana")
            )
        )
        self.assertEqual([notice.numero for notice in notices], [1, 2, 3, 4, 5])
        self.assertTrue(all(notice.texto for notice in notices))


if __name__ == "__main__":
    unittest.main()
~~~

- [ ] Step 2: Run tests and verify expected failure

Run `cd python/grpc-central; python -m unittest discover -s tests -v`.

Expected: FAIL because CentralAtendimentoServicer is not implemented.

- [ ] Step 3: Implement minimal Python server

Implement ConsultarHorario, AcompanharAvisos, server creation, port 50106, and time.sleep(2) between yielded notices.

- [ ] Step 4: Implement minimal Python client

Connect to localhost:50106, prompt for name, call both RPCs, print responses, and close the channel in finally. Catch grpc.RpcError and print its status.

- [ ] Step 5: Run Python tests

Run `cd python/grpc-central; python -m unittest discover -s tests -v`. Expected: two passing tests.

- [ ] Step 6: Commit

~~~powershell
git add python/grpc-central/servidor_central.py python/grpc-central/cliente_central.py python/grpc-central/tests
git commit -m "feat(python): implement unary and streaming grpc calls"
~~~

### Task 3: Implement Java service and prove behavior

**Files:**
- Create: java/grpc-central/src/test/java/br/pucminas/labdamd/central/CentralGrpcTest.java
- Create: java/grpc-central/src/main/java/br/pucminas/labdamd/central/ServidorCentral.java
- Create: java/grpc-central/src/main/java/br/pucminas/labdamd/central/ClienteCentral.java
- Modify: java/grpc-central/pom.xml
- Delete: java/grpc-central/src/main/java/br/pucminas/labdamd/central/Main.java

**Interfaces:**
- ServidorCentral.CentralAtendimentoImpl implements generated CentralAtendimentoGrpc.CentralAtendimentoImplBase.
- ClienteCentral uses generated blocking stub and connects to localhost:50096.

- [ ] Step 1: Add JUnit test dependency and write failing tests

Add JUnit Jupiter and Surefire to Maven, then create tests that start ServerBuilder.forPort(0) with new ServidorCentral.CentralAtendimentoImpl(), call both RPCs through a blocking stub, and assert the student name plus notice numbers [1, 2, 3, 4, 5].

- [ ] Step 2: Run Java tests and verify expected failure

Run mvn test in java/grpc-central.

Expected: compilation failure because ServidorCentral does not exist.

- [ ] Step 3: Implement Java server

Implement port 50096, consultarHorario, acompanharAvisos, five notices, two-second delay, interruption handling, and server lifecycle.

- [ ] Step 4: Implement Java client

Connect with plaintext channel, prompt for name, call unary and streaming RPCs, print results, shut down channel, and report StatusRuntimeException when unavailable.

- [ ] Step 5: Run Java tests and compile

Run mvn test. Expected: BUILD SUCCESS and generated sources compile.

- [ ] Step 6: Commit

~~~powershell
git add java/grpc-central/pom.xml java/grpc-central/src/main/java java/grpc-central/src/test/java
git commit -m "feat(java): implement unary and streaming grpc calls"
~~~

### Task 4: Complete answers and usage documentation

**Files:**
- Modify: RESPOSTAS.md
- Modify: README.md

- [ ] Step 1: Replace incomplete answers

Write clear answers for the four previous protocols, then Parts A-D, including remote call mechanics, protobuf contract, failure behavior, streaming comparison, and multi-client implications.

- [ ] Step 2: Document commands and ports

Document prerequisites, stub generation, Java/Python commands, OFFSET 45, ports 50096 and 50106, tests, and expected output.

- [ ] Step 3: Validate documentation references

Run rg -n "50096|50106|ConsultarHorario|AcompanharAvisos|Parte A|Parte B|Parte C|Parte D" README.md RESPOSTAS.md and confirm every required section appears.

- [ ] Step 4: Commit

~~~powershell
git add README.md RESPOSTAS.md
git commit -m "docs: complete grpc lab answers and usage"
~~~

### Task 5: Capture execution evidence

**Files:**
- Create: evidencias/unario/unario-java.png
- Create: evidencias/unario/unario-python.png
- Create: evidencias/streaming/streaming-java.png
- Create: evidencias/streaming/streaming-python.png

- [ ] Step 1: Run Java unary and streaming scenario

Start Java server and client in separate terminals. Enter a name. Run Get-Date in both terminals before execution. Capture output with successful unary response and at least three streaming notices.

- [ ] Step 2: Run Python unary and streaming scenario

Start Python server and client in separate terminals. Enter a name. Run Get-Date in both terminals before execution. Capture output with successful unary response and at least three streaming notices.

- [ ] Step 3: Check evidence files

Verify all four PNG files exist, open correctly, and show server/client output plus date.

- [ ] Step 4: Commit

~~~powershell
git add evidencias
git commit -m "test: add grpc execution evidence"
~~~

### Task 6: Full verification and handoff

**Files:**
- No source changes unless verification finds a defect.

- [ ] Step 1: Run Python tests fresh

Run `cd python/grpc-central; python -m unittest discover -s tests -v`; expected two passing tests.

- [ ] Step 2: Run Java tests fresh

Run mvn test in java/grpc-central; expected BUILD SUCCESS and all tests passing.

- [ ] Step 3: Check repository state

Run git status --short, git log --oneline -8, and git diff --check.

- [ ] Step 4: Verify required deliverables

Confirm .proto, Java/Python sources, generated Python stubs, README, complete answers, four PNGs, and at least four meaningful commits.
