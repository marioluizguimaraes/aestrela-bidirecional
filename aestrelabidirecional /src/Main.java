import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {
        String arquivo = args.length > 0 ? args[0] : "labirinto.dat";
        Labirinto labirinto = new Labirinto(arquivo);
        ExibidorLabirinto exibidor = new ExibidorLabirinto(labirinto);

        AEstrelaBidirecional bidirecional = new AEstrelaBidirecional(labirinto);
        bidirecional.executar();
        exibidor.exibir("A* bidirecional (front-to-end)", bidirecional.getCaminho(),
                bidirecional.getCusto(), bidirecional.getTempo());

        int encontro = bidirecional.getNoEncontro();
        if (encontro != -1) {
            int colunas = labirinto.getColunas();
            System.out.println("Ponto de encontro: (" + encontro / colunas + "," + encontro % colunas + ")");
        }
        System.out.println("Nós expandidos (bidirecional): " + bidirecional.getNosExpandidos());
    }
}
