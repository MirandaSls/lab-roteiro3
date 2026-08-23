import grpc

import central_pb2
import central_pb2_grpc


OFFSET = 45
PORTA = 50061 + OFFSET


def main():
    nome = input("Digite seu nome: ")
    try:
        with grpc.insecure_channel(f"localhost:{PORTA}") as canal:
            stub = central_pb2_grpc.CentralAtendimentoStub(canal)
            resposta = stub.ConsultarHorario(
                central_pb2.PerguntaHorario(nome_aluno=nome)
            )
            print(f"[gRPC] {resposta.mensagem}")
            print("[gRPC] Inscrevendo-se para acompanhar avisos...")
            avisos = stub.AcompanharAvisos(
                central_pb2.InscricaoAvisos(nome_aluno=nome)
            )
            for aviso in avisos:
                print(f"[gRPC] Recebido: {aviso.texto}")
    except grpc.RpcError as error:
        print(f"[gRPC] Falha na comunicação: {error.code().name} - {error.details()}")


if __name__ == "__main__":
    main()
