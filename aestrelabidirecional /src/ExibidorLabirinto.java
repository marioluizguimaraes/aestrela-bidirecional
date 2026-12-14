import java.util.List;

/**
 * Responsável por mostrar na tela o resultado de um algoritmo:
 * caminho percorrido, custo, tempo gasto e o labirinto com o caminho marcado com '*'.
 */
public class ExibidorLabirinto {

    private final Labirinto labirinto;

    public ExibidorLabirinto(Labirinto labirinto) {
        this.labirinto = labirinto;
    }

    public void exibir(String algoritmo, List<Integer> caminho, int custo, long tempo) {
        System.out.println("===== " + algoritmo + " =====");
        if (caminho.isEmpty()) {
            System.out.println("Não existe caminho até a saída.");
        } else {
            System.out.print("Caminho: ");
            for (int v : caminho) {
                System.out.print(posicao(v) + " ");
            }
            System.out.println();
            System.out.println("Custo: " + custo);
            imprimirLabirinto(caminho);
        }
        System.out.printf("Tempo gasto: %.3f ms%n%n", tempo / 1_000_000.0);
    }

    private String posicao(int v) {
        return "(" + (v / labirinto.getColunas()) + "," + (v % labirinto.getColunas()) + ")";
    }

    private void imprimirLabirinto(List<Integer> caminho) {
        for (int l = 0; l < labirinto.getLinhas(); l++) {
            for (int c = 0; c < labirinto.getColunas(); c++) {
                int v = l * labirinto.getColunas() + c;
                if (labirinto.getValor(l, c) == 0 && caminho.contains(v)) {
                    System.out.print("* ");
                } else {
                    System.out.print(labirinto.getValor(l, c) + " ");
                }
            }
            System.out.println();
        }
    }
}
