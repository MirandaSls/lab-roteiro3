package br.pucminas.labdamd.central;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CentralGrpcTest {
    private Server server;
    private ManagedChannel channel;
    private CentralAtendimentoGrpc.CentralAtendimentoBlockingStub stub;

    @BeforeEach
    void startServer() throws Exception {
        server = ServerBuilder.forPort(0)
                .addService(new ServidorCentral.CentralAtendimentoImpl())
                .build()
                .start();
        channel = ManagedChannelBuilder.forAddress("localhost", server.getPort())
                .usePlaintext()
                .build();
        stub = CentralAtendimentoGrpc.newBlockingStub(channel);
    }

    @AfterEach
    void stopServer() throws InterruptedException {
        channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        server.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
    }

    @Test
    void consultarHorarioReturnsNamedStudent() {
        RespostaHorario response = stub.consultarHorario(
                PerguntaHorario.newBuilder().setNomeAluno("Ana").build()
        );

        assertTrue(response.getMensagem().contains("Ana"));
        assertTrue(response.getHorarioAtual().matches("\\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    void acompanharAvisosReturnsFiveNumberedMessages() {
        List<Aviso> notices = new ArrayList<>();
        stub.acompanharAvisos(
                InscricaoAvisos.newBuilder().setNomeAluno("Ana").build()
        ).forEachRemaining(notices::add);

        assertEquals(List.of(1, 2, 3, 4, 5),
                notices.stream().map(Aviso::getNumero).toList());
        assertTrue(notices.stream().allMatch(notice -> !notice.getTexto().isBlank()));
    }
}
