package br.pucminas.labdamd.central;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;

import java.util.Iterator;
import java.util.Scanner;

public class ClienteCentral {
    static final int OFFSET = 45;
    static final int PORTA = 50051 + OFFSET;

    public static void main(String[] args) {
        ManagedChannel canal = ManagedChannelBuilder.forAddress("localhost", PORTA)
                .usePlaintext()
                .build();

        try {
            CentralAtendimentoGrpc.CentralAtendimentoBlockingStub stub =
                    CentralAtendimentoGrpc.newBlockingStub(canal);

            Scanner teclado = new Scanner(System.in);
            System.out.print("Digite seu nome: ");
            String nome = teclado.nextLine();

            RespostaHorario resposta = stub.consultarHorario(
                    PerguntaHorario.newBuilder().setNomeAluno(nome).build()
            );
            System.out.println("[gRPC] " + resposta.getMensagem());
            System.out.println("[gRPC] Inscrevendo-se para acompanhar avisos...");

            Iterator<Aviso> avisos = stub.acompanharAvisos(
                    InscricaoAvisos.newBuilder().setNomeAluno(nome).build()
            );
            while (avisos.hasNext()) {
                System.out.println("[gRPC] Recebido: " + avisos.next().getTexto());
            }
        } catch (StatusRuntimeException error) {
            System.out.println("[gRPC] Falha na comunicação: "
                    + error.getStatus().getCode() + " - " + error.getStatus().getDescription());
        } finally {
            canal.shutdown();
        }
    }
}
