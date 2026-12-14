import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A* bidirecional clássico (Pohl), com heurística front-to-end.
 *
 * Duas buscas A* rodam intercaladas:
 *   - direta:  da origem (2) em direção ao destino (3)
 *   - reversa: do destino (3) em direção à origem (2)
 *
 *   1) a cada passo, expande o lado com a MENOR lista aberta (regra da cardinalidade de Pohl)
 *   2) sempre que um vértice v recebe G de um lado e já foi alcançado pelo outro,
 *      existe um caminho completo: mu = min(mu, G_direta(v) + G_reversa(v))
 *   3) critério de parada, um de dois:
 *      - OTIMO (Pohl): mu <= max(menor F da direta, menor F da reversa).
 *        Com heurística admissível, nenhum caminho ainda não visto custa menos que isso,
 *        então o caminho devolvido é garantidamente o MENOR.
 *      - RAPIDO: para no PRIMEIRO encontro das duas buscas.
 *        Expande menos nós, mas o encontro pode não estar no caminho ótimo:
 *        devolve um caminho BOM, sem garantia de ser o menor.
 *   4) se alguma lista aberta esvaziar, para também (se mu ainda for infinito, não há caminho)
 *   5) caminho: origem -> ... -> encontro (pais da direta) + encontro -> ... -> destino (pais da reversa)
 */
public class AEstrelaBidirecional {

    /** Critério de parada da busca. */
    public enum Criterio {
        /** Pohl: só para quando mu <= max(menor F de cada lado). Caminho garantidamente o menor. */
        OTIMO,
        /** Para no primeiro encontro das duas buscas. Mais rápido, caminho bom mas sem garantia. */
        RAPIDO
    }

    private static final int INFINITO = Integer.MAX_VALUE;

    private final Labirinto labirinto;
    private final Criterio criterio;
    private Busca direta;
    private Busca reversa;
    private int mu;
    private int noEncontro;
    private long tempo;

    public AEstrelaBidirecional(Labirinto labirinto) {
        this(labirinto, Criterio.OTIMO);
    }

    public AEstrelaBidirecional(Labirinto labirinto, Criterio criterio) {
        this.labirinto = labirinto;
        this.criterio = criterio;
    }

    public void executar() {
        long inicio = System.nanoTime();

        List<Integer> origem = List.of(labirinto.getPartida());
        List<Integer> destinos = labirinto.getSaidas();
        direta = new Busca(labirinto, origem, destinos);
        reversa = new Busca(labirinto, destinos, origem);
        mu = INFINITO;
        noEncontro = -1;

        while (!direta.vazia() && !reversa.vazia() && !deveParar()) {
            Busca lado = direta.tamanhoListaAberta() <= reversa.tamanhoListaAberta() ? direta : reversa;
            for (int v : lado.executarPassoAEstrela()) {
                if (direta.alcancou(v) && reversa.alcancou(v)) {
                    int custo = direta.getG(v) + reversa.getG(v);
                    if (custo < mu) {
                        mu = custo;
                        noEncontro = v;
                    }
                }
            }
        }

        tempo = System.nanoTime() - inicio;
    }

    /**
     * RAPIDO: para assim que existe algum caminho (mu deixou de ser infinito).
     * OTIMO:  critério clássico de Pohl, mu <= max(min F_direta, min F_reversa).
     */
    private boolean deveParar() {
        if (mu == INFINITO) {
            return false;               // ainda não houve encontro: continua nos dois critérios
        }
        if (criterio == Criterio.RAPIDO) {
            return true;                // já houve um encontro: para sem conferir se existe caminho melhor
        }
        int limite = Math.max(direta.valorMinimoF(), reversa.valorMinimoF());
        return mu <= limite;
    }

    /** Caminho completo da origem até o destino (vazio se não há caminho). */
    public List<Integer> getCaminho() {
        List<Integer> caminho = new ArrayList<>();
        if (noEncontro == -1) {
            return caminho;
        }
        // origem -> encontro: sobe pelos pais da busca direta e inverte
        for (int v = noEncontro; v != -1; v = direta.getPai(v)) {
            caminho.add(v);
        }
        Collections.reverse(caminho);
        // encontro -> destino: segue os pais da busca reversa (sem repetir o encontro)
        for (int v = reversa.getPai(noEncontro); v != -1; v = reversa.getPai(v)) {
            caminho.add(v);
        }
        return caminho;
    }

    public int getCusto() {
        return mu == INFINITO ? -1 : mu;
    }

    public int getNoEncontro() {
        return noEncontro;
    }

    public int getNosExpandidos() {
        return direta.getExpandidos() + reversa.getExpandidos();
    }

    public long getTempo() {
        return tempo;
    }
}
