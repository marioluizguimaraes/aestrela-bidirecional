import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Labirinto lido do arquivo .dat (0 = caminho, 1 = parede, 2 = partida, 3 = saída).
 *
 * Visto como grafo: cada célula é um vértice, numerado como linha * colunas + coluna.
 * Há aresta entre duas células vizinhas que não são parede, apenas em 4 direções
 * (cima, baixo, esquerda, direita): toda curva passa pela célula da quina.
 * Custo da aresta L(w,v): 1 por passo.
 */
public class Labirinto {

    private final int[][] matriz;
    private final int linhas;
    private final int colunas;
    private int partida;
    private final List<Integer> saidas = new ArrayList<>();

    public Labirinto(String arquivo) throws IOException {
        List<String> conteudo = new ArrayList<>();
        for (String linha : Files.readAllLines(Path.of(arquivo))) {
            if (!linha.trim().isEmpty()) {
                conteudo.add(linha.trim());
            }
        }

        linhas = conteudo.size();
        colunas = conteudo.get(0).length();
        matriz = new int[linhas][colunas];

        for (int l = 0; l < linhas; l++) {
            for (int c = 0; c < colunas; c++) {
                matriz[l][c] = conteudo.get(l).charAt(c) - '0';
                if (matriz[l][c] == 2) {
                    partida = l * colunas + c;
                } else if (matriz[l][c] == 3) {
                    saidas.add(l * colunas + c);
                }
            }
        }
    }

    public int getTotalVertices() {
        return linhas * colunas;
    }

    public int getPartida() {
        return partida;
    }

    public List<Integer> getSaidas() {
        return saidas;
    }

    public boolean ehSaida(int v) {
        return matriz[v / colunas][v % colunas] == 3;
    }

    /** Vértices adjacentes a v: cima, baixo, esquerda e direita, dentro da matriz e que não são parede. */
    public List<Integer> vizinhos(int v) {
        int[][] direcoes = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        List<Integer> adjacentes = new ArrayList<>();
        int l = v / colunas;
        int c = v % colunas;
        for (int[] d : direcoes) {
            int nl = l + d[0];
            int nc = c + d[1];
            boolean dentro = nl >= 0 && nl < linhas && nc >= 0 && nc < colunas;
            if (dentro && matriz[nl][nc] != 1) {
                adjacentes.add(nl * colunas + nc);
            }
        }
        return adjacentes;
    }

    /** L(w,v): custo da aresta entre dois vértices vizinhos (cada passo custa 1). */
    public int custo(int w, int v) {
        return 1;
    }

    public int getLinhas() {
        return linhas;
    }

    public int getColunas() {
        return colunas;
    }

    public int getValor(int l, int c) {
        return matriz[l][c];
    }
}
