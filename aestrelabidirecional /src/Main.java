import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {
        String arquivo = args.length > 0 ? args[0] : "labirinto.dat";
        Labirinto labirinto = new Labirinto(arquivo);
        ExibidorLabirinto exibidor = new ExibidorLabirinto(labirinto);

        executar(labirinto, exibidor, AEstrelaBidirecional.Criterio.RAPIDO,
                "A* bidirecional RÁPIDO (para no 1º encontro, front-to-end)");
        executar(labirinto, exibidor, AEstrelaBidirecional.Criterio.OTIMO,
                "A* bidirecional ÓTIMO (critério de Pohl, front-to-end)");
    }

    private static void executar(Labirinto labirinto, ExibidorLabirinto exibidor,
                                 AEstrelaBidirecional.Criterio criterio, String titulo) {
        AEstrelaBidirecional bidirecional = new AEstrelaBidirecional(labirinto, criterio);
        bidirecional.executar();
        exibidor.exibir(titulo, bidirecional.getCaminho(), bidirecional.getCusto(), bidirecional.getTempo());

        int encontro = bidirecional.getNoEncontro();
        if (encontro != -1) {
            int colunas = labirinto.getColunas();
            System.out.println("Ponto de encontro: (" + encontro / colunas + "," + encontro % colunas + ")");
        }
        System.out.println("Nós expandidos: " + bidirecional.getNosExpandidos());
        System.out.println();
    }
}
