import java.util.ArrayList;
import java.util.List;

/**
 * Uma das duas buscas do A* bidirecional (direta ou reversa).
 *
 * É o mesmo A* do projeto anterior, mas executado um passo de cada vez:
 * quem decide quando executar um passo e quando parar é o AEstrelaBidirecional.
 *
 * Heurística front-to-end: h(n) estima a distância de n até a ponta OPOSTA
 * (a origem da outra busca), e não até a fronteira da outra busca.
 *   - busca direta:  parte da origem (2), h(n) = Manhattan até o destino (3) mais próximo
 *   - busca reversa: parte do(s) destino(s) (3), h(n) = Manhattan até a origem (2)
 */
public class Busca {

    private final Labirinto labirinto;
    private final List<Integer> pontaOposta;
    private final List<Integer> listaAberta = new ArrayList<>();
    private final boolean[] listaFechada;
    private final boolean[] alcancado;
    private final int[] F;
    private final int[] G;
    private final int[] H;
    private final int[] pai;
    private int expandidos;

    /**
     * @param origens     de onde esta busca parte (G = 0)
     * @param pontaOposta para onde esta busca vai (usada só na heurística)
     */
    public Busca(Labirinto labirinto, List<Integer> origens, List<Integer> pontaOposta) {
        this.labirinto = labirinto;
        this.pontaOposta = pontaOposta;

        int n = labirinto.getTotalVertices();
        listaFechada = new boolean[n];
        alcancado = new boolean[n];
        F = new int[n];
        G = new int[n];
        H = new int[n];
        pai = new int[n];

        // 1) adicione o(s) quadrado(s) inicial(is) à lista aberta
        for (int o : origens) {
            G[o] = 0;
            H[o] = heuristica(o);
            F[o] = G[o] + H[o];
            pai[o] = -1;
            alcancado[o] = true;
            listaAberta.add(o);
        }
    }

    /** h(n) front-to-end: distância Manhattan até o vértice mais próximo da ponta oposta. */
    private int heuristica(int v) {
        int menor = Integer.MAX_VALUE;
        for (int alvo : pontaOposta) {
            menor = Math.min(menor, manhattan(v, alvo));
        }
        return menor;
    }

    private int manhattan(int a, int b) {
        int colunas = labirinto.getColunas();
        return Math.abs(a / colunas - b / colunas) + Math.abs(a % colunas - b % colunas);
    }

    /** a. quadrado com menor F na lista aberta. */
    private int menorF() {
        int corrente = listaAberta.get(0);
        for (int q : listaAberta) {
            if (F[q] < F[corrente]) {
                corrente = q;
            }
        }
        return corrente;
    }

    /** Valor do menor F da lista aberta (limite inferior do custo ótimo), ou "infinito" se vazia. */
    public int valorMinimoF() {
        return listaAberta.isEmpty() ? Integer.MAX_VALUE : F[menorF()];
    }

    /**
     * Executa UM passo do A*: tira o menor F da lista aberta, fecha-o e relaxa os vizinhos.
     *
     * @return os vértices cujo G foi definido ou melhorado neste passo
     *         (são os candidatos a ponto de encontro com a outra busca)
     */
    public List<Integer> executarPassoAEstrela() {
        List<Integer> atualizados = new ArrayList<>();

        // a/b. menor F vai da lista aberta para a fechada
        int corrente = menorF();
        listaAberta.remove(Integer.valueOf(corrente));
        listaFechada[corrente] = true;
        expandidos++;

        // c. para cada quadrado adjacente (vizinhos() já ignora as paredes)
        for (int adj : labirinto.vizinhos(corrente)) {
            if (listaFechada[adj]) {
                continue;
            }
            int novoG = G[corrente] + labirinto.custo(corrente, adj);
            if (!alcancado[adj]) {
                // não está na lista aberta: adiciona, define o pai e grava F, G e H
                listaAberta.add(adj);
                alcancado[adj] = true;
                pai[adj] = corrente;
                G[adj] = novoG;
                H[adj] = heuristica(adj);
                F[adj] = G[adj] + H[adj];
                atualizados.add(adj);
            } else if (novoG < G[adj]) {
                // já está na lista aberta e este caminho é melhor: troca o pai e recalcula G e F
                pai[adj] = corrente;
                G[adj] = novoG;
                F[adj] = G[adj] + H[adj];
                atualizados.add(adj);
            }
        }
        return atualizados;
    }

    /** true se esta busca já chegou em v (v está na lista aberta ou na fechada). */
    public boolean alcancou(int v) {
        return alcancado[v];
    }

    public boolean vazia() {
        return listaAberta.isEmpty();
    }

    public int tamanhoListaAberta() {
        return listaAberta.size();
    }

    public int getG(int v) {
        return G[v];
    }

    public int getPai(int v) {
        return pai[v];
    }

    public int getExpandidos() {
        return expandidos;
    }
}
