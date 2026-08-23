package br.pucminas.labdamd.central;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ServidorCentral {
    static final int OFFSET = 45;
    static final int PORTA = 50051 + OFFSET;

    public static void main(String[] args) throws IOException, InterruptedException {
        Server servidor = ServerBuilder.forPort(PORTA)
                .addService(new CentralAtendimentoImpl())
                .build()
                .start();

        System.out.println("[gRPC] Servidor da Central ouvindo na porta " + PORTA);
        servidor.awaitTermination();
    }

    static class CentralAtendimentoImpl extends CentralAtendimentoGrpc.CentralAtendimentoImplBase {
        private static final DateTimeFormatter HORARIO = DateTimeFormatter.ofPattern("HH:mm:ss");

        @Override
        public void consultarHorario(
                PerguntaHorario pedido,
                StreamObserver<RespostaHorario> observador
        ) {
            String horario = LocalTime.now().format(HORARIO);
            System.out.println("[gRPC] ConsultarHorario chamado por: " + pedido.getNomeAluno());

            RespostaHorario resposta = RespostaHorario.newBuilder()
                    .setHorarioAtual(horario)
                    .setMensagem("Olá, " + pedido.getNomeAluno() + "! Agora são " + horario + ".")
                    .build();

            observador.onNext(resposta);
            observador.onCompleted();
        }

        @Override
        public void acompanharAvisos(
                InscricaoAvisos pedido,
                StreamObserver<Aviso> observador
        ) {
            System.out.println("[gRPC] AcompanharAvisos: " + pedido.getNomeAluno() + " se inscreveu.");
            try {
                for (int numero = 1; numero <= 5; numero++) {
                    Aviso aviso = Aviso.newBuilder()
                            .setNumero(numero)
                            .setTexto("Aviso #" + numero + ": a aula começa em "
                                    + (5 - numero) + " minuto(s)!")
                            .build();
                    observador.onNext(aviso);
                    if (numero < 5) {
                        Thread.sleep(2000);
                    }
                }
                observador.onCompleted();
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                observador.onError(error);
            }
        }
    }
}
