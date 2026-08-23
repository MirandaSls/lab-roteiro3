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
